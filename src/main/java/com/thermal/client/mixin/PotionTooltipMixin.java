package com.thermal.client.mixin;

import com.thermal.client.tooltip.ThirstTooltipData;
import com.thermal.temperature.ThirstHelper;
import net.minecraft.client.item.TooltipData;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(Item.class)
public abstract class PotionTooltipMixin {
    @Inject(method = "getTooltipData", at = @At("HEAD"), cancellable = true)
    private void thermal$showThirstDrops(ItemStack stack, CallbackInfoReturnable<Optional<TooltipData>> cir) {
        try {
            if (ThirstHelper.isWaterBottle(stack)) {
                cir.setReturnValue(Optional.of(new ThirstTooltipData(ThirstHelper.getRestorePoints(stack))));
            }
        } catch (Throwable ignored) {
            // A broken tooltip component must never crash the game.
        }
    }
}
