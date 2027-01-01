package com.thermal.network;

import com.thermal.ThermalMod;
import com.thermal.temperature.EnvironmentHandler;
import com.thermal.temperature.PlayerTemperatureData;
import com.thermal.temperature.TemperatureConfig;
import com.thermal.temperature.TemperatureEffects;
import com.thermal.temperature.TemperatureState;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Server-to-client synchronization for body temperature, environment temperature, state, and thirst.
 * Sends snapshots periodically or on meaningful change instead of every tick.
 */
public final class TemperatureNetworking {
    public static final Identifier TEMPERATURE_SYNC_ID = ThermalMod.id("temperature_sync");

    private record SyncSnapshot(
            double bodyTemperature,
            double environmentTemperature,
            TemperatureState state,
            int thirst,
            int updatesSinceLastSync
    ) {
    }

    private static final Map<UUID, SyncSnapshot> LAST_SYNCED = new HashMap<>();

    private TemperatureNetworking() {
    }

    public static void registerServer() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            TemperatureConfig config = ThermalMod.getConfig();
            PlayerTemperatureData data = PlayerTemperatureData.get(player);
            double envTemp = EnvironmentHandler.calculateEnvironmentTemperature(player, config);
            data.setEnvironmentTemperature(envTemp);
            TemperatureState state = data.getState(config);
            sendSnapshot(player, data.getBodyTemperature(), envTemp, state, data.getThirst());
            LAST_SYNCED.put(player.getUuid(), new SyncSnapshot(data.getBodyTemperature(), envTemp, state, data.getThirst(), 0));
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID uuid = handler.getPlayer().getUuid();
            LAST_SYNCED.remove(uuid);
            TemperatureEffects.clearPlayer(uuid);
        });
    }

    public static void syncIfNeeded(
            ServerPlayerEntity player,
            PlayerTemperatureData data,
            TemperatureState state,
            TemperatureConfig config
    ) {
        UUID uuid = player.getUuid();
        double bodyTemp = data.getBodyTemperature();
        double envTemp = data.getEnvironmentTemperature();
        int thirst = data.getThirst();
        SyncSnapshot previous = LAST_SYNCED.get(uuid);

        boolean shouldSend;
        int nextUpdates;
        if (previous == null) {
            shouldSend = true;
            nextUpdates = 0;
        } else {
            int elapsed = previous.updatesSinceLastSync() + 1;
            shouldSend = state != previous.state()
                    || thirst != previous.thirst()
                    || Math.abs(bodyTemp - previous.bodyTemperature()) >= config.syncBodyChangeThreshold
                    || Math.abs(envTemp - previous.environmentTemperature()) >= config.syncEnvironmentChangeThreshold
                    || elapsed >= Math.max(1, config.syncIntervalUpdates);
            nextUpdates = shouldSend ? 0 : elapsed;
        }

        if (shouldSend) {
            sendSnapshot(player, bodyTemp, envTemp, state, thirst);
            LAST_SYNCED.put(uuid, new SyncSnapshot(bodyTemp, envTemp, state, thirst, 0));
        } else {
            LAST_SYNCED.put(uuid, new SyncSnapshot(
                    previous.bodyTemperature(),
                    previous.environmentTemperature(),
                    previous.state(),
                    previous.thirst(),
                    nextUpdates
            ));
        }
    }

    public static void sendSnapshot(
            ServerPlayerEntity player,
            double bodyTemperature,
            double environmentTemperature,
            TemperatureState state,
            int thirst
    ) {
        if (!ServerPlayNetworking.canSend(player, TEMPERATURE_SYNC_ID)) {
            return;
        }

        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeDouble(bodyTemperature);
        buf.writeDouble(environmentTemperature);
        buf.writeVarInt(state.ordinal());
        buf.writeVarInt(Math.max(0, Math.min(PlayerTemperatureData.MAX_THIRST, thirst)));
        ServerPlayNetworking.send(player, TEMPERATURE_SYNC_ID, buf);
    }

    public static boolean shouldSync(
            double prevBody,
            double prevEnv,
            TemperatureState prevState,
            int prevThirst,
            double newBody,
            double newEnv,
            TemperatureState newState,
            int newThirst,
            int elapsedUpdates,
            TemperatureConfig config
    ) {
        return newState != prevState
                || prevThirst != newThirst
                || Math.abs(newBody - prevBody) >= config.syncBodyChangeThreshold
                || Math.abs(newEnv - prevEnv) >= config.syncEnvironmentChangeThreshold
                || elapsedUpdates >= Math.max(1, config.syncIntervalUpdates);
    }
}
