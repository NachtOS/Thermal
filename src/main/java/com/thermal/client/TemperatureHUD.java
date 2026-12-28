package com.thermal.client;

import com.thermal.ThermalMod;
import com.thermal.temperature.TemperatureConfig;
import com.thermal.temperature.TemperatureState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.Locale;

/**
 * Compact HUD overlay displaying server-synchronized temperature values.
 */
public final class TemperatureHUD {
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

        TextRenderer textRenderer = client.textRenderer;
        String bodyText = String.format(Locale.ROOT, "%.1f°C", bodyTemperature);
        String envText = String.format(Locale.ROOT, "%.0f°C", environmentTemperature);
        Text stateText = Text.translatable(getStateTranslationKey(state));
        String secondLine = stateText.getString() + " (" + envText + ")";

        int color = getStateColor(state);
        int width = Math.max(textRenderer.getWidth(bodyText), textRenderer.getWidth(secondLine));
        int x = config.hudOffsetX;
        int y = config.hudOffsetY;
        int padX = 5;
        int padY = 4;
        int boxWidth = width + padX * 2 + 3;
        int boxHeight = textRenderer.fontHeight * 2 + padY * 2 + 2;

        // Compact translucent dark card with a thin left accent bar matching temperature state.
        context.fill(x, y, x + boxWidth, y + boxHeight, 0x80101418);
        context.fill(x, y, x + 2, y + boxHeight, 0xFF000000 | color);

        context.drawTextWithShadow(textRenderer, bodyText, x + padX + 2, y + padY, color);
        context.drawTextWithShadow(textRenderer, secondLine, x + padX + 2, y + padY + textRenderer.fontHeight + 2, 0xFFC8D0D8);
    }

    private static String getStateTranslationKey(TemperatureState currentState) {
        return switch (currentState) {
            case CRITICAL_HYPOTHERMIA -> "temperature.thermal.state.critical_hypothermia";
            case COLD -> "temperature.thermal.state.cold";
            case COOL -> "temperature.thermal.state.cool";
            case NORMAL -> "temperature.thermal.state.normal";
            case HOT -> "temperature.thermal.state.hot";
            case OVERHEAT -> "temperature.thermal.state.overheat";
        };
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
