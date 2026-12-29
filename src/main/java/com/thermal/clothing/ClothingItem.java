package com.thermal.clothing;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.List;

/**
 * Base item for thermal clothing with slot category, tier, and extensible insulation stats.
 * Not tied to any fixed temperature value — scales heat exchange dynamically.
 */
public class ClothingItem extends Item {
    private final ClothingSlotType slotType;
    private final int tier;
    private final double insulation;
    private final double heatResistance;
    private final String displayNameKey;

    public ClothingItem(
            Settings settings,
            ClothingSlotType slotType,
            int tier,
            double insulation,
            double heatResistance,
            String displayNameKey
    ) {
        super(settings);
        if (slotType == null) {
            throw new IllegalArgumentException("slotType must not be null");
        }
        if (tier < 1) {
            throw new IllegalArgumentException("tier must be >= 1, got: " + tier);
        }
        this.slotType = slotType;
        this.tier = tier;
        this.insulation = validateProtection(insulation, "insulation");
        this.heatResistance = validateProtection(heatResistance, "heatResistance");
        this.displayNameKey = displayNameKey;
    }

    private static double validateProtection(double value, String name) {
        if (!Double.isFinite(value) || value < 0.0 || value >= 1.0) {
            throw new IllegalArgumentException(name + " must be in [0.0, 1.0), got: " + value);
        }
        return value;
    }

    public ClothingSlotType getSlotType() {
        return this.slotType;
    }

    public int getTier() {
        return this.tier;
    }

    public double getInsulation() {
        return this.insulation;
    }

    public double getHeatResistance() {
        return this.heatResistance;
    }

    public String getDisplayNameKey() {
        return this.displayNameKey;
    }

    public Text getDisplayName() {
        return Text.translatable(this.displayNameKey);
    }

    @Override
    public Text getName() {
        return getDisplayName();
    }

    @Override
    public Text getName(ItemStack stack) {
        return getDisplayName();
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable(
                "tooltip.thermal.slot_and_tier",
                Text.translatable("tooltip.thermal.slot." + this.slotType.getId()),
                this.tier
        ).formatted(Formatting.GRAY));

        if (this.insulation > 0.0) {
            tooltip.add(Text.translatable("tooltip.thermal.insulation", String.format(java.util.Locale.ROOT, "%.2f", this.insulation))
                    .formatted(Formatting.AQUA));
        }
        if (this.heatResistance > 0.0 && Math.abs(this.heatResistance - this.insulation) > 1e-9) {
            tooltip.add(Text.translatable("tooltip.thermal.heat_resistance", String.format(java.util.Locale.ROOT, "%.2f", this.heatResistance))
                    .formatted(Formatting.GOLD));
        }
    }
}
