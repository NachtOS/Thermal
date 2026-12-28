package com.thermal.inventory;

import com.thermal.ThermalMod;
import com.thermal.clothing.ClothingHandler;
import com.thermal.clothing.ClothingItem;
import com.thermal.temperature.PlayerTemperatureData;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.world.GameRules;

import java.util.List;

/**
 * Single-slot inventory storing the player's equipped thermal clothing.
 * Persisted inside the player's "thermal" NBT compound under "clothing".
 */
public class ClothingInventory implements Inventory {
    public static final int SLOT_INDEX = 0;
    public static final String CLOTHING_NBT_KEY = "clothing";

    private ItemStack stack = ItemStack.EMPTY;

    public ItemStack getClothingStack() {
        return this.stack;
    }

    public boolean hasClothing() {
        return !this.stack.isEmpty();
    }

    public void copyFrom(ClothingInventory other) {
        this.stack = other.stack.isEmpty() ? ItemStack.EMPTY : other.stack.copy();
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return this.stack.isEmpty();
    }

    @Override
    public ItemStack getStack(int slot) {
        return slot == SLOT_INDEX ? this.stack : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        if (slot != SLOT_INDEX || this.stack.isEmpty() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack split = this.stack.split(amount);
        if (!split.isEmpty()) {
            markDirty();
        }
        return split;
    }

    @Override
    public ItemStack removeStack(int slot) {
        if (slot != SLOT_INDEX || this.stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = this.stack;
        this.stack = ItemStack.EMPTY;
        markDirty();
        return removed;
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        if (slot != SLOT_INDEX) {
            return;
        }
        if (stack == null || stack.isEmpty()) {
            this.stack = ItemStack.EMPTY;
        } else {
            this.stack = stack;
            if (this.stack.getCount() > getMaxCountPerStack()) {
                this.stack.setCount(getMaxCountPerStack());
            }
        }
        markDirty();
    }

    @Override
    public int getMaxCountPerStack() {
        return 1;
    }

    @Override
    public boolean isValid(int slot, ItemStack stack) {
        return slot == SLOT_INDEX && stack.getItem() instanceof ClothingItem;
    }

    @Override
    public void markDirty() {
        // PlayerEntity persists this inventory when saving player NBT.
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return true;
    }

    @Override
    public void clear() {
        this.stack = ItemStack.EMPTY;
        markDirty();
    }

    public void writeToNbt(NbtCompound rootNbt) {
        NbtCompound dataNbt = rootNbt.contains(PlayerTemperatureData.NBT_KEY, NbtElement.COMPOUND_TYPE)
                ? rootNbt.getCompound(PlayerTemperatureData.NBT_KEY).copy()
                : new NbtCompound();

        if (!this.stack.isEmpty()) {
            dataNbt.put(CLOTHING_NBT_KEY, this.stack.writeNbt(new NbtCompound()));
        } else {
            dataNbt.remove(CLOTHING_NBT_KEY);
        }

        rootNbt.put(PlayerTemperatureData.NBT_KEY, dataNbt);
    }

    public void readFromNbt(NbtCompound rootNbt) {
        if (!rootNbt.contains(PlayerTemperatureData.NBT_KEY, NbtElement.COMPOUND_TYPE)) {
            this.stack = ItemStack.EMPTY;
            return;
        }

        NbtCompound dataNbt = rootNbt.getCompound(PlayerTemperatureData.NBT_KEY);
        if (!dataNbt.contains(CLOTHING_NBT_KEY, NbtElement.COMPOUND_TYPE)) {
            this.stack = ItemStack.EMPTY;
            return;
        }

        ItemStack loaded = ItemStack.fromNbt(dataNbt.getCompound(CLOTHING_NBT_KEY));
        if (!loaded.isEmpty() && loaded.getItem() instanceof ClothingItem) {
            loaded.setCount(1);
            this.stack = loaded;
        } else {
            this.stack = ItemStack.EMPTY;
        }
    }

    public static ClothingInventory get(PlayerEntity player) {
        return ClothingInventoryHolder.get(player);
    }

    public static void registerEvents() {
        ClothingHandler.setEquipmentProvider(player -> {
            ItemStack equipped = get(player).getClothingStack();
            return equipped.isEmpty() ? List.of() : List.of(equipped);
        });

        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            boolean keepInventory = oldPlayer.getWorld().getGameRules().getBoolean(GameRules.KEEP_INVENTORY);
            boolean keepClothing = alive || keepInventory || !ThermalMod.getConfig().dropClothingOnDeath;
            if (keepClothing) {
                get(newPlayer).copyFrom(get(oldPlayer));
            } else {
                get(newPlayer).clear();
            }
        });
    }
}
