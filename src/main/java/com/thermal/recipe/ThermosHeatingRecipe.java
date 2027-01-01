package com.thermal.recipe;

import com.google.gson.JsonObject;
import com.thermal.item.ThermosItem;
import com.thermal.registry.ModItems;
import com.thermal.registry.ModRecipes;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SmeltingRecipe;
import net.minecraft.recipe.book.CookingRecipeCategory;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.world.World;

/**
 * Furnace recipe that heats water inside a non-empty thermos while preserving its sip count.
 * Actual NBT-preserving output handling is performed in {@code AbstractFurnaceBlockEntityMixin}.
 */
public class ThermosHeatingRecipe extends SmeltingRecipe {
    public static final int DEFAULT_COOK_TIME = 100;

    public ThermosHeatingRecipe(Identifier id, String group, CookingRecipeCategory category, float experience, int cookTime) {
        super(
                id,
                group,
                category,
                Ingredient.ofItems(ModItems.THERMOS),
                ThermosItem.createStack(ModItems.THERMOS, ThermosItem.MAX_SIPS, ThermosItem.WaterTemperature.HOT),
                experience,
                cookTime
        );
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        return ThermosItem.canHeat(inventory.getStack(0));
    }

    @Override
    public ItemStack craft(Inventory inventory, DynamicRegistryManager registryManager) {
        return ThermosItem.copyWithTemperature(inventory.getStack(0), ThermosItem.WaterTemperature.HOT);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.THERMOS_HEATING_SERIALIZER;
    }

    public static class Serializer implements RecipeSerializer<ThermosHeatingRecipe> {
        @Override
        public ThermosHeatingRecipe read(Identifier id, JsonObject json) {
            String group = JsonHelper.getString(json, "group", "");
            CookingRecipeCategory category = CookingRecipeCategory.CODEC.byId(
                    JsonHelper.getString(json, "category", null),
                    CookingRecipeCategory.MISC
            );
            float experience = JsonHelper.getFloat(json, "experience", 0.0f);
            int cookTime = JsonHelper.getInt(json, "cookingtime", DEFAULT_COOK_TIME);
            return new ThermosHeatingRecipe(id, group, category, experience, cookTime);
        }

        @Override
        public ThermosHeatingRecipe read(Identifier id, PacketByteBuf buf) {
            String group = buf.readString();
            CookingRecipeCategory category = buf.readEnumConstant(CookingRecipeCategory.class);
            float experience = buf.readFloat();
            int cookTime = buf.readVarInt();
            return new ThermosHeatingRecipe(id, group, category, experience, cookTime);
        }

        @Override
        public void write(PacketByteBuf buf, ThermosHeatingRecipe recipe) {
            buf.writeString(recipe.getGroup());
            buf.writeEnumConstant(recipe.getCategory());
            buf.writeFloat(recipe.getExperience());
            buf.writeVarInt(recipe.getCookTime());
        }
    }
}
