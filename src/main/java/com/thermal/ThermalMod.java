package com.thermal;

import com.thermal.clothing.ClothingHandler;
import com.thermal.inventory.ClothingInventory;
import com.thermal.network.TemperatureNetworking;
import com.thermal.registry.ModItems;
import com.thermal.registry.ModLootTables;
import com.thermal.registry.ModRecipes;
import com.thermal.temperature.PlayerTemperatureData;
import com.thermal.temperature.TemperatureConfig;
import com.thermal.temperature.TemperatureManager;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ThermalMod implements ModInitializer {
    public static final String MOD_ID = "thermal";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final TemperatureConfig CONFIG = TemperatureConfig.defaults();

    @Override
    public void onInitialize() {
        ModItems.register();
        ModRecipes.register();
        ModLootTables.register();
        PlayerTemperatureData.registerEvents();
        ClothingInventory.registerEvents();
        ClothingHandler.register();
        TemperatureNetworking.registerServer();
        TemperatureManager.register();
        LOGGER.info("Thermal mod initialized.");
    }

    public static TemperatureConfig getConfig() {
        return CONFIG;
    }

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }
}
