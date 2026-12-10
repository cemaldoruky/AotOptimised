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
            drawContext.drawTextWithShadow(client.textRenderer, String.format("§b⚡ HIZ: %.0f km/h [KRİTİK KESİM HAZIR]", speed), 10, 10, 0x00FFFF);
        }
        if (titan != TitanType.NONE) {
            drawContext.drawTextWithShadow(client.textRenderer, "§6TITAN FORMU: §e" + titan.name() + " §7([V] Yetenek | [X] Çıkış)", 10, 24, titan.color);
        }
    }
}
