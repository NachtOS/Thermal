package com.thermal.client.mixin;

import com.thermal.client.tooltip.ThirstTooltipData;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.client.item.TooltipData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TooltipComponent.class)
public interface TooltipComponentMixin {
    // Vanilla TooltipComponent.of(TooltipData) only accepts BundleTooltipData and
    // throws "Unknown TooltipComponent" for custom data; return ours directly.
    @Inject(
            at = @At("HEAD"),
            method = "of(Lnet/minecraft/client/item/TooltipData;)Lnet/minecraft/client/gui/tooltip/TooltipComponent;",
            cancellable = true
    )
    private static void thermal$ofThirst(TooltipData data, CallbackInfoReturnable<TooltipComponent> cir) {
        if (data instanceof ThirstTooltipData) {
            cir.setReturnValue((TooltipComponent) data);
        }
    }
}
