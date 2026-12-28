package com.thermal.registry;

import com.thermal.ThermalMod;
import com.thermal.clothing.ClothingItem;
import com.thermal.clothing.ClothingRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModItems {
    public static final Item TEST_ITEM = registerItem("test_item", new Item(new Item.Settings()));

    public static final ClothingItem LIGHTWEIGHT_UNDERWEAR = registerClothing(
            "lightweight_underwear",
            new ClothingItem(
                    new Item.Settings().maxCount(1),
                    0.30,
                    0.35,
                    "item.thermal.lightweight_underwear"
            )
    );

    public static final ClothingItem INSULATED_UNDERWEAR = registerClothing(
            "insulated_underwear",
            new ClothingItem(
                    new Item.Settings().maxCount(1),
                    0.60,
                    0.05,
                    "item.thermal.insulated_underwear"
            )
    );

    private ModItems() {
    }

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, ThermalMod.id(name), item);
    }

    private static ClothingItem registerClothing(String name, ClothingItem item) {
        Identifier id = ThermalMod.id(name);
        ClothingItem registered = Registry.register(Registries.ITEM, id, item);
        ClothingRegistry.register(id, registered);
        return registered;
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS)
                .register(entries -> entries.add(TEST_ITEM));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register(entries -> {
                    entries.add(LIGHTWEIGHT_UNDERWEAR);
                    entries.add(INSULATED_UNDERWEAR);
                });
        ThermalMod.LOGGER.info("Registered items for {}", ThermalMod.MOD_ID);
    }
}
