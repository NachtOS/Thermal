package com.thermal.temperature;

import net.minecraft.entity.player.PlayerEntity;

public interface TemperatureDataHolder {
    PlayerTemperatureData thermal$getData();

    static PlayerTemperatureData get(PlayerEntity player) {
        return ((TemperatureDataHolder) player).thermal$getData();
    }
}
