package com.thermal.client.mixin;

import com.thermal.ThermalMod;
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

@Mixin(InventoryScreen.class)
public abstract class ClothingScreenMixin extends HandledScreen<PlayerScreenHandler> {
    private static final Identifier VANILLA_INVENTORY_TEXTURE = new Identifier("minecraft", "textures/gui/container/inventory.png");
    private static final Identifier EMPTY_CLOTHING_SLOT_ICON = ThermalMod.id("textures/gui/empty_clothing_slot.png");

    protected ClothingScreenMixin(PlayerScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
    }

    @Inject(method = "drawBackground", at = @At("TAIL"))
    private void thermal$drawClothingSlot(DrawContext context, float delta, int mouseX, int mouseY, CallbackInfo ci) {
        if (this.client == null || this.client.player == null) {
            return;
        }

        int slotX = this.x + ClothingScreenHandler.CLOTHING_SLOT_X;
        int slotY = this.y + ClothingScreenHandler.CLOTHING_SLOT_Y;

        // Draw vanilla 18x18 recessed slot border copied from the helmet slot region (7, 7).
        context.drawTexture(VANILLA_INVENTORY_TEXTURE, slotX - 1, slotY - 1, 7, 7, 18, 18);

        if (!ClothingInventory.get(this.client.player).hasClothing()) {
            context.drawTexture(EMPTY_CLOTHING_SLOT_ICON, slotX, slotY, 0, 0, 16, 16, 16, 16);
        }
    }
}
