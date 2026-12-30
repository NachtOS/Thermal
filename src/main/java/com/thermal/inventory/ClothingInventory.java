package com.thermal.inventory;

import com.thermal.ThermalMod;
import com.thermal.clothing.ClothingHandler;
import com.thermal.clothing.ClothingItem;
import com.thermal.clothing.ClothingSlotType;
import com.thermal.temperature.PlayerTemperatureData;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.world.GameRules;

import java.util.Arrays;
import java.util.List;

/**
 * Inventory storing the player's equipped thermal clothing in four category slots.
 * Persisted inside the player's "thermal" NBT compound under "clothing".
 */
public class ClothingInventory implements Inventory {
    public static final int SIZE = ClothingSlotType.values().length;
    public static final String CLOTHING_NBT_KEY = "clothing";

    private final ItemStack[] stacks = new ItemStack[SIZE];

    public ClothingInventory() {
        Arrays.fill(this.stacks, ItemStack.EMPTY);
    }

    public ItemStack getClothingStack(int slot) {
        return slot >= 0 && slot < SIZE ? this.stacks[slot] : ItemStack.EMPTY;
    }

    public List<ItemStack> getStacks() {
        return Arrays.asList(this.stacks);
    }

    public boolean isEmpty(int slot) {
        return getClothingStack(slot).isEmpty();
    }

    public void copyFrom(ClothingInventory other) {
        for (int i = 0; i < SIZE; i++) {
            this.stacks[i] = other.stacks[i].isEmpty() ? ItemStack.EMPTY : other.stacks[i].copy();
        }
    }

    @Override
    public int size() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.stacks) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getStack(int slot) {
        return getClothingStack(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        if (slot < 0 || slot >= SIZE || this.stacks[slot].isEmpty() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack split = this.stacks[slot].split(amount);
        if (!split.isEmpty()) {
            markDirty();
        }
        return split;
    }

    @Override
    public ItemStack removeStack(int slot) {
        if (slot < 0 || slot >= SIZE || this.stacks[slot].isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = this.stacks[slot];
        this.stacks[slot] = ItemStack.EMPTY;
        markDirty();
        return removed;
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        if (slot < 0 || slot >= SIZE || (stack != null && !stack.isEmpty() && !isValid(slot, stack))) {
            return;
        }
        if (stack == null || stack.isEmpty()) {
            this.stacks[slot] = ItemStack.EMPTY;
        } else {
            this.stacks[slot] = stack;
            if (this.stacks[slot].getCount() > getMaxCountPerStack()) {
                this.stacks[slot].setCount(getMaxCountPerStack());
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
        ClothingSlotType type = ClothingSlotType.fromSlotIndex(slot);
        return type != null && stack.getItem() instanceof ClothingItem item && item.getSlotType() == type;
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
        Arrays.fill(this.stacks, ItemStack.EMPTY);
        markDirty();
    }

    public void writeToNbt(NbtCompound rootNbt) {
        NbtCompound dataNbt = rootNbt.contains(PlayerTemperatureData.NBT_KEY, NbtElement.COMPOUND_TYPE)
                ? rootNbt.getCompound(PlayerTemperatureData.NBT_KEY).copy()
                : new NbtCompound();

        NbtCompound clothingNbt = new NbtCompound();
        for (ClothingSlotType type : ClothingSlotType.values()) {
            ItemStack stack = this.stacks[type.getSlotIndex()];
            if (!stack.isEmpty()) {
                clothingNbt.put(type.getId(), stack.writeNbt(new NbtCompound()));
            }
        }

        if (clothingNbt.isEmpty()) {
            dataNbt.remove(CLOTHING_NBT_KEY);
        } else {
            dataNbt.put(CLOTHING_NBT_KEY, clothingNbt);
        }
        rootNbt.put(PlayerTemperatureData.NBT_KEY, dataNbt);
    }

    public void readFromNbt(NbtCompound rootNbt) {
        clear();
        if (!rootNbt.contains(PlayerTemperatureData.NBT_KEY, NbtElement.COMPOUND_TYPE)) {
            return;
        }

        NbtCompound dataNbt = rootNbt.getCompound(PlayerTemperatureData.NBT_KEY);
        if (!dataNbt.contains(CLOTHING_NBT_KEY, NbtElement.COMPOUND_TYPE)) {
            return;
        }

        NbtCompound clothingNbt = dataNbt.getCompound(CLOTHING_NBT_KEY);
        if (clothingNbt.contains("id")) {
            // Legacy single-slot format: one item stack compound directly under "clothing".
            ItemStack legacy = ItemStack.fromNbt(clothingNbt);
            if (legacy.getItem() instanceof ClothingItem item) {
                legacy.setCount(1);
                this.stacks[item.getSlotType().getSlotIndex()] = legacy;
            }
            return;
        }

        for (ClothingSlotType type : ClothingSlotType.values()) {
            if (!clothingNbt.contains(type.getId(), NbtElement.COMPOUND_TYPE)) {
                continue;
            }
            ItemStack loaded = ItemStack.fromNbt(clothingNbt.getCompound(type.getId()));
            if (loaded.getItem() instanceof ClothingItem item && item.getSlotType() == type) {
                loaded.setCount(1);
                this.stacks[type.getSlotIndex()] = loaded;
            }
        }
    }

    public static ClothingInventory get(PlayerEntity player) {
        return ClothingInventoryHolder.get(player);
    }

    public static void registerEvents() {
        ClothingHandler.setEquipmentProvider(player -> get(player).getStacks());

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
