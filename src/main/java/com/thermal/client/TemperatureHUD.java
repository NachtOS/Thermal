package com.thermal.client;

import com.thermal.ThermalMod;
import com.thermal.temperature.TemperatureConfig;
import com.thermal.temperature.TemperatureState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

import java.util.Locale;

/**
 * Compact HUD rendering the server-synchronized body temperature between
 * the vanilla health and hunger bars without overlapping surrounding HUD elements.
 */
public final class TemperatureHUD {
    // Vanilla InGameHud geometry (1.20.1):
    // hearts end at centerX - 10, hunger starts at centerX + 10 (20 px gap);
    // status bars occupy scaledHeight - 39 .. scaledHeight - 30;
    // XP level digits occupy centered y = scaledHeight - 35 .. scaledHeight - 27.
    public static final float MAX_GAP_WIDTH = 18.0f;
    public static final int BOTTOM_OFFSET_FROM_SCREEN = 37;

    public record HudLayout(float x, float y, float scale, float scaledWidth, float scaledHeight) {
    }

    private static boolean hasData = false;
    private static double bodyTemperature = 36.6;
    private static double environmentTemperature = 20.0;
    private static TemperatureState state = TemperatureState.NORMAL;

    private TemperatureHUD() {
    }

    public static void updateState(double bodyTemp, double envTemp, TemperatureState newState) {
        if (!Double.isFinite(bodyTemp) || !Double.isFinite(envTemp) || newState == null) {
            return;
        }
        bodyTemperature = bodyTemp;
        environmentTemperature = envTemp;
        state = newState;
        hasData = true;
    }

    public static void reset() {
        hasData = false;
        bodyTemperature = 36.6;
        environmentTemperature = 20.0;
        state = TemperatureState.NORMAL;
    }

    public static TemperatureState getState() {
        return state;
    }

    public static double getEnvironmentTemperature() {
        return environmentTemperature;
    }

    public static HudLayout computeLayout(
            int screenWidth,
            int screenHeight,
            int textWidth,
            int fontHeight,
            TemperatureConfig config
    ) {
        float scale = textWidth > 0 ? Math.min(1.0f, MAX_GAP_WIDTH / textWidth) : 1.0f;
        float scaledTextWidth = textWidth * scale;
        float scaledTextHeight = fontHeight * scale;

        float centerX = (screenWidth / 2) + config.hudOffsetX;
        float x = centerX - scaledTextWidth / 2.0f;
        float y = (screenHeight - BOTTOM_OFFSET_FROM_SCREEN) - scaledTextHeight + config.hudOffsetY;
        return new HudLayout(x, y, scale, scaledTextWidth, scaledTextHeight);
    }

    public static void render(DrawContext context, float tickDelta) {
        TemperatureConfig config = ThermalMod.getConfig();
        if (!config.enableHud || !hasData) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }
        if (client.player.isCreative() || client.player.isSpectator()) {
            return;
        }
        if (client.interactionManager != null && !client.interactionManager.hasStatusBars()) {
            return;
        }

        TextRenderer textRenderer = client.textRenderer;
        String text = String.format(Locale.ROOT, "%.1f°C", bodyTemperature);
        int textWidth = textRenderer.getWidth(text);
        int color = getStateColor(state);

        HudLayout layout = computeLayout(
                context.getScaledWindowWidth(),
                context.getScaledWindowHeight(),
                textWidth,
                textRenderer.fontHeight,
                config
        );

        // Future state-icon rendering can use getState() and this same centered anchor.
        MatrixStack matrices = context.getMatrices();
        matrices.push();
        matrices.translate(layout.x(), layout.y(), 0.0f);
        matrices.scale(layout.scale(), layout.scale(), 1.0f);
        context.drawTextWithShadow(textRenderer, text, 0, 0, color);
        matrices.pop();
    }

    private static int getStateColor(TemperatureState currentState) {
        return switch (currentState) {
            case CRITICAL_HYPOTHERMIA -> 0x55AAFF;
            case COLD -> 0x77CCFF;
            case COOL -> 0xAADDEE;
            case NORMAL -> 0xE8F0E8;
            case HOT -> 0xFFAA44;
            case OVERHEAT -> 0xFF5544;
        };
    }
}
