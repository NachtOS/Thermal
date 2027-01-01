package com.thermal.recipe;

import com.thermal.item.ThermosItem;
import com.thermal.registry.ModRecipes;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/**
 * Shapeless crafting recipe: snowball + non-empty thermos (normal or hot) -> cold thermos,
 * preserving the exact sip count.
 */
public class ThermosCoolingRecipe extends SpecialCraftingRecipe {
    public ThermosCoolingRecipe(Identifier id, CraftingRecipeCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(RecipeInputInventory inventory, World world) {
        boolean foundSnowball = false;
        boolean foundThermos = false;

        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.isOf(Items.SNOWBALL)) {
                if (foundSnowball) {
                    return false;
                }
                foundSnowball = true;
            } else if (ThermosItem.canCool(stack)) {
                if (foundThermos) {
                    return false;
                }
                foundThermos = true;
            } else {
                return false;
            }
        }

        return foundSnowball && foundThermos;
    }

    @Override
    public ItemStack craft(RecipeInputInventory inventory, DynamicRegistryManager registryManager) {
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (ThermosItem.canCool(stack)) {
                return ThermosItem.copyWithTemperature(stack, ThermosItem.WaterTemperature.COLD);
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean fits(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.THERMOS_COOLING_SERIALIZER;
    }
}
