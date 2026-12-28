package com.thermal.temperature;

/**
 * Tunable coefficients for environment temperature calculation.
 * Will be extended in later stages with heat-exchange, threshold, effect, and HUD settings.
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

    public static TemperatureConfig defaults() {
        return new TemperatureConfig();
    }
}
