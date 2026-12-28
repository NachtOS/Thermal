package com.thermal.clothing;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.List;

/**
 * Base item for thermal clothing with extensible insulation and heat-resistance stats.
 * Not tied to any fixed temperature value — scales heat exchange dynamically.
 */
public class ClothingItem extends Item {
    private final double insulation;
    private final double heatResistance;
    private final String displayNameKey;

    public ClothingItem(Settings settings, double insulation, double heatResistance, String displayNameKey) {
        super(settings);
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
        if (this.insulation > 0.0) {
            tooltip.add(Text.translatable("tooltip.thermal.insulation", Math.round(this.insulation * 100.0))
                    .formatted(Formatting.AQUA));
        }
        if (this.heatResistance > 0.0) {
            tooltip.add(Text.translatable("tooltip.thermal.heat_resistance", Math.round(this.heatResistance * 100.0))
                    .formatted(Formatting.GOLD));
        }
    }
}
