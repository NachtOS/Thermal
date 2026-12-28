package com.thermal.client;

import com.thermal.network.TemperatureNetworking;
import com.thermal.temperature.TemperatureState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

/**
 * Client entrypoint registering temperature sync receiver and HUD overlay.
 */
public class TemperatureClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(
                TemperatureNetworking.TEMPERATURE_SYNC_ID,
                (client, handler, buf, responseSender) -> {
                    double bodyTemp = buf.readDouble();
                    double envTemp = buf.readDouble();
                    int stateOrdinal = buf.readVarInt();

                    TemperatureState[] states = TemperatureState.values();
                    TemperatureState state = (stateOrdinal >= 0 && stateOrdinal < states.length)
                            ? states[stateOrdinal]
                            : TemperatureState.NORMAL;

                    client.execute(() -> TemperatureHUD.updateState(bodyTemp, envTemp, state));
                }
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                client.execute(TemperatureHUD::reset));

        HudRenderCallback.EVENT.register(TemperatureHUD::render);
    }
}
