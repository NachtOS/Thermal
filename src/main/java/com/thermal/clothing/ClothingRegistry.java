package com.thermal.clothing;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Central registry/catalog of thermal clothing properties.
 */
public final class ClothingRegistry {
    public record ClothingProperties(
            ClothingSlotType slotType,
            int tier,
            double insulation,
            double heatResistance,
            String displayNameKey
    ) {
    }

    private static final Map<Identifier, ClothingProperties> ENTRIES = new LinkedHashMap<>();

    private ClothingRegistry() {
    }

    public static void register(Identifier id, ClothingItem item) {
        register(id, item.getSlotType(), item.getTier(), item.getInsulation(), item.getHeatResistance(), item.getDisplayNameKey());
    }

    public static void register(
            Identifier id,
            ClothingSlotType slotType,
            int tier,
            double insulation,
            double heatResistance,
            String displayNameKey
    ) {
        ENTRIES.put(id, new ClothingProperties(slotType, tier, insulation, heatResistance, displayNameKey));
    }

    public static Optional<ClothingProperties> getProperties(Identifier id) {
        return Optional.ofNullable(ENTRIES.get(id));
    }

    public static Optional<ClothingProperties> getProperties(Item item) {
        return getProperties(Registries.ITEM.getId(item));
    }

    public static Map<Identifier, ClothingProperties> getAll() {
        return Collections.unmodifiableMap(ENTRIES);
    }
}
