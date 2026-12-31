package com.thermal.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.thermal.ThermalMod;
import com.thermal.temperature.TemperatureConfig;
import com.thermal.temperature.TemperatureState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/**
 * Compact HUD rendering a thermometer sprite frame from the 6x2 state sheet
 * centered between the vanilla health and hunger bars.
 */
public final class TemperatureHUD {
    public static final Identifier THERMOMETER_TEXTURE =
            ThermalMod.id("textures/gui/temperature_thermometer_states.png");

    public static final int TEXTURE_WIDTH = 192;
    public static final int TEXTURE_HEIGHT = 96;
    public static final int FRAME_WIDTH = 32;
    public static final int FRAME_HEIGHT = 48;
    public static final int COLUMNS = 6;
    public static final int FRAME_COUNT = 12;

    // Exact 1:2 downscale of 32x48 frames: fits cleanly inside the 20 px gap
    // between vanilla hearts (centerX - 10) and hunger (centerX + 10).
    public static final int ICON_WIDTH = 18;
    public static final int ICON_HEIGHT = 28;
    // Places the bottom of the thermometer bulb above vanilla XP level digits (screenHeight - 35).
    public static final int BOTTOM_OFFSET_FROM_SCREEN = 34;

    public record HudLayout(int x, int y, int width, int height, int frameIndex, int u, int v) {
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

    /**
     * Maps body temperature to one of the 12 sprite frames (0 = coldest, 11 = hottest)
     * aligned with {@link TemperatureConfig} thresholds.
     */
    public static int getFrameIndex(double bodyTemp, TemperatureConfig config) {
        double criticalCold = config.criticalColdThreshold;
        double cold = config.coldThreshold;
        double cool = config.coolThreshold;
        double normalHigh = config.normalHighThreshold;
        double hot = config.hotThreshold;

        double coldMid = (criticalCold + cold) / 2.0;
        double normalSplit = cool + (normalHigh - cool) * (2.0 / 3.0);
        double hotMid = (normalHigh + hot) / 2.0;

        if (bodyTemp < criticalCold - 1.5) {
            return 0;
        }
        if (bodyTemp < criticalCold) {
            return 1;
        }
        if (bodyTemp < coldMid) {
            return 2;
        }
        if (bodyTemp < cold) {
            return 3;
        }
        if (bodyTemp < cool) {
            return 4;
        }
        if (bodyTemp < normalSplit) {
            return 5;
        }
        if (bodyTemp <= normalHigh) {
            return 6;
        }
        if (bodyTemp < hotMid) {
            return 7;
        }
        if (bodyTemp <= hot) {
            return 8;
        }
        if (bodyTemp < hot + 1.0) {
            return 9;
        }
        if (bodyTemp < hot + 2.0) {
            return 10;
        }
        return FRAME_COUNT - 1;
    }

    public static HudLayout computeLayout(
            int screenWidth,
            int screenHeight,
            double bodyTemp,
            TemperatureConfig config
    ) {
        int frameIndex = getFrameIndex(bodyTemp, config);
        int col = frameIndex % COLUMNS;
        int row = frameIndex / COLUMNS;
        int u = col * FRAME_WIDTH;
        int v = row * FRAME_HEIGHT;

        int centerX = (screenWidth / 2) + config.hudOffsetX;
        int x = centerX - (ICON_WIDTH / 2);
        int y = (screenHeight - BOTTOM_OFFSET_FROM_SCREEN) - ICON_HEIGHT + config.hudOffsetY;
        return new HudLayout(x, y, ICON_WIDTH, ICON_HEIGHT, frameIndex, u, v);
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

        HudLayout layout = computeLayout(
                context.getScaledWindowWidth(),
                context.getScaledWindowHeight(),
                bodyTemperature,
                config
        );

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        context.drawTexture(
                THERMOMETER_TEXTURE,
                layout.x(),
                layout.y(),
                layout.width(),
                layout.height(),
                layout.u(),
                layout.v(),
                FRAME_WIDTH,
                FRAME_HEIGHT,
                TEXTURE_WIDTH,
                TEXTURE_HEIGHT
        );
        RenderSystem.disableBlend();
    }
}
