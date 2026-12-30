package com.thermal.inventory;

import com.thermal.clothing.ClothingItem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

/**
 * Inventory slot accepting one category-matched {@link ClothingItem}.
 */
public class ClothingSlot extends Slot {
    public ClothingSlot(ClothingInventory inventory, int index, int x, int y) {
        super(inventory, index, x, y);
    }

    @Override
    public boolean canInsert(ItemStack stack) {
        return this.inventory.isValid(this.getIndex(), stack);
    }

    @Override
    public int getMaxItemCount() {
        return 1;
    }

    @Override
    public int getMaxItemCount(ItemStack stack) {
        return 1;
    }
}
