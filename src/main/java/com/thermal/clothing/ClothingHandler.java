package com.thermal.clothing;

import com.thermal.ThermalMod;
import com.thermal.temperature.TemperatureConfig;
import com.thermal.temperature.TemperatureManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Computes combined thermal protection of equipped clothing and integrates it
 * into {@link TemperatureManager} as a heat-exchange modifier.
 */
public final class ClothingHandler {
    public static final double MAX_TOTAL_PROTECTION = 0.95;

    private static Function<PlayerEntity, List<ItemStack>> equipmentProvider = player -> List.of();

    private ClothingHandler() {
    }

    public static void register() {
        TemperatureManager.registerModifier(ClothingHandler::computeExchangeFactor);
    }

    /**
     * Binds the source of equipped thermal clothing stacks (connected to the dedicated
     * inventory slot in the next stage).
     */
    public static void setEquipmentProvider(Function<PlayerEntity, List<ItemStack>> provider) {
        equipmentProvider = Objects.requireNonNull(provider, "provider must not be null");
    }

    public static List<ItemStack> getEquippedClothing(PlayerEntity player) {
        return equipmentProvider.apply(player);
    }

    public static double computeExchangeFactor(
            ServerPlayerEntity player,
            double environmentTemperature,
            double bodyTemperature
    ) {
        List<ItemStack> equipped = getEquippedClothing(player);
        return calculateExchangeFactor(equipped, environmentTemperature, bodyTemperature, ThermalMod.getConfig());
    }

    public static double calculateExchangeFactor(
            Iterable<ItemStack> equipped,
            double environmentTemperature,
            double bodyTemperature,
            TemperatureConfig config
    ) {
        double targetTemperature = TemperatureManager.calculateTargetBodyTemperature(environmentTemperature, config);
        boolean cooling = targetTemperature < bodyTemperature;
        double protection = calculateTotalProtection(equipped, cooling);
        return Math.max(config.minExchangeFactor, 1.0 - protection);
    }

    public static double calculateTotalProtection(Iterable<ItemStack> equipped, boolean cooling) {
        double total = 0.0;
        for (ItemStack stack : equipped) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            Optional<ClothingRegistry.ClothingProperties> props = ClothingRegistry.getProperties(stack.getItem());
            if (props.isPresent()) {
                total += cooling ? props.get().insulation() : props.get().heatResistance();
            }
        }
        return Math.min(MAX_TOTAL_PROTECTION, Math.max(0.0, total));
    }
}
