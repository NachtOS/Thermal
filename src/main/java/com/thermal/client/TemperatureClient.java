package com.thermal.client;

import com.thermal.ThermalMod;
import com.thermal.item.ThermosItem;
import com.thermal.network.TemperatureNetworking;
import com.thermal.registry.ModItems;
import com.thermal.temperature.TemperatureState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.item.ModelPredicateProviderRegistry;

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
                    int thirst = buf.isReadable() ? buf.readVarInt() : 20;

                    TemperatureState[] states = TemperatureState.values();
                    TemperatureState state = (stateOrdinal >= 0 && stateOrdinal < states.length)
                            ? states[stateOrdinal]
                            : TemperatureState.NORMAL;

                    client.execute(() -> TemperatureHUD.updateState(bodyTemp, envTemp, state, thirst));
                }
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                client.execute(TemperatureHUD::reset));

        HudRenderCallback.EVENT.register(TemperatureHUD::render);

        ModelPredicateProviderRegistry.register(
                ModItems.THERMOS,
                ThermalMod.id("sips"),
                (stack, world, entity, seed) -> ThermosItem.getSips(stack) / (float) ThermosItem.MAX_SIPS
        );
    }
}
