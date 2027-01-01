package com.thermal.temperature;

/**
 * Tunable coefficients for environment temperature, heat exchange, state thresholds,
 * networking, effects, death behavior, and HUD display.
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
    public double powderSnowTemperatureModifier = -15.0;
    public double powderSnowExchangeMultiplier = 1.5;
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

    // Clothing balance: cold comfort shift (degrees C at protection = 1.0) and full-set tier bonuses
    public double clothingColdComfortShift = 28.0;
    public double tier1SetBonus = 0.02;
    public double tier2SetBonus = 0.04;
    public double tier3SetBonus = 0.06;

    // Goat hide loot drop settings (base chance in [0.0, 1.0], bonus per Looting level)
    public float goatHideDropChance = 0.25f;
    public float goatHideLootingBonus = 0.10f;

    // Thermos drink temperature adjustments (degrees C per sip)
    public double thermosHotDrinkBonus = 1.0;
    public double thermosColdDrinkBonus = 1.0;

    // Thirst: 0-20 points (10 icons). A thermos sip restores this many points.
    // Drain values are per update at the default 20-tick interval (1 s); TemperatureManager
    // rescales them if updateIntervalTicks differs. Full bar (20) empties in roughly:
    // standing still ~66 min, walking ~26 min, sprinting ~6 min, sprinting while overheated ~3 min.
    public int thirstSipRestore = 7;
    public int waterBottleThirstRestore = 5;
    public float thirstBaseDrainPerUpdate = 0.005f;
    public float thirstMoveDrainPerUpdate = 0.008f;
    public float thirstSprintDrainPerUpdate = 0.045f;
    public float thirstHotDrainPerUpdate = 0.025f;
    public float thirstOverheatDrainPerUpdate = 0.055f;

    // Network synchronization settings
    public int syncIntervalUpdates = 5;
    public double syncBodyChangeThreshold = 0.05;
    public double syncEnvironmentChangeThreshold = 0.5;

    // Temperature state effect settings
    public int effectDurationTicks = 100;
    public int effectRefreshThresholdTicks = 40;
    public int coldSlownessAmplifier = 0;
    public int criticalColdSlownessAmplifier = 1;
    public float hotExhaustionPerUpdate = 0.35f;
    public float overheatExhaustionPerUpdate = 0.70f;
    public int criticalDamageIntervalUpdates = 3;
    public float criticalColdDamage = 1.0f;
    public float overheatDamage = 1.0f;

    // Client HUD settings (offsets are relative to the centered gap between health and hunger bars)
    public boolean enableHud = true;
    public int hudOffsetX = 0;
    public int hudOffsetY = 0;

    public static TemperatureConfig defaults() {
        return new TemperatureConfig();
    }
}
