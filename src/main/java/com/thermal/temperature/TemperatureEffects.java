package com.thermal.temperature;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Applies gameplay effects for the player's current {@link TemperatureState}
 * without re-applying identical status effects every update.
 */
public final class TemperatureEffects {
    private static final Map<UUID, Integer> DAMAGE_COUNTERS = new HashMap<>();

    private TemperatureEffects() {
    }

    public static void apply(ServerPlayerEntity player, TemperatureState state, TemperatureConfig config) {
        UUID uuid = player.getUuid();

        switch (state) {
            case CRITICAL_HYPOTHERMIA -> {
                ensureEffect(player, StatusEffects.SLOWNESS, config.criticalColdSlownessAmplifier, config);
                if (shouldDealCriticalDamage(uuid, config)) {
                    player.damage(player.getDamageSources().freeze(), config.criticalColdDamage);
                }
            }
            case COLD -> {
                ensureEffect(player, StatusEffects.SLOWNESS, config.coldSlownessAmplifier, config);
                DAMAGE_COUNTERS.remove(uuid);
            }
            case HOT -> {
                player.addExhaustion(config.hotExhaustionPerUpdate);
                DAMAGE_COUNTERS.remove(uuid);
            }
            case OVERHEAT -> {
                player.addExhaustion(config.overheatExhaustionPerUpdate);
                if (shouldDealCriticalDamage(uuid, config)) {
                    player.damage(player.getDamageSources().hotFloor(), config.overheatDamage);
                }
            }
            case COOL, NORMAL -> DAMAGE_COUNTERS.remove(uuid);
        }
    }

    public static void clearPlayer(UUID uuid) {
        DAMAGE_COUNTERS.remove(uuid);
    }

    private static boolean shouldDealCriticalDamage(UUID uuid, TemperatureConfig config) {
        int interval = Math.max(1, config.criticalDamageIntervalUpdates);
        int count = DAMAGE_COUNTERS.getOrDefault(uuid, 0) + 1;
        if (count >= interval) {
            DAMAGE_COUNTERS.put(uuid, 0);
            return true;
        }
        DAMAGE_COUNTERS.put(uuid, count);
        return false;
    }

    public static boolean shouldApplyEffect(
            StatusEffectInstance current,
            int targetAmplifier,
            int refreshThresholdTicks
    ) {
        if (current == null) {
            return true;
        }
        if (current.getAmplifier() < targetAmplifier) {
            return true;
        }
        return current.getAmplifier() == targetAmplifier && current.getDuration() < refreshThresholdTicks;
    }

    private static void ensureEffect(
            ServerPlayerEntity player,
            StatusEffect effect,
            int amplifier,
            TemperatureConfig config
    ) {
        StatusEffectInstance current = player.getStatusEffect(effect);
        if (shouldApplyEffect(current, amplifier, config.effectRefreshThresholdTicks)) {
            player.addStatusEffect(new StatusEffectInstance(
                    effect,
                    config.effectDurationTicks,
                    amplifier,
                    true,
                    false,
                    true
            ));
        }
    }
}
