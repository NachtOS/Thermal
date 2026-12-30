package com.thermal.inventory;

import com.thermal.clothing.ClothingItem;
import com.thermal.clothing.ClothingSlotType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;

/**
 * Slot layout coordinates and Shift+click transfer logic for the four clothing slots.
 */
public final class ClothingScreenHandler {
    // Four rows immediately left of the vanilla armor column (x = 8..26).
    public static final int CLOTHING_SLOT_X = -11;
    public static final int CLOTHING_SLOT_Y = 8;
    // Left-hand GUI wing drawn behind these slots, relative to the inventory screen origin.
    public static final int CLOTHING_PANEL_X = -20;
    public static final int CLOTHING_PANEL_WIDTH = 27;

    private static final int PLAYER_INV_START = PlayerScreenHandler.INVENTORY_START;
    private static final int PLAYER_HOTBAR_END = PlayerScreenHandler.HOTBAR_END;

    @FunctionalInterface
    public interface InsertItemCallback {
        boolean insert(ItemStack stack, int startIndex, int endIndex, boolean fromLast);
    }

    private ClothingScreenHandler() {
    }

    public static int slotX(ClothingSlotType type) {
        return CLOTHING_SLOT_X;
    }

    public static int slotY(ClothingSlotType type) {
        return CLOTHING_SLOT_Y + 18 * type.getSlotIndex();
    }

    public static ClothingSlot[] createSlots(PlayerEntity owner) {
        ClothingInventory inventory = ClothingInventory.get(owner);
        ClothingSlot[] slots = new ClothingSlot[ClothingInventory.SIZE];
        for (ClothingSlotType type : ClothingSlotType.values()) {
            int index = type.getSlotIndex();
            slots[index] = new ClothingSlot(inventory, index, slotX(type), slotY(type));
        }
        return slots;
    }

    /**
     * Handles Shift+click transfers involving the clothing slots.
     *
     * @return {@code null} to fall back to vanilla {@code quickMove}, or the transferred
     * {@link ItemStack} (possibly {@link ItemStack#EMPTY}) when handled here.
     */
    public static ItemStack handleQuickMove(
            PlayerScreenHandler handler,
            PlayerEntity player,
            int slotIndex,
            ClothingSlot[] clothingSlots,
            InsertItemCallback insertItem
    ) {
        if (clothingSlots == null || slotIndex < 0 || slotIndex >= handler.slots.size()) {
            return null;
        }

        for (ClothingSlot clothingSlot : clothingSlots) {
            if (slotIndex == clothingSlot.id) {
                return transferToPlayerInventory(clothingSlot, player, insertItem);
            }
        }

        if (slotIndex >= PLAYER_INV_START && slotIndex < PLAYER_HOTBAR_END) {
            Slot sourceSlot = handler.slots.get(slotIndex);
            if (!sourceSlot.hasStack()) {
                return null;
            }
            ItemStack stack = sourceSlot.getStack();
            if (!(stack.getItem() instanceof ClothingItem clothingItem)) {
                return null;
            }

            int categoryIndex = clothingItem.getSlotType().getSlotIndex();
            if (categoryIndex < 0 || categoryIndex >= clothingSlots.length) {
                return null;
            }
            ClothingSlot targetSlot = clothingSlots[categoryIndex];
            if (targetSlot.hasStack()) {
                return null;
            }

            ItemStack original = stack.copy();
            if (!insertItem.insert(stack, targetSlot.id, targetSlot.id + 1, false)) {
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

    private static ItemStack transferToPlayerInventory(
            Slot clothingSlot,
            PlayerEntity player,
            InsertItemCallback insertItem
    ) {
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
}
