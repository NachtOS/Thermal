package com.thermal.temperature;

import com.thermal.ThermalMod;
import com.thermal.network.TemperatureNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.ToDoubleFunction;

/**
 * Server-side tick manager applying gradual heat exchange to players:
 * deltaT = (T_target - T_body) * K, clamped per update to prevent sudden jumps.
 */
public final class TemperatureManager {
    private static final List<HeatExchangeModifier> MODIFIERS = new ArrayList<>();
    private static ToDoubleFunction<ServerPlayerEntity> coldProtectionProvider = player -> 0.0;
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

    public static void setColdProtectionProvider(ToDoubleFunction<ServerPlayerEntity> provider) {
        coldProtectionProvider = Objects.requireNonNull(provider, "provider must not be null");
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
        double coldProtection = coldProtectionProvider.applyAsDouble(player);
        double targetBodyTemp = calculateTargetBodyTemperature(envTemp, coldProtection, config);
        double exchangeFactor = computeExchangeFactor(player, envTemp, currentBodyTemp, config);

        // Do not trap players in hypothermia/overheat when they are inside their effective comfort zone.
        if (Math.abs(targetBodyTemp - PlayerTemperatureData.DEFAULT_BODY_TEMPERATURE) < 1e-9
                && exchangeFactor < 1.0) {
            exchangeFactor = 1.0;
        }

        double nextBodyTemp = stepBodyTemperature(currentBodyTemp, envTemp, coldProtection, exchangeFactor, config);
        data.setBodyTemperature(nextBodyTemp);

        TemperatureState state = data.getState(config);
        applyThirstDrain(player, data, state, config);
        TemperatureEffects.apply(player, state, config);
        TemperatureNetworking.syncIfNeeded(player, data, state, config);
    }

    private static void applyThirstDrain(ServerPlayerEntity player, PlayerTemperatureData data, TemperatureState state, TemperatureConfig config) {
        double drain = Math.max(0.0, config.thirstBaseDrainPerUpdate);
        if (player.getVelocity().horizontalLengthSquared() > 0.0004) {
            drain += Math.max(0.0, config.thirstMoveDrainPerUpdate);
        }
        if (player.isSprinting()) {
            drain += Math.max(0.0, config.thirstSprintDrainPerUpdate);
        }
        if (state == TemperatureState.HOT) {
            drain += Math.max(0.0, config.thirstHotDrainPerUpdate);
        } else if (state == TemperatureState.OVERHEAT) {
            drain += Math.max(0.0, config.thirstOverheatDrainPerUpdate);
        }
        // Coefficients are tuned per second at a 20-tick update interval.
        drain *= Math.max(1, config.updateIntervalTicks) / 20.0;
        if (drain <= 0.0) {
            return;
        }

        double total = data.getThirstDrainBuffer() + drain;
        int whole = (int) total;
        if (whole > 0) {
            data.setThirst(data.getThirst() - whole);
            total -= whole;
        }
        data.setThirstDrainBuffer(total);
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

        if (player.inPowderSnow) {
            factor *= config.powderSnowExchangeMultiplier;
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
        return calculateTargetBodyTemperature(environmentTemperature, 0.0, config);
    }

    /**
     * Maps ambient environment temperature to an equilibrium target body temperature.
     * Clothing cold protection lowers the effective minimum comfort temperature so warm
     * gear prevents freezing in cold biomes without granting full immunity to extremes.
     */
    public static double calculateTargetBodyTemperature(
            double environmentTemperature,
            double coldProtection,
            TemperatureConfig config
    ) {
        double target = PlayerTemperatureData.DEFAULT_BODY_TEMPERATURE;
        double safeProtection = Double.isFinite(coldProtection) ? Math.max(0.0, Math.min(1.0, coldProtection)) : 0.0;
        double effectiveComfortMin = config.comfortMinEnvironmentTemperature
                - safeProtection * config.clothingColdComfortShift;

        if (environmentTemperature < effectiveComfortMin) {
            double excessCold = effectiveComfortMin - environmentTemperature;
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
        return calculateTemperatureDelta(bodyTemperature, environmentTemperature, 0.0, exchangeFactor, config);
    }

    public static double calculateTemperatureDelta(
            double bodyTemperature,
            double environmentTemperature,
            double coldProtection,
            double exchangeFactor,
            TemperatureConfig config
    ) {
        double targetBodyTemp = calculateTargetBodyTemperature(environmentTemperature, coldProtection, config);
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
        return stepBodyTemperature(bodyTemperature, environmentTemperature, 0.0, exchangeFactor, config);
    }

    public static double stepBodyTemperature(
            double bodyTemperature,
            double environmentTemperature,
            double coldProtection,
            double exchangeFactor,
            TemperatureConfig config
    ) {
        double delta = calculateTemperatureDelta(
                bodyTemperature,
                environmentTemperature,
                coldProtection,
                exchangeFactor,
                config
        );
        return clamp(bodyTemperature + delta, config.minBodyTemperature, config.maxBodyTemperature);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
