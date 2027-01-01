package com.thermal.client.integration;

import com.mojang.blaze3d.systems.RenderSystem;
import com.thermal.client.TemperatureHUD;
import com.thermal.temperature.PlayerTemperatureData;
import com.thermal.temperature.ThirstHelper;
import net.minecraft.client.gui.DrawContext;
import squeek.appleskin.api.AppleSkinApi;
import squeek.appleskin.api.event.FoodValuesEvent;
import squeek.appleskin.api.event.HUDOverlayEvent;
import squeek.appleskin.api.event.TooltipOverlayEvent;
import squeek.appleskin.api.food.FoodValues;

/**
 * Optional AppleSkin integration, loaded by AppleSkin through the "appleskin"
 * entrypoint only when AppleSkin is installed. AppleSkin has no thirst value,
 * so thirst points are reported as its displayed food value to reserve the
 * overlay space, but the hunger drumsticks themselves are replaced with
 * thirst drop frames from thirst.png.
 */
public final class AppleSkinIntegration implements AppleSkinApi {
    @Override
    public void registerEvents() {
        FoodValuesEvent.EVENT.register(event -> {
            int restore = ThirstHelper.getRestorePoints(event.itemStack);
            if (restore > 0) {
                event.modifiedFoodValues = new FoodValues(restore, 0.0f);
            }
        });

        TooltipOverlayEvent.Render.EVENT.register(event -> {
            int restore = ThirstHelper.getRestorePoints(event.itemStack);
            if (restore <= 0) {
                return;
            }
            drawRestore(event.context, event.x, event.y, restore, false);
            event.isCanceled = true;
        });

        HUDOverlayEvent.HungerRestored.EVENT.register(event -> {
            int restore = ThirstHelper.getRestorePoints(event.itemStack);
            if (restore <= 0) {
                return;
            }
            drawProjectedRestore(event.context, event.x, event.y, restore);
            event.isCanceled = true;
        });

        HUDOverlayEvent.HealthRestored.EVENT.register(event -> {
            if (ThirstHelper.getRestorePoints(event.itemStack) > 0) {
                event.isCanceled = true;
            }
        });
    }

    private static void drawProjectedRestore(DrawContext context, int right, int foodTop, int restore) {
        int points = Math.max(0, Math.min(PlayerTemperatureData.MAX_THIRST, TemperatureHUD.getThirst()));
        int projected = Math.min(PlayerTemperatureData.MAX_THIRST, points + restore);
        int xStart = right - TemperatureHUD.THIRST_ROW_WIDTH;
        int y = foodTop - TemperatureHUD.THIRST_ICON_HEIGHT - 1;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        for (int i = 0; i < TemperatureHUD.THIRST_ICON_COUNT; i++) {
            int segment = (TemperatureHUD.THIRST_ICON_COUNT - 1 - i) * 2;
            int projectedPoints = projected - segment;
            int projectedFrame = projectedPoints >= 2 ? 0 : projectedPoints == 1 ? 1 : 2;
            int currentPoints = points - segment;
            int currentFrame = currentPoints >= 2 ? 0 : currentPoints == 1 ? 1 : 2;
            if (projectedFrame >= currentFrame) {
                continue;
            }
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, TemperatureHUD.getPreviewAlpha());
            context.drawTexture(
                    TemperatureHUD.THIRST_TEXTURE,
                    xStart + i * TemperatureHUD.THIRST_ICON_SPACING,
                    y,
                    TemperatureHUD.THIRST_ICON_WIDTH,
                    TemperatureHUD.THIRST_ICON_HEIGHT,
                    projectedFrame * TemperatureHUD.THIRST_FRAME_WIDTH,
                    0,
                    TemperatureHUD.THIRST_FRAME_WIDTH,
                    TemperatureHUD.THIRST_FRAME_HEIGHT,
                    TemperatureHUD.THIRST_TEXTURE_WIDTH,
                    TemperatureHUD.THIRST_TEXTURE_HEIGHT
            );
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    private static void drawRestore(DrawContext context, int x, int y, int restore, boolean rightAligned) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        int icons = (restore + 1) / 2;
        for (int i = 0; i < icons; i++) {
            int remaining = restore - i * 2;
            int frame = remaining >= 2 ? 0 : 1; // 0 full, 1 half
            int iconX = rightAligned ? x - TemperatureHUD.THIRST_ICON_WIDTH - i * 8 : x + i * 8;
            context.drawTexture(
                    TemperatureHUD.THIRST_TEXTURE,
                    iconX,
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
        RenderSystem.disableBlend();
    }
}
