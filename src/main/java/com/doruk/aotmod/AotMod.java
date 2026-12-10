package com.doruk.aotmod;

import com.doruk.aotmod.entity.AbnormalTitanEntity;
import com.doruk.aotmod.entity.PureTitanEntity;
import com.doruk.aotmod.network.AotNetworking;
import com.doruk.aotmod.registry.ModEntities;
import com.doruk.aotmod.registry.ModItems;
import com.doruk.aotmod.registry.ModSounds;
import com.doruk.aotmod.titan.TitanManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AotMod implements ModInitializer {
    public static final String MOD_ID = "aotmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModSounds.register();
        ModItems.register();
        ModEntities.register();
        AotNetworking.registerServerPackets();

        FabricDefaultAttributeRegistry.register(ModEntities.PURE_TITAN, PureTitanEntity.createTitanAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.ABNORMAL_TITAN, AbnormalTitanEntity.createTitanAttributes());

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            server.getPlayerManager().getPlayerList().forEach(TitanManager::tickPlayer);
        });

        LOGGER.info("Attack on Titan v3.1 (Low-Spec Laptop Optimized) loaded!");
    }
}
