package com.thermal.client.tooltip;

import com.mojang.blaze3d.systems.RenderSystem;
import com.thermal.client.TemperatureHUD;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.client.item.TooltipData;

/**
 * Tooltip component drawing thirst drop frames for the thirst amount an item restores.
 */
public final class ThirstTooltipData implements TooltipComponent, TooltipData {
    private final int restore;

    public ThirstTooltipData(int restore) {
        this.restore = Math.max(0, restore);
    }

    private int iconCount() {
        return (restore + 1) / 2;
    }

    @Override
    public int getHeight() {
        return TemperatureHUD.THIRST_ICON_HEIGHT + 2;
    }

    @Override
    public int getWidth(TextRenderer textRenderer) {
        int icons = iconCount();
        return icons <= 0 ? 0 : (icons - 1) * 8 + TemperatureHUD.THIRST_ICON_WIDTH;
    }

    @Override
    public void drawItems(TextRenderer textRenderer, int x, int y, DrawContext context) {
        try {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            int icons = iconCount();
            for (int i = 0; i < icons; i++) {
                int remaining = restore - i * 2;
                int frame = remaining >= 2 ? 0 : 1; // 0 full, 1 half
                context.drawTexture(
                        TemperatureHUD.THIRST_TEXTURE,
                        x + i * 8,
                        y,
                        TemperatureHUD.THIRST_ICON_WIDTH,
                        TemperatureHUD.THIRST_ICON_HEIGHT,
                        frame * TemperatureHUD.THIRST_FRAME_WIDTH,
                        0,
                        TemperatureHUD.THIRST_FRAME_WIDTH,
                        TemperatureHUD.THIRST_FRAME_HEIGHT,
                        TemperatureHUD.THIRST_TEXTURE_WIDTH,
                        TemperatureHUD.THIRST_TEXTURE_HEIGHT
                );
            }
        } catch (Throwable ignored) {
            // A broken tooltip component must never crash the game.
        } finally {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
        }
    }
}
