package com.thermal.client.mixin;

import com.thermal.ThermalMod;
import com.thermal.clothing.ClothingSlotType;
import com.thermal.inventory.ClothingInventory;
import com.thermal.inventory.ClothingScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryScreen.class)
public abstract class ClothingScreenMixin extends HandledScreen<PlayerScreenHandler> {
    private static final Identifier CLOTHING_PANEL_TEXTURE = ThermalMod.id("textures/gui/clothing_slots_background.png");

    protected ClothingScreenMixin(PlayerScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
    }

    @Inject(method = "drawBackground", at = @At("TAIL"))
    private void thermal$drawClothingSlots(DrawContext context, float delta, int mouseX, int mouseY, CallbackInfo ci) {
        if (this.client == null || this.client.player == null) {
            return;
        }

        context.drawTexture(
                CLOTHING_PANEL_TEXTURE,
                this.x + ClothingScreenHandler.CLOTHING_PANEL_X,
                this.y,
                0, 0,
                ClothingScreenHandler.CLOTHING_PANEL_WIDTH, this.backgroundHeight,
                ClothingScreenHandler.CLOTHING_PANEL_WIDTH, this.backgroundHeight
        );

        ClothingInventory inventory = ClothingInventory.get(this.client.player);
        for (ClothingSlotType type : ClothingSlotType.values()) {
            if (inventory.isEmpty(type.getSlotIndex())) {
                Identifier icon = ThermalMod.id("textures/gui/empty_clothing_slot_" + type.getId() + ".png");
                context.drawTexture(
                        icon,
                        this.x + ClothingScreenHandler.slotX(type),
                        this.y + ClothingScreenHandler.slotY(type),
                        0, 0, 16, 16, 16, 16
                );
            }
        }
    }

    @Inject(method = "isClickOutsideBounds", at = @At("HEAD"), cancellable = true)
    private void thermal$keepClicksInsideClothingPanel(
            double mouseX,
            double mouseY,
            int left,
            int top,
            int button,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (mouseX >= left + ClothingScreenHandler.CLOTHING_PANEL_X
                && mouseX < left
                && mouseY >= top
                && mouseY < top + this.backgroundHeight) {
            cir.setReturnValue(false);
        }
    }
}
