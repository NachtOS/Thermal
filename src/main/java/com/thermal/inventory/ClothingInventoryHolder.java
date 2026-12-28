package com.thermal.inventory;

import net.minecraft.entity.player.PlayerEntity;

public interface ClothingInventoryHolder {
    ClothingInventory thermal$getClothingInventory();

    static ClothingInventory get(PlayerEntity player) {
        return ((ClothingInventoryHolder) player).thermal$getClothingInventory();
    }
}
