package com.thermal.registry;

import com.thermal.ThermalMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModItems {
    public static final Item TEST_ITEM = registerItem("test_item", new Item(new Item.Settings()));

    private ModItems() {
    }

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, ThermalMod.id(name), item);
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS)
                .register(entries -> entries.add(TEST_ITEM));
        ThermalMod.LOGGER.info("Registered items for {}", ThermalMod.MOD_ID);
    }
}
