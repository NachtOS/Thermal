package com.thermal.registry;

import com.thermal.ThermalMod;
import com.thermal.clothing.ClothingItem;
import com.thermal.clothing.ClothingRegistry;
import com.thermal.clothing.ClothingSlotType;
import com.thermal.item.ThermosItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModItems {
    public static final Item TEST_ITEM = registerItem("test_item", new Item(new Item.Settings()));

    // Crafting materials
    public static final Item QUILTED_LINING = registerItem("quilted_lining", new Item(new Item.Settings()));
    public static final Item GOAT_HIDE = registerItem("goat_hide", new Item(new Item.Settings()));

    // Consumable / utility items. The zero-hunger food component only marks the thermos as
    // drinkable for AppleSkin-style value displays; ThermosItem restores thirst itself.
    public static final ThermosItem THERMOS = (ThermosItem) registerItem("thermos", new ThermosItem(new Item.Settings()
            .maxCount(1)
            .food(new FoodComponent.Builder().hunger(0).saturationModifier(0.0f).alwaysEdible().build())));

    // Tier I — Leather clothing (total insulation: 0.40)
    public static final ClothingItem LEATHER_CAP = registerClothing("leather_cap", ClothingSlotType.HEAD, 1, 0.08);
    public static final ClothingItem LEATHER_JACKET = registerClothing("leather_jacket", ClothingSlotType.BODY, 1, 0.14);
    public static final ClothingItem LEATHER_PANTS = registerClothing("leather_pants", ClothingSlotType.LEGS, 1, 0.10);
    public static final ClothingItem LEATHER_BOOTS = registerClothing("leather_boots", ClothingSlotType.FEET, 1, 0.08);

    // Tier II — Reinforced leather clothing (total insulation: 0.60)
    public static final ClothingItem REINFORCED_LEATHER_CAP = registerClothing("reinforced_leather_cap", ClothingSlotType.HEAD, 2, 0.12);
    public static final ClothingItem REINFORCED_LEATHER_JACKET = registerClothing("reinforced_leather_jacket", ClothingSlotType.BODY, 2, 0.20);
    public static final ClothingItem REINFORCED_LEATHER_PANTS = registerClothing("reinforced_leather_pants", ClothingSlotType.LEGS, 2, 0.15);
    public static final ClothingItem REINFORCED_LEATHER_BOOTS = registerClothing("reinforced_leather_boots", ClothingSlotType.FEET, 2, 0.13);

    // Tier III — Insulated goat-hide & wool clothing (total insulation: 0.80)
    public static final ClothingItem INSULATED_CAP = registerClothing("insulated_cap", ClothingSlotType.HEAD, 3, 0.16);
    public static final ClothingItem INSULATED_JACKET = registerClothing("insulated_jacket", ClothingSlotType.BODY, 3, 0.26);
    public static final ClothingItem INSULATED_PANTS = registerClothing("insulated_pants", ClothingSlotType.LEGS, 3, 0.19);
    public static final ClothingItem INSULATED_BOOTS = registerClothing("insulated_boots", ClothingSlotType.FEET, 3, 0.19);

    private ModItems() {
    }

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, ThermalMod.id(name), item);
    }

    private static ClothingItem registerClothing(String name, ClothingSlotType slotType, int tier, double insulation) {
        Identifier id = ThermalMod.id(name);
        ClothingItem item = new ClothingItem(
                new Item.Settings().maxCount(1),
                slotType,
                tier,
                insulation,
                insulation,
                "item.thermal." + name
        );
        ClothingItem registered = Registry.register(Registries.ITEM, id, item);
        ClothingRegistry.register(id, registered);
        return registered;
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS)
                .register(entries -> {
                    entries.add(TEST_ITEM);
                    entries.add(QUILTED_LINING);
                    entries.add(GOAT_HIDE);
                });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register(entries -> {
                    entries.add(LEATHER_CAP);
                    entries.add(LEATHER_JACKET);
                    entries.add(LEATHER_PANTS);
                    entries.add(LEATHER_BOOTS);

                    entries.add(REINFORCED_LEATHER_CAP);
                    entries.add(REINFORCED_LEATHER_JACKET);
                    entries.add(REINFORCED_LEATHER_PANTS);
                    entries.add(REINFORCED_LEATHER_BOOTS);

                    entries.add(INSULATED_CAP);
                    entries.add(INSULATED_JACKET);
                    entries.add(INSULATED_PANTS);
                    entries.add(INSULATED_BOOTS);
                });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK)
                .register(entries -> {
                    entries.add(ThermosItem.createStack(THERMOS, 0, ThermosItem.WaterTemperature.NORMAL));
                    entries.add(ThermosItem.createStack(THERMOS, ThermosItem.MAX_SIPS, ThermosItem.WaterTemperature.NORMAL));
                    entries.add(ThermosItem.createStack(THERMOS, ThermosItem.MAX_SIPS, ThermosItem.WaterTemperature.HOT));
                    entries.add(ThermosItem.createStack(THERMOS, ThermosItem.MAX_SIPS, ThermosItem.WaterTemperature.COLD));
                });
        ThermalMod.LOGGER.info("Registered items for {}", ThermalMod.MOD_ID);
    }
}
