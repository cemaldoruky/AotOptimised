package com.doruk.aotmod.client.render;

import com.doruk.aotmod.entity.AbnormalTitanEntity;
import com.doruk.aotmod.entity.PureTitanEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class TitanEntityRenderer extends BipedEntityRenderer<PureTitanEntity, BipedEntityModel<PureTitanEntity>> {
    private static final Identifier PURE_TEX = new Identifier("textures/entity/zombie/husk.png");
    private static final Identifier ABNORMAL_TEX = new Identifier("textures/entity/zombie/drowned.png");

    public TitanEntityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new BipedEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER)), 1.5f);
    }

    @Override
    protected void scale(PureTitanEntity entity, MatrixStack matrices, float amount) {
        float baseScale = (entity instanceof AbnormalTitanEntity) ? 4.2f : 3.6f;
        if (entity.kneelTicks > 0) {
            matrices.scale(baseScale, baseScale * 0.55f, baseScale);
        } else {
            matrices.scale(baseScale, baseScale, baseScale);
        }
    }

    @Override
    public Identifier getTexture(PureTitanEntity entity) {
        return (entity instanceof AbnormalTitanEntity) ? ABNORMAL_TEX : PURE_TEX;
    }
}
