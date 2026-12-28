package com.thermal.inventory;

import com.thermal.clothing.ClothingItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;

/**
 * Slot layout coordinates and Shift+click transfer logic for the player clothing slot.
 */
public final class ClothingScreenHandler {
    // Directly above the vanilla offhand slot (77, 62), inside the 176x166 inventory frame.
    public static final int CLOTHING_SLOT_X = 77;
    public static final int CLOTHING_SLOT_Y = 44;

    private static final int PLAYER_INV_START = PlayerScreenHandler.INVENTORY_START;
    private static final int PLAYER_HOTBAR_END = PlayerScreenHandler.HOTBAR_END;

    @FunctionalInterface
    public interface InsertItemCallback {
        boolean insert(ItemStack stack, int startIndex, int endIndex, boolean fromLast);
    }

    private ClothingScreenHandler() {
    }

    public static ClothingSlot createSlot(PlayerEntity owner) {
        return new ClothingSlot(ClothingInventory.get(owner), ClothingInventory.SLOT_INDEX, CLOTHING_SLOT_X, CLOTHING_SLOT_Y);
    }

    /**
     * Handles Shift+click transfers involving the clothing slot.
     *
     * @return {@code null} to fall back to vanilla {@code quickMove}, or the transferred
     * {@link ItemStack} (possibly {@link ItemStack#EMPTY}) when handled here.
     */
    public static ItemStack handleQuickMove(
            PlayerScreenHandler handler,
            PlayerEntity player,
            int slotIndex,
            Slot clothingSlot,
            InsertItemCallback insertItem
    ) {
        if (clothingSlot == null || slotIndex < 0 || slotIndex >= handler.slots.size()) {
            return null;
        }

        int clothingSlotId = clothingSlot.id;

        if (slotIndex == clothingSlotId) {
            if (!clothingSlot.hasStack()) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = clothingSlot.getStack();
            ItemStack original = stack.copy();
            if (!insertItem.insert(stack, PLAYER_INV_START, PLAYER_HOTBAR_END, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                clothingSlot.setStack(ItemStack.EMPTY);
            } else {
                clothingSlot.markDirty();
            }
            if (stack.getCount() == original.getCount()) {
                return ItemStack.EMPTY;
            }
            clothingSlot.onTakeItem(player, stack);
            return original;
        }

        if (slotIndex >= PLAYER_INV_START && slotIndex < PLAYER_HOTBAR_END) {
            Slot sourceSlot = handler.slots.get(slotIndex);
            if (!sourceSlot.hasStack()) {
                return null;
            }
            ItemStack stack = sourceSlot.getStack();
            if (!(stack.getItem() instanceof ClothingItem) || clothingSlot.hasStack()) {
                return null;
            }

            ItemStack original = stack.copy();
            if (!insertItem.insert(stack, clothingSlotId, clothingSlotId + 1, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                sourceSlot.setStack(ItemStack.EMPTY);
            } else {
                sourceSlot.markDirty();
            }
            if (stack.getCount() == original.getCount()) {
                return ItemStack.EMPTY;
            }
            sourceSlot.onTakeItem(player, stack);
            return original;
        }

        return null;
    }
}
