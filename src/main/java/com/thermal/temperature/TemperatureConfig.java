package com.thermal.temperature;

/**
 * Tunable coefficients for environment temperature, heat exchange, and state thresholds.
 * Will be extended in later stages with effect and HUD settings.
 */
public class TemperatureConfig {
    // Biome temperature linear mapping: baseC = biomeTempOffset + biome.getTemperature() * biomeTempScale
    public double biomeTempOffset = 2.0;
    public double biomeTempScale = 18.0;

    // Altitude cooling above sea level (degrees C per block)
    public double altitudeCoolingPerBlock = 0.06;

    // Day/night sinusoidal swing amplitude in sky-lit dimensions without ceiling
    public double dayNightAmplitude = 5.0;

    // Weather cooling when exposed to sky during precipitation
    public double rainTemperatureModifier = -4.0;
    public double snowTemperatureModifier = -6.0;

    // Water and direct hazard modifiers
    public double inWaterTemperatureModifier = -6.0;
    public double submergedWaterExtraModifier = -3.0;
    public double inLavaTemperatureModifier = 45.0;
    public double onFireTemperatureModifier = 20.0;

    // Dimension modifier for ultrawarm dimensions (e.g. Nether)
    public double ultrawarmDimensionModifier = 12.0;

    // Nearby block heat sources
    public int heatSourceSearchRadius = 4;
    public double maxHeatSourceBonus = 25.0;

    public double lavaHeat = 18.0;
    public double campfireHeat = 16.0;
    public double soulCampfireHeat = 10.0;
    public double fireHeat = 14.0;
    public double soulFireHeat = 9.0;
    public double litFurnaceHeat = 10.0;
    public double magmaBlockHeat = 6.0;
    public double torchOrLanternHeat = 3.0;
    public double soulTorchOrLanternHeat = 1.5;

    // Heat-exchange model settings
    public int updateIntervalTicks = 20;
    public double comfortMinEnvironmentTemperature = 12.0;
    public double comfortMaxEnvironmentTemperature = 28.0;
    public double coldTargetScale = 0.25;
    public double heatTargetScale = 0.20;

    public double coolingRateCoefficient = 0.01;
    public double heatingRateCoefficient = 0.01;
    public double waterExchangeMultiplier = 1.5;
    public double minExchangeFactor = 0.05;
    public double maxTemperatureChangePerUpdate = 0.15;

    public double minBodyTemperature = 25.0;
    public double maxBodyTemperature = 45.0;

    // Body temperature state thresholds (degrees C)
    public double criticalColdThreshold = 34.0;
    public double coldThreshold = 35.5;
    public double coolThreshold = 36.0;
    public double normalHighThreshold = 37.5;
    public double hotThreshold = 39.0;

    // Clothing death behavior (drops only when keepInventory game rule is false)
    public boolean dropClothingOnDeath = true;

    public static TemperatureConfig defaults() {
        return new TemperatureConfig();
    }
}
