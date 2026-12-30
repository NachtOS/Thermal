package com.thermal.mixin;

import com.thermal.inventory.ClothingScreenHandler;
import com.thermal.inventory.ClothingSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerScreenHandler.class)
public abstract class PlayerScreenHandlerMixin extends ScreenHandler {
    @Unique
    private ClothingSlot[] thermal$clothingSlots;

    protected PlayerScreenHandlerMixin(ScreenHandlerType<?> type, int syncId) {
        super(type, syncId);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void thermal$addClothingSlots(PlayerInventory inventory, boolean onServer, PlayerEntity owner, CallbackInfo ci) {
        this.thermal$clothingSlots = ClothingScreenHandler.createSlots(owner);
        for (ClothingSlot slot : this.thermal$clothingSlots) {
            this.addSlot(slot);
        }
    }

    @Inject(method = "quickMove", at = @At("HEAD"), cancellable = true)
    private void thermal$quickMoveClothing(PlayerEntity player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = ClothingScreenHandler.handleQuickMove(
                (PlayerScreenHandler) (Object) this,
                player,
                slotIndex,
                this.thermal$clothingSlots,
                this::insertItem
        );
        if (result != null) {
            cir.setReturnValue(result);
        }
    }
}
