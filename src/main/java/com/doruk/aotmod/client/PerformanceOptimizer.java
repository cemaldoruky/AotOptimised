package com.doruk.aotmod.client;

import com.doruk.aotmod.AotMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.text.Text;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class PerformanceOptimizer {
    private static boolean initialApplied = false;
    private static int tickCounter = 0;

    /**
     * Automatically tunes Minecraft video & memory settings for 4GB RAM / Vega 3 laptops
     * without changing any gameplay features.
     */
    public static void applyOptimalSettings(MinecraftClient client, boolean manualTrigger) {
        if (client == null || client.options == null) return;
        GameOptions opts = client.options;

        File marker = new File(client.runDirectory, "config/aotmod_lowspec_applied.flag");
        if (!manualTrigger && marker.exists()) {
            initialApplied = true;
            return;
        }

        try {
            // Graphics & Shaders off -> Fast mode
            opts.getGraphicsMode().setValue(GraphicsMode.FAST);
            // Render & Simulation Distance tuned for 2048 MiB RAM + ODM high-speed flight
            opts.getViewDistance().setValue(6);
            opts.getSimulationDistance().setValue(5);
            // Disable heavy visual overhead
            opts.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            opts.getParticles().setValue(ParticlesMode.DECREASED);
            opts.getAo().setValue(false); // Smooth lighting off = huge Vega 3 FPS boost
            opts.getEntityShadows().setValue(false);
            opts.getEntityDistanceScaling().setValue(0.75);
            opts.getMipmapLevels().setValue(0);
            opts.getBiomeBlendRadius().setValue(1);
            opts.getEnableVsync().setValue(false);
            opts.getMaxFps().setValue(120);
            opts.getDistortionEffectScale().setValue(0.35); // Less nausea/lag on high-speed ODM flight
            opts.getFovEffectScale().setValue(0.5);

            opts.write();

            marker.getParentFile().mkdirs();
            try (FileWriter fw = new FileWriter(marker)) {
                fw.write("Applied AOT Low-Spec Laptop Profile (4GB RAM / Vega 3 Optimized)\n");
            }
            initialApplied = true;
            AotMod.LOGGER.info("AOT Low-Spec Laptop Performance Profile applied!");

            if (client.player != null) {
                client.player.sendMessage(Text.literal("§a[AOT Performans] §f4 GB RAM / Vega 3 düşük sistem FPS & bellek ayarları uygulandı!"), true);
            }
        } catch (Exception e) {
            AotMod.LOGGER.warn("Could not write optimal video options: " + e.getMessage());
        }
    }

    public static void tick(MinecraftClient client) {
        if (!initialApplied && client.options != null) {
            applyOptimalSettings(client, false);
        }

        // Smart RAM pressure relief every 30 seconds (600 ticks) if heap > 82%
        tickCounter++;
        if (tickCounter >= 600) {
            tickCounter = 0;
            Runtime rt = Runtime.getRuntime();
            long maxMem = rt.maxMemory();
            long usedMem = rt.totalMemory() - rt.freeMemory();
            if (maxMem > 0 && ((double) usedMem / maxMem) > 0.82) {
                System.gc();
            }
        }
    }
}
