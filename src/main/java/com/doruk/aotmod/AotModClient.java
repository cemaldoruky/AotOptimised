package com.doruk.aotmod;

import com.doruk.aotmod.client.KeyBindings;
import com.doruk.aotmod.client.PerformanceOptimizer;
import com.doruk.aotmod.client.TitanHudOverlay;
import com.doruk.aotmod.client.render.TitanEntityRenderer;
import com.doruk.aotmod.network.AotNetworking;
import com.doruk.aotmod.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class AotModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBindings.register();
        AotNetworking.registerClientPackets();
        EntityRendererRegistry.register(ModEntities.PURE_TITAN, TitanEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.ABNORMAL_TITAN, TitanEntityRenderer::new);
        HudRenderCallback.EVENT.register(new TitanHudOverlay());

        ClientTickEvents.END_CLIENT_TICK.register(PerformanceOptimizer::tick);
    }
}
