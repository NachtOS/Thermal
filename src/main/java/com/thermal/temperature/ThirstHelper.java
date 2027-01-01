package com.thermal.temperature;

import com.thermal.ThermalMod;
import com.thermal.item.ThermosItem;
import com.thermal.network.TemperatureNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtil;
import net.minecraft.potion.Potions;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Shared thirst-restore values for drinkable items (thermos sips, vanilla water bottles).
 */
public final class ThirstHelper {
    private ThirstHelper() {
    }

    public static boolean isWaterBottle(ItemStack stack) {
        return stack != null && !stack.isEmpty()
                && stack.getItem() == Items.POTION
                && PotionUtil.getPotion(stack) == Potions.WATER;
    }

    public static int getRestorePoints(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        TemperatureConfig config = ThermalMod.getConfig();
        if (isWaterBottle(stack)) {
            return Math.max(0, config.waterBottleThirstRestore);
        }
        if (stack.getItem() instanceof ThermosItem && ThermosItem.getSips(stack) > 0) {
            return Math.max(0, config.thirstSipRestore);
        }
        return 0;
    }

    public static void restore(ServerPlayerEntity player, int amount) {
        if (amount <= 0) {
            return;
        }
        PlayerTemperatureData data = PlayerTemperatureData.get(player);
        data.restoreThirst(amount);
        TemperatureNetworking.sendSnapshot(player, data.getBodyTemperature(), data.getEnvironmentTemperature(), data.getState(ThermalMod.getConfig()), data.getThirst());
    }
}
