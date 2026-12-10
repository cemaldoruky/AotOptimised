package com.doruk.aotmod.client;

import com.doruk.aotmod.titan.TitanManager;
import com.doruk.aotmod.titan.TitanType;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class TitanHudOverlay implements HudRenderCallback {
    @Override
    public void onHudRender(DrawContext drawContext, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        double speed = client.player.getVelocity().length() * 72.0;
        TitanType titan = TitanManager.getTitan(client.player.getUuid());

        if (speed > 45.0) {
            drawContext.drawTextWithShadow(
                    client.textRenderer,
                    String.format("HIZ: %.0f km/h [KRITIK KESIM HAZIR]", speed),
                    10,
                    10,
                    0x00FFFF
            );
        }
        if (titan != TitanType.NONE) {
            drawContext.drawTextWithShadow(
                    client.textRenderer,
                    "TITAN FORMU: " + titan.name() + " ([V] Yetenek | [X] Cikis)",
                    10,
                    24,
                    titan.color
            );
        }
    }
}
