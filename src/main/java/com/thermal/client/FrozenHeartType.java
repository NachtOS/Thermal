package com.thermal.client;

/**
 * Cached vanilla {@code InGameHud$HeartType.FROZEN} constant (package-private in Minecraft).
 * Resolved by enum ordinal from a live HeartType instance so it works in both
 * development (Yarn) and production (intermediary) name mappings.
 */
public final class FrozenHeartType {
    private static Object frozen;

    private FrozenHeartType() {
    }

    public static Object resolve(Object heartTypeInstance) {
        if (frozen != null || heartTypeInstance == null) {
            return frozen;
        }
        Object[] constants = heartTypeInstance.getClass().getEnumConstants();
        if (constants != null && constants.length > 5) {
            frozen = constants[5]; // FROZEN is the 6th HeartType constant in 1.20.1
        }
        return frozen;
    }
}
