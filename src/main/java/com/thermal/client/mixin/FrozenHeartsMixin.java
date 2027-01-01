package com.thermal.client.mixin;

import com.thermal.ThermalMod;
import com.thermal.client.FrozenHeartType;
import com.thermal.client.TemperatureHUD;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.client.gui.hud.InGameHud$HeartType")
public abstract class FrozenHeartsMixin {
    // Blue (frozen) hearts belong to the two coldest thermometer frames (32,0) and (0,0):
    // in powder snow freezing starts there, and the red hearts turn blue.
    @Inject(method = "fromPlayerState", at = @At("RETURN"), cancellable = true)
    private static void thermal$frameOneFrozenHearts(PlayerEntity player, CallbackInfoReturnable cir) {
        Object current = cir.getReturnValue();
        Object frozen = FrozenHeartType.resolve(current);
        if (frozen == null || current == frozen) {
            return;
        }
        if (TemperatureHUD.getFrameIndex(TemperatureHUD.getBodyTemperature(), ThermalMod.getConfig()) <= 1) {
            cir.setReturnValue(frozen);
        }
    }
}
