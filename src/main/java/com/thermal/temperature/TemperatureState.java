package com.thermal.temperature;

/**
 * Qualitative body temperature states derived from configurable thresholds.
 */
public enum TemperatureState {
    CRITICAL_HYPOTHERMIA,
    COLD,
    COOL,
    NORMAL,
    HOT,
    OVERHEAT;

    public static TemperatureState fromTemperature(double bodyTemperature, TemperatureConfig config) {
        if (bodyTemperature < config.criticalColdThreshold) {
            return CRITICAL_HYPOTHERMIA;
        }
        if (bodyTemperature < config.coldThreshold) {
            return COLD;
        }
        if (bodyTemperature < config.coolThreshold) {
            return COOL;
        }
        if (bodyTemperature <= config.normalHighThreshold) {
            return NORMAL;
        }
        if (bodyTemperature <= config.hotThreshold) {
            return HOT;
        }
        return OVERHEAT;
    }
}
