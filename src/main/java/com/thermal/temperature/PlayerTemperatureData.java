package com.thermal.temperature;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;

/**
 * Per-player body temperature state persisted in player NBT.
 */
public class PlayerTemperatureData {
    public static final double DEFAULT_BODY_TEMPERATURE = 36.6;
    public static final String NBT_KEY = "thermal";
    public static final String BODY_TEMPERATURE_KEY = "body_temperature";

    private double bodyTemperature = DEFAULT_BODY_TEMPERATURE;
    private transient double environmentTemperature = 20.0;

    public double getBodyTemperature() {
        return this.bodyTemperature;
    }

    public double getEnvironmentTemperature() {
        return this.environmentTemperature;
    }

    public void setEnvironmentTemperature(double environmentTemperature) {
        if (Double.isFinite(environmentTemperature)) {
            this.environmentTemperature = environmentTemperature;
        }
    }

    public TemperatureState getState(TemperatureConfig config) {
        return TemperatureState.fromTemperature(this.bodyTemperature, config);
    }

    public void setBodyTemperature(double bodyTemperature) {
        if (!Double.isFinite(bodyTemperature)) {
            throw new IllegalArgumentException("Body temperature must be a finite number, got: " + bodyTemperature);
        }
        this.bodyTemperature = bodyTemperature;
    }

    public void reset() {
        this.bodyTemperature = DEFAULT_BODY_TEMPERATURE;
    }

    public void copyFrom(PlayerTemperatureData other) {
        setBodyTemperature(other.bodyTemperature);
    }

    public void writeToNbt(NbtCompound rootNbt) {
        NbtCompound dataNbt = rootNbt.contains(NBT_KEY, NbtElement.COMPOUND_TYPE)
                ? rootNbt.getCompound(NBT_KEY).copy()
                : new NbtCompound();
        dataNbt.putDouble(BODY_TEMPERATURE_KEY, this.bodyTemperature);
        rootNbt.put(NBT_KEY, dataNbt);
    }

    public void readFromNbt(NbtCompound rootNbt) {
        if (!rootNbt.contains(NBT_KEY, NbtElement.COMPOUND_TYPE)) {
            reset();
            return;
        }

        NbtCompound dataNbt = rootNbt.getCompound(NBT_KEY);
        if (!dataNbt.contains(BODY_TEMPERATURE_KEY, NbtElement.NUMBER_TYPE)) {
            reset();
            return;
        }

        double value = dataNbt.getDouble(BODY_TEMPERATURE_KEY);
        if (Double.isFinite(value)) {
            this.bodyTemperature = value;
        } else {
            reset();
        }
    }

    public static PlayerTemperatureData get(PlayerEntity player) {
        return TemperatureDataHolder.get(player);
    }

    public static void registerEvents() {
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            if (alive) {
                get(newPlayer).copyFrom(get(oldPlayer));
            } else {
                get(newPlayer).reset();
            }
        });
    }
}
