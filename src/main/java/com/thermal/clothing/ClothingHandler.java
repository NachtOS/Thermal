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
 * Computes combined thermal protection of equipped clothing (including the full-set
 * bonus when all four category slots hold items of the same tier) and integrates it
 * into {@link TemperatureManager}.
 */
public final class ClothingHandler {
    public static final double MAX_TOTAL_PROTECTION = 0.95;
    private static final int FULL_SET_SIZE = ClothingSlotType.values().length;

    private static Function<PlayerEntity, List<ItemStack>> equipmentProvider = player -> List.of();

    private ClothingHandler() {
    }

    public static void register() {
        TemperatureManager.registerModifier(ClothingHandler::computeExchangeFactor);
        TemperatureManager.setColdProtectionProvider(ClothingHandler::computeColdProtection);
    }

    /**
     * Binds the source of equipped thermal clothing stacks (connected to
     * {@link com.thermal.inventory.ClothingInventory}).
     */
    public static void setEquipmentProvider(Function<PlayerEntity, List<ItemStack>> provider) {
        equipmentProvider = Objects.requireNonNull(provider, "provider must not be null");
    }

    public static List<ItemStack> getEquippedClothing(PlayerEntity player) {
        return equipmentProvider.apply(player);
    }

    public static double computeColdProtection(ServerPlayerEntity player) {
        return calculateTotalProtection(getEquippedClothing(player), true, ThermalMod.getConfig());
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
        double coldProtection = calculateTotalProtection(equipped, true, config);
        double targetTemperature = TemperatureManager.calculateTargetBodyTemperature(
                environmentTemperature,
                coldProtection,
                config
        );
        boolean cooling = targetTemperature < bodyTemperature;
        double protection = cooling ? coldProtection : calculateTotalProtection(equipped, false, config);
        return Math.max(config.minExchangeFactor, 1.0 - protection);
    }

    public static double calculateTotalProtection(Iterable<ItemStack> equipped, boolean cooling) {
        return calculateTotalProtection(equipped, cooling, ThermalMod.getConfig());
    }

    public static double calculateTotalProtection(
            Iterable<ItemStack> equipped,
            boolean cooling,
            TemperatureConfig config
    ) {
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

        int fullSetTier = getFullSetTier(equipped);
        if (fullSetTier > 0) {
            total += getSetBonus(fullSetTier, config);
        }

        return Math.min(MAX_TOTAL_PROTECTION, Math.max(0.0, total));
    }

    /**
     * Returns the common tier (1, 2, 3, ...) if all four unique clothing slots are filled
     * with registered clothing items of the exact same tier; otherwise returns {@code 0}.
     */
    public static int getFullSetTier(Iterable<ItemStack> equipped) {
        int commonTier = 0;
        int matchedSlotsMask = 0;
        int count = 0;

        for (ItemStack stack : equipped) {
            if (stack == null || stack.isEmpty()) {
                return 0;
            }
            Optional<ClothingRegistry.ClothingProperties> propsOpt = ClothingRegistry.getProperties(stack.getItem());
            if (propsOpt.isEmpty()) {
                return 0;
            }
            ClothingRegistry.ClothingProperties props = propsOpt.get();
            int slotBit = 1 << props.slotType().getSlotIndex();
            if ((matchedSlotsMask & slotBit) != 0) {
                return 0;
            }
            matchedSlotsMask |= slotBit;

            if (commonTier == 0) {
                commonTier = props.tier();
            } else if (commonTier != props.tier()) {
                return 0;
            }
            count++;
        }

        return count == FULL_SET_SIZE ? commonTier : 0;
    }

    public static double getSetBonus(int tier, TemperatureConfig config) {
        return switch (tier) {
            case 1 -> config.tier1SetBonus;
            case 2 -> config.tier2SetBonus;
            case 3 -> config.tier3SetBonus;
            default -> 0.0;
        };
    }
}
