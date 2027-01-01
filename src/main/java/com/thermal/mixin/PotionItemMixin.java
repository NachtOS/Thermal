package com.thermal.mixin;

import com.thermal.ThermalMod;
import com.thermal.temperature.ThirstHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PotionItem.class)
public abstract class PotionItemMixin {
    @Inject(method = "finishUsing", at = @At("HEAD"))
    private void thermal$restoreThirstOnWaterBottle(ItemStack stack, World world, LivingEntity user, CallbackInfoReturnable<ItemStack> cir) {
        if (!world.isClient && user instanceof ServerPlayerEntity player && ThirstHelper.isWaterBottle(stack)) {
            ThirstHelper.restore(player, ThermalMod.getConfig().waterBottleThirstRestore);
        }
    }
}
