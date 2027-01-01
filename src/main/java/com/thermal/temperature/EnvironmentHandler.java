package com.thermal.temperature;

import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.dimension.DimensionType;

/**
 * Computes ambient environment temperature (in Celsius) from dynamic world conditions
 * rather than a hardcoded biome table.
 */
public final class EnvironmentHandler {
    private static final double TICKS_PER_DAY = 24000.0;

    private EnvironmentHandler() {
    }

    public static double calculateEnvironmentTemperature(PlayerEntity player, TemperatureConfig config) {
        World world = player.getWorld();
        BlockPos pos = player.getBlockPos();
        Biome biome = world.getBiome(pos).value();
        DimensionType dimension = world.getDimension();

        boolean hasDayCycle = dimension.hasSkyLight() && !dimension.hasCeiling();
        boolean skyVisible = world.isSkyVisible(pos);
        Biome.Precipitation precipitation = world.isRaining() && skyVisible
                ? biome.getPrecipitation(pos)
                : Biome.Precipitation.NONE;

        double heatSourceBonus = calculateNearbyHeatSources(world, pos, config);

        return calculateFromFactors(
                biome.getTemperature(),
                pos.getY(),
                world.getSeaLevel(),
                world.getTimeOfDay(),
                hasDayCycle,
                dimension.ultrawarm(),
                precipitation,
                player.isTouchingWater(),
                player.isSubmergedInWater(),
                player.inPowderSnow,
                player.isInLava(),
                player.isOnFire(),
                heatSourceBonus,
                config
        );
    }

    public static double calculateFromFactors(
            float biomeTemperature,
            int playerY,
            int seaLevel,
            long timeOfDay,
            boolean hasDayCycle,
            boolean ultrawarm,
            Biome.Precipitation precipitation,
            boolean touchingWater,
            boolean submergedInWater,
            boolean inPowderSnow,
            boolean inLava,
            boolean onFire,
            double heatSourceBonus,
            TemperatureConfig config
    ) {
        double temp = config.biomeTempOffset + biomeTemperature * config.biomeTempScale;

        if (ultrawarm) {
            temp += config.ultrawarmDimensionModifier;
        }

        if (playerY > seaLevel) {
            temp -= (playerY - seaLevel) * config.altitudeCoolingPerBlock;
        }

        if (hasDayCycle) {
            // 0 = sunrise, 6000 = noon (+1), 12000 = sunset (0), 18000 = midnight (-1)
            double dayPhase = Math.floorMod(timeOfDay, (long) TICKS_PER_DAY) / TICKS_PER_DAY;
            temp += Math.sin(dayPhase * 2.0 * Math.PI) * config.dayNightAmplitude;
        }

        if (precipitation == Biome.Precipitation.SNOW) {
            temp += config.snowTemperatureModifier;
        } else if (precipitation == Biome.Precipitation.RAIN) {
            temp += config.rainTemperatureModifier;
        }

        if (touchingWater) {
            temp += config.inWaterTemperatureModifier;
        }
        if (submergedInWater) {
            temp += config.submergedWaterExtraModifier;
        }
        if (inPowderSnow) {
            temp += config.powderSnowTemperatureModifier;
        }

        if (inLava) {
            temp += config.inLavaTemperatureModifier;
        }
        if (onFire) {
            temp += config.onFireTemperatureModifier;
        }

        temp += Math.min(Math.max(0.0, heatSourceBonus), config.maxHeatSourceBonus);
        return temp;
    }

    public static double calculateNearbyHeatSources(World world, BlockPos center, TemperatureConfig config) {
        int radius = config.heatSourceSearchRadius;
        if (radius <= 0 || config.maxHeatSourceBonus <= 0.0) {
            return 0.0;
        }

        double maxRadiusSq = radius * radius;
        double totalHeat = 0.0;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        int cx = center.getX();
        int cy = center.getY();
        int cz = center.getZ();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int distSq = dx * dx + dy * dy + dz * dz;
                    if (distSq > maxRadiusSq) {
                        continue;
                    }

                    mutable.set(cx + dx, cy + dy, cz + dz);
                    double blockHeat = getBlockHeatStrength(world.getBlockState(mutable), config);
                    if (blockHeat <= 0.0) {
                        continue;
                    }

                    double distance = Math.sqrt(distSq);
                    double falloff = 1.0 - (distance / (radius + 1.0));
                    totalHeat += blockHeat * falloff;
                    if (totalHeat >= config.maxHeatSourceBonus) {
                        return config.maxHeatSourceBonus;
                    }
                }
            }
        }

        return Math.min(totalHeat, config.maxHeatSourceBonus);
    }

    public static double getBlockHeatStrength(BlockState state, TemperatureConfig config) {
        Block block = state.getBlock();

        if (block == Blocks.LAVA) {
            return config.lavaHeat;
        }
        if (block == Blocks.CAMPFIRE) {
            return CampfireBlock.isLitCampfire(state) ? config.campfireHeat : 0.0;
        }
        if (block == Blocks.SOUL_CAMPFIRE) {
            return CampfireBlock.isLitCampfire(state) ? config.soulCampfireHeat : 0.0;
        }
        if (block == Blocks.FIRE) {
            return config.fireHeat;
        }
        if (block == Blocks.SOUL_FIRE) {
            return config.soulFireHeat;
        }
        if (block == Blocks.FURNACE || block == Blocks.BLAST_FURNACE || block == Blocks.SMOKER) {
            return state.contains(AbstractFurnaceBlock.LIT) && state.get(AbstractFurnaceBlock.LIT)
                    ? config.litFurnaceHeat
                    : 0.0;
        }
        if (block == Blocks.MAGMA_BLOCK) {
            return config.magmaBlockHeat;
        }
        if (block == Blocks.TORCH || block == Blocks.WALL_TORCH || block == Blocks.LANTERN) {
            return config.torchOrLanternHeat;
        }
        if (block == Blocks.SOUL_TORCH || block == Blocks.SOUL_WALL_TORCH || block == Blocks.SOUL_LANTERN) {
            return config.soulTorchOrLanternHeat;
        }

        return 0.0;
    }
}
