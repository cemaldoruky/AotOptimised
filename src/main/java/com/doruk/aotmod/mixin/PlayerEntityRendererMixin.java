package com.doruk.aotmod.mixin;

import com.doruk.aotmod.titan.TitanManager;
import com.doruk.aotmod.titan.TitanType;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin extends LivingEntityRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    protected PlayerEntityRendererMixin() {
        super(null, null, 0.0f);
    }

    @Inject(method = "scale(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/util/math/MatrixStack;F)V", at = @At("TAIL"))
    private void onScaleTitanShifter(AbstractClientPlayerEntity player, MatrixStack matrices, float amount, CallbackInfo ci) {
        TitanType type = TitanManager.getTitan(player.getUuid());
        if (type != TitanType.NONE) {
            if (type == TitanType.CART || type == TitanType.JAW) {
                matrices.scale(type.scale * 1.2f, type.scale * 0.75f, type.scale * 1.3f);
            } else {
                matrices.scale(type.scale, type.scale, type.scale);
            }
        }
    }
}
