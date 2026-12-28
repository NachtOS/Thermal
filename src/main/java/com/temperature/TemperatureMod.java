package com.temperature;

import com.temperature.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TemperatureMod implements ModInitializer {
    public static final String MOD_ID = "temperature";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.register();
        LOGGER.info("Temperature mod initialized.");
    }

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }
}
