package com.thermal.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.thermal.ThermalMod;
import com.thermal.temperature.PlayerTemperatureData;
import com.thermal.temperature.TemperatureConfig;
import com.thermal.temperature.TemperatureState;
import com.thermal.temperature.ThirstHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

/**
 * HUD rendering a thermometer between health/hunger and a thirst bar above the hunger bar.
 */
public final class TemperatureHUD {
    public static final Identifier THERMOMETER_TEXTURE =
            ThermalMod.id("textures/gui/temperature_thermometer_states.png");
    public static final Identifier THIRST_TEXTURE =
            ThermalMod.id("textures/gui/thirst.png");
    public static final Identifier POWDER_SNOW_OUTLINE_TEXTURE =
            new Identifier("minecraft", "textures/misc/powder_snow_outline.png");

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

    // thirst.png: 42x18 sheet, 3 horizontal frames (full / half / empty), each 14x18.
    public static final int THIRST_TEXTURE_WIDTH = 48;
    public static final int THIRST_TEXTURE_HEIGHT = 18;
    public static final int THIRST_FRAME_WIDTH = 16;
    public static final int THIRST_FRAME_HEIGHT = 18;
    public static final int THIRST_ICON_WIDTH = 9;
    public static final int THIRST_ICON_HEIGHT = 9;
    public static final int THIRST_ICON_SPACING = 8;
    public static final int THIRST_ICON_COUNT = 10;
    public static final int THIRST_ROW_WIDTH = 9 * THIRST_ICON_SPACING + THIRST_ICON_WIDTH;
    // Vanilla hunger row top: screenHeight - 39. Place thirst directly above it.
    public static final int THIRST_Y_OFFSET_FROM_HUNGER = 1;

    public record HudLayout(int x, int y, int width, int height, int frameIndex, int u, int v) {
    }

    private static boolean hasData = false;
    private static double bodyTemperature = 36.6;
    private static double environmentTemperature = 20.0;
    private static TemperatureState state = TemperatureState.NORMAL;
    private static int thirst = PlayerTemperatureData.MAX_THIRST;
    private static float frostAlpha = 0.0f;
    private static long lastFrostMs = 0L;

    private TemperatureHUD() {
    }

    public static void updateState(double bodyTemp, double envTemp, TemperatureState newState, int newThirst) {
        if (!Double.isFinite(bodyTemp) || !Double.isFinite(envTemp) || newState == null) {
            return;
        }
        bodyTemperature = bodyTemp;
        environmentTemperature = envTemp;
        state = newState;
        thirst = Math.max(0, Math.min(PlayerTemperatureData.MAX_THIRST, newThirst));
        hasData = true;
    }

    public static void reset() {
        hasData = false;
        bodyTemperature = 36.6;
        environmentTemperature = 20.0;
        state = TemperatureState.NORMAL;
        thirst = PlayerTemperatureData.MAX_THIRST;
        frostAlpha = 0.0f;
        lastFrostMs = 0L;
    }

    public static TemperatureState getState() {
        return state;
    }

    public static int getThirst() {
        return thirst;
    }

    public static double getBodyTemperature() {
        return bodyTemperature;
    }

    public static float getPreviewAlpha() {
        long time = Util.getMeasuringTimeMs();
        float pulse = 0.5f + 0.5f * (float) Math.sin(time / 180.0);
        return 0.35f + 0.65f * pulse;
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

        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();
        HudLayout layout = computeLayout(screenWidth, screenHeight, bodyTemperature, config);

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
        renderThirst(context, screenWidth, screenHeight);
        renderCriticalFrost(context, screenWidth, screenHeight, config);
        RenderSystem.disableBlend();
    }

    private static void renderCriticalFrost(DrawContext context, int screenWidth, int screenHeight, TemperatureConfig config) {
        MinecraftClient client = MinecraftClient.getInstance();
        long now = Util.getMeasuringTimeMs();
        float dt = lastFrostMs == 0L ? 0.0F : Math.min(0.1F, (now - lastFrostMs) / 1000.0F);
        lastFrostMs = now;

        if (client.player == null || !client.options.getPerspective().isFirstPerson()) {
            frostAlpha = 0.0F;
            return;
        }
        // Vanilla already draws this overlay while actually frozen (powder snow).
        if (client.player.getFrozenTicks() > 0) {
            frostAlpha = client.player.getFreezingScale();
            return;
        }

        // Frost patterns belong to the coldest thermometer frame (0,0) only,
        // and fade in/out smoothly instead of popping in at full opacity.
        float target = 0.0F;
        if (getFrameIndex(bodyTemperature, config) == 0) {
            target = (float) Math.max(0.65, Math.min(1.0,
                    0.65 + (config.criticalColdThreshold - 1.5 - bodyTemperature) * 0.1));
        }
        float rate = target > frostAlpha ? 2.5F : 6.0F;
        frostAlpha += (target - frostAlpha) * (1.0F - (float) Math.exp(-dt * rate));
        if (frostAlpha < 0.01F) {
            frostAlpha = 0.0F;
            return;
        }

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        context.setShaderColor(1.0F, 1.0F, 1.0F, frostAlpha);
        context.drawTexture(
                POWDER_SNOW_OUTLINE_TEXTURE,
                0,
                0,
                -90,
                0.0F,
                0.0F,
                screenWidth,
                screenHeight,
                screenWidth,
                screenHeight
        );
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void renderThirst(DrawContext context, int screenWidth, int screenHeight) {
        int xStart = screenWidth / 2 + 91 - THIRST_ROW_WIDTH;
        int y = screenHeight - 39 - THIRST_ICON_HEIGHT - THIRST_Y_OFFSET_FROM_HUNGER;
        int points = Math.max(0, Math.min(PlayerTemperatureData.MAX_THIRST, thirst));

        int restore = 0;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            restore = ThirstHelper.getRestorePoints(client.player.getMainHandStack());
            if (restore <= 0) {
                restore = ThirstHelper.getRestorePoints(client.player.getOffHandStack());
            }
        }
        int projected = Math.min(PlayerTemperatureData.MAX_THIRST, points + restore);

        for (int i = 0; i < THIRST_ICON_COUNT; i++) {
            // Like vanilla hunger, icons drain left to right: the leftmost icon empties first.
            int segment = (THIRST_ICON_COUNT - 1 - i) * 2;
            int frame = frameForPoints(points - segment);
            int projectedFrame = frameForPoints(projected - segment);
            int x = xStart + i * THIRST_ICON_SPACING;
            drawThirstFrame(context, x, y, frame);
            if (projectedFrame < frame) {
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, getPreviewAlpha());
                drawThirstFrame(context, x, y, projectedFrame);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    private static int frameForPoints(int iconPoints) {
        return iconPoints >= 2 ? 0 : iconPoints == 1 ? 1 : 2; // 0 full, 1 half, 2 empty
    }

    private static void drawThirstFrame(DrawContext context, int x, int y, int frame) {
        context.drawTexture(
                THIRST_TEXTURE,
                x,
                y,
                THIRST_ICON_WIDTH,
                THIRST_ICON_HEIGHT,
                frame * THIRST_FRAME_WIDTH,
                0,
                THIRST_FRAME_WIDTH,
                THIRST_FRAME_HEIGHT,
                THIRST_TEXTURE_WIDTH,
                THIRST_TEXTURE_HEIGHT
        );
    }
}
