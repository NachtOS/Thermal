package com.thermal.mixin;

import com.thermal.temperature.PlayerTemperatureData;
import com.thermal.temperature.TemperatureDataHolder;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements TemperatureDataHolder {
    @Unique
    private final PlayerTemperatureData thermal$data = new PlayerTemperatureData();

    @Override
    public PlayerTemperatureData thermal$getData() {
        return this.thermal$data;
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void thermal$writeCustomDataToNbt(NbtCompound nbt, CallbackInfo ci) {
        this.thermal$data.writeToNbt(nbt);
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void thermal$readCustomDataFromNbt(NbtCompound nbt, CallbackInfo ci) {
        this.thermal$data.readFromNbt(nbt);
    }
}
