package com.doruk.aotmod.registry;

import com.doruk.aotmod.AotMod;
import com.doruk.aotmod.entity.AbnormalTitanEntity;
import com.doruk.aotmod.entity.PureTitanEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<PureTitanEntity> PURE_TITAN = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(AotMod.MOD_ID, "pure_titan"),
            FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, PureTitanEntity::new)
                    .dimensions(EntityDimensions.fixed(2.2f, 6.5f))
                    .build()
    );

    public static final EntityType<AbnormalTitanEntity> ABNORMAL_TITAN = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(AotMod.MOD_ID, "abnormal_titan"),
            FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, AbnormalTitanEntity::new)
                    .dimensions(EntityDimensions.fixed(2.4f, 7.5f))
                    .build()
    );

    public static void register() {}
}
