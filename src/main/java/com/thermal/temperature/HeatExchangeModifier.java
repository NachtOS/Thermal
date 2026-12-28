package com.thermal.temperature;

import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Extensible hook that scales the heat-exchange coefficient K.
 * Values below 1.0 slow temperature change (e.g., thermal insulation);
 * values above 1.0 speed it up (e.g., wetness or wind chill).
 */
@FunctionalInterface
public interface HeatExchangeModifier {
    double getFactor(ServerPlayerEntity player, double environmentTemperature, double bodyTemperature);
}
