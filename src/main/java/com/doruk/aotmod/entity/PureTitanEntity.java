package com.doruk.aotmod.entity;

import com.doruk.aotmod.item.UltrahardBladeItem;
import com.doruk.aotmod.registry.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PureTitanEntity extends HostileEntity {
    public int blindTicks = 0;
    public int kneelTicks = 0;

    public PureTitanEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public float getStepHeight() {
        return 2.5f;
    }

    public static DefaultAttributeContainer.Builder createTitanAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 120.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 14.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.85);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 24.0f));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (blindTicks > 0) {
            blindTicks--;
            this.getNavigation().stop();
        }
        if (kneelTicks > 0) {
            kneelTicks--;
            this.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 10, 4, false, false));
        }
        if (!this.getWorld().isClient && this.getTarget() != null && this.age % 120 == 0) {
            this.getWorld().playSound(null, this.getBlockPos(), ModSounds.PURE_TITAN_ROAR, SoundCategory.HOSTILE, 1.6f, 0.9f);
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.getAttacker() instanceof PlayerEntity player && !this.getWorld().isClient) {
            double hitY = player.getEyeY() - this.getY();
            double height = this.getHeight();
            Vec3d titanForward = Vec3d.fromPolar(0, this.getYaw()).normalize();
            Vec3d toPlayer = player.getPos().subtract(this.getPos()).normalize();
            double dot = titanForward.dotProduct(toPlayer);

            boolean holdingBlade = player.getMainHandStack().getItem() instanceof UltrahardBladeItem;
            double speed = player.getVelocity().length();

            if (dot < -0.25 && hitY > height * 0.55 && holdingBlade) {
                float multiplier = speed > 0.65 ? 12.0f : 4.0f;
                ServerWorld sw = (ServerWorld) this.getWorld();
                sw.spawnParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + height * 0.8, this.getZ(), 20, 1.0, 1.0, 1.0, 0.1);
                player.sendMessage(Text.literal(speed > 0.65 ? "§c§lKRİTİK ENSE KESİMİ! (Yüksek Hız)" : "§eEnse Kesimi!"), true);
                return super.damage(source, amount * multiplier);
            }

            if (dot >= -0.25 && hitY > height * 0.72) {
                this.blindTicks = 120;
                player.sendMessage(Text.literal("§b[Göz Darbesi] §fTitan gözlerini kapattı ve körleşti!"), true);
                return super.damage(source, amount * 0.5f);
            }

            if (hitY <= height * 0.35 && holdingBlade) {
                this.kneelTicks = 140;
                player.sendMessage(Text.literal("§a[Bacak Kesimi] §fTitan diz çöktü, ensesi açıkta!"), true);
                return super.damage(source, amount * 0.8f);
            }
        }
        return super.damage(source, amount * 0.15f);
    }
}
