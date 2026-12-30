package com.thermal.clothing;

/**
 * Equipment categories for thermal clothing slots.
 */
public enum ClothingSlotType {
    HEAD(0, "head"),
    BODY(1, "body"),
    LEGS(2, "legs"),
    FEET(3, "feet");

    private final int slotIndex;
    private final String id;

    ClothingSlotType(int slotIndex, String id) {
        this.slotIndex = slotIndex;
        this.id = id;
    }

    public int getSlotIndex() {
        return this.slotIndex;
    }

    public String getId() {
        return this.id;
    }

    public static ClothingSlotType fromSlotIndex(int slotIndex) {
        ClothingSlotType[] values = values();
        return slotIndex >= 0 && slotIndex < values.length ? values[slotIndex] : null;
    }
}
