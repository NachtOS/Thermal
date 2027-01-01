package com.thermal.mixin;

import com.thermal.item.ThermosItem;
import com.thermal.recipe.ThermosHeatingRecipe;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Recipe;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.collection.DefaultedList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {
    @Inject(method = "canAcceptRecipeOutput", at = @At("HEAD"), cancellable = true)
    private static void thermal$canAcceptThermosOutput(
            DynamicRegistryManager registryManager,
            Recipe<?> recipe,
            DefaultedList<ItemStack> slots,
            int count,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (recipe instanceof ThermosHeatingRecipe) {
            cir.setReturnValue(ThermosItem.canHeat(slots.get(0)) && slots.get(2).isEmpty());
        }
    }

    @Inject(method = "craftRecipe", at = @At("HEAD"), cancellable = true)
    private static void thermal$craftThermosOutput(
            DynamicRegistryManager registryManager,
            Recipe<?> recipe,
            DefaultedList<ItemStack> slots,
            int count,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!(recipe instanceof ThermosHeatingRecipe)) {
            return;
        }
        ItemStack input = slots.get(0);
        ItemStack output = slots.get(2);
        if (!ThermosItem.canHeat(input) || !output.isEmpty()) {
            cir.setReturnValue(false);
            return;
        }
        slots.set(2, ThermosItem.copyWithTemperature(input, ThermosItem.WaterTemperature.HOT));
        input.decrement(1);
        cir.setReturnValue(true);
    }
}
