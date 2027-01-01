package com.thermal.registry;

import com.thermal.ThermalMod;
import com.thermal.recipe.ThermosCoolingRecipe;
import com.thermal.recipe.ThermosHeatingRecipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialRecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModRecipes {
    public static final RecipeSerializer<ThermosHeatingRecipe> THERMOS_HEATING_SERIALIZER = Registry.register(
            Registries.RECIPE_SERIALIZER,
            ThermalMod.id("thermos_heating"),
            new ThermosHeatingRecipe.Serializer()
    );

    public static final RecipeSerializer<ThermosCoolingRecipe> THERMOS_COOLING_SERIALIZER = Registry.register(
            Registries.RECIPE_SERIALIZER,
            ThermalMod.id("thermos_cooling"),
            new SpecialRecipeSerializer<>(ThermosCoolingRecipe::new)
    );

    private ModRecipes() {
    }

    public static void register() {
        ThermalMod.LOGGER.info("Registered recipe serializers for {}", ThermalMod.MOD_ID);
    }
}
