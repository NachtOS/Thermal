package com.thermal.temperature;

import com.thermal.ThermalMod;
import com.thermal.network.TemperatureNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Server-side tick manager applying gradual heat exchange to players:
 * deltaT = (T_target - T_body) * K, clamped per update to prevent sudden jumps.
 */
public final class TemperatureManager {
    private static final List<HeatExchangeModifier> MODIFIERS = new ArrayList<>();
    private static int tickCounter = 0;

    private TemperatureManager() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(TemperatureManager::onEndServerTick);
    }

    public static void registerModifier(HeatExchangeModifier modifier) {
        Objects.requireNonNull(modifier, "modifier must not be null");
        MODIFIERS.add(modifier);
    }

    private static void onEndServerTick(MinecraftServer server) {
        TemperatureConfig config = ThermalMod.getConfig();
        int interval = Math.max(1, config.updateIntervalTicks);

        tickCounter++;
        if (tickCounter < interval) {
            return;
        }
        tickCounter = 0;

        updateServer(server, config);
    }

    public static void updateServer(MinecraftServer server, TemperatureConfig config) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
                continue;
            }
            updatePlayer(player, config);
        }
    }

    public static void updatePlayer(ServerPlayerEntity player, TemperatureConfig config) {
        double envTemp = EnvironmentHandler.calculateEnvironmentTemperature(player, config);
        PlayerTemperatureData data = PlayerTemperatureData.get(player);
        data.setEnvironmentTemperature(envTemp);

        double currentBodyTemp = data.getBodyTemperature();
        double exchangeFactor = computeExchangeFactor(player, envTemp, currentBodyTemp, config);
        double nextBodyTemp = stepBodyTemperature(currentBodyTemp, envTemp, exchangeFactor, config);
        data.setBodyTemperature(nextBodyTemp);

        TemperatureState state = data.getState(config);
        TemperatureEffects.apply(player, state, config);
        TemperatureNetworking.syncIfNeeded(player, data, state, config);
    }

    public static double computeExchangeFactor(
            ServerPlayerEntity player,
            double environmentTemperature,
            double bodyTemperature,
            TemperatureConfig config
    ) {
        double factor = 1.0;

        if (player.isTouchingWater()) {
            factor *= config.waterExchangeMultiplier;
        }

        for (HeatExchangeModifier modifier : MODIFIERS) {
            double modifierFactor = modifier.getFactor(player, environmentTemperature, bodyTemperature);
            if (Double.isFinite(modifierFactor) && modifierFactor >= 0.0) {
                factor *= modifierFactor;
            }
        }

        return Math.max(config.minExchangeFactor, factor);
    }

    /**
     * Maps ambient environment temperature to an equilibrium target body temperature.
     * Within [comfortMin, comfortMax] human thermoregulation maintains 36.6 C.
     */
    public static double calculateTargetBodyTemperature(double environmentTemperature, TemperatureConfig config) {
        double target = PlayerTemperatureData.DEFAULT_BODY_TEMPERATURE;

        if (environmentTemperature < config.comfortMinEnvironmentTemperature) {
            double excessCold = config.comfortMinEnvironmentTemperature - environmentTemperature;
            target -= excessCold * config.coldTargetScale;
        } else if (environmentTemperature > config.comfortMaxEnvironmentTemperature) {
            double excessHeat = environmentTemperature - config.comfortMaxEnvironmentTemperature;
            target += excessHeat * config.heatTargetScale;
        }

        return clamp(target, config.minBodyTemperature, config.maxBodyTemperature);
    }

    public static double calculateTemperatureDelta(
            double bodyTemperature,
            double environmentTemperature,
            double exchangeFactor,
            TemperatureConfig config
    ) {
        double targetBodyTemp = calculateTargetBodyTemperature(environmentTemperature, config);
        double diff = targetBodyTemp - bodyTemperature;

        double baseK = diff < 0.0 ? config.coolingRateCoefficient : config.heatingRateCoefficient;
        double clampedFactor = Math.max(config.minExchangeFactor, exchangeFactor);
        double rawDelta = diff * baseK * clampedFactor;

        double maxDelta = Math.max(0.0, config.maxTemperatureChangePerUpdate);
        return clamp(rawDelta, -maxDelta, maxDelta);
    }

    public static double stepBodyTemperature(
            double bodyTemperature,
            double environmentTemperature,
            double exchangeFactor,
            TemperatureConfig config
    ) {
        double delta = calculateTemperatureDelta(bodyTemperature, environmentTemperature, exchangeFactor, config);
        return clamp(bodyTemperature + delta, config.minBodyTemperature, config.maxBodyTemperature);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
