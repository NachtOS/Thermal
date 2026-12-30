package com.thermal.mixin;

import com.thermal.ThermalMod;
import com.thermal.inventory.ClothingInventory;
import com.thermal.inventory.ClothingInventoryHolder;
import com.thermal.temperature.PlayerTemperatureData;
import com.thermal.temperature.TemperatureDataHolder;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements TemperatureDataHolder, ClothingInventoryHolder {
    @Unique
    private final PlayerTemperatureData thermal$data = new PlayerTemperatureData();

    @Unique
    private final ClothingInventory thermal$clothingInventory = new ClothingInventory();

    @Override
    public PlayerTemperatureData thermal$getData() {
        return this.thermal$data;
    }

    @Override
    public ClothingInventory thermal$getClothingInventory() {
        return this.thermal$clothingInventory;
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void thermal$writeCustomDataToNbt(NbtCompound nbt, CallbackInfo ci) {
        this.thermal$data.writeToNbt(nbt);
        this.thermal$clothingInventory.writeToNbt(nbt);
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void thermal$readCustomDataFromNbt(NbtCompound nbt, CallbackInfo ci) {
        this.thermal$data.readFromNbt(nbt);
        this.thermal$clothingInventory.readFromNbt(nbt);
    }

    @Inject(method = "dropInventory", at = @At("TAIL"))
    private void thermal$dropClothingOnDeath(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.getWorld().isClient) {
            return;
        }
        boolean keepInventory = player.getWorld().getGameRules().getBoolean(GameRules.KEEP_INVENTORY);
        if (!keepInventory && ThermalMod.getConfig().dropClothingOnDeath) {
            for (int slot = 0; slot < ClothingInventory.SIZE; slot++) {
                ItemStack equipped = this.thermal$clothingInventory.removeStack(slot);
                if (!equipped.isEmpty()) {
                    player.dropItem(equipped, true, false);
                }
            }
        }
    }
}
