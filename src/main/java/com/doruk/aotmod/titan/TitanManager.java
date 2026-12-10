package com.doruk.aotmod.titan;

import com.doruk.aotmod.network.AotNetworking;
import com.doruk.aotmod.registry.ModSounds;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TitanManager {
    private static final Map<UUID, TitanType> ACTIVE_TITANS = new HashMap<>();
    private static final Map<UUID, Integer> REMAINING_TICKS = new HashMap<>();
    private static final Map<UUID, Integer> ABILITY_COOLDOWN = new HashMap<>();

    public static TitanType getTitan(UUID uuid) {
        return ACTIVE_TITANS.getOrDefault(uuid, TitanType.NONE);
    }

    public static void setClientTitan(UUID uuid, TitanType type) {
        if (type == TitanType.NONE) ACTIVE_TITANS.remove(uuid);
        else ACTIVE_TITANS.put(uuid, type);
    }

    public static void transform(ServerPlayerEntity player, TitanType type) {
        ServerWorld world = player.getServerWorld();
        ACTIVE_TITANS.put(player.getUuid(), type);
        REMAINING_TICKS.put(player.getUuid(), type.durationTicks);
        player.calculateDimensions();

        LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(world);
        if (lightning != null) {
            lightning.refreshPositionAfterTeleport(player.getPos());
            lightning.setCosmetic(true);
            world.spawnEntity(lightning);
        }

        world.playSound(null, player.getBlockPos(), ModSounds.TITAN_TRANSFORM, SoundCategory.PLAYERS, 2.0f, 1.0f);
        if (type == TitanType.FOUNDING) {
            world.playSound(null, player.getBlockPos(), ModSounds.FOUNDING_ACTIVATE, SoundCategory.PLAYERS, 2.5f, 1.0f);
        } else if (type == TitanType.COLOSSAL || type == TitanType.ARMORED) {
            world.playSound(null, player.getBlockPos(), ModSounds.COLOSSAL_BETRAYAL_THEME, SoundCategory.MUSIC, 1.5f, 1.0f);
        } else if (type == TitanType.ATTACK) {
            world.playSound(null, player.getBlockPos(), ModSounds.ATTACK_TITAN_ROAR, SoundCategory.PLAYERS, 2.0f, 1.0f);
        }

        if (type == TitanType.COLOSSAL) {
            world.createExplosion(player, player.getX(), player.getY(), player.getZ(), 7.0f, World.ExplosionSourceType.MOB);
        }

        // Low-spec particle count (25 instead of 60 to prevent Vega 3 frame drops)
        world.spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 1.5, player.getZ(), 25, 2.0, 2.5, 2.0, 0.15);
        AotNetworking.syncTitanState(player, type);
        player.sendMessage(Text.literal("§6[AOT] §e" + type.name() + " TITAN §fformuna dönüştün! Özel Yetenek: §a[V] §f| Çıkış: §c[X]"), true);
    }

    public static void revert(ServerPlayerEntity player) {
        TitanType old = getTitan(player.getUuid());
        if (old == TitanType.NONE) return;

        ACTIVE_TITANS.remove(player.getUuid());
        REMAINING_TICKS.remove(player.getUuid());
        player.calculateDimensions();

        ServerWorld world = player.getServerWorld();
        player.setVelocity(0, 1.1, 0);
        player.velocityModified = true;
        world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, player.getX(), player.getY() + 1, player.getZ(), 30, 1.5, 2.0, 1.5, 0.08);
        AotNetworking.syncTitanState(player, TitanType.NONE);
        player.sendMessage(Text.literal("§7[AOT] Titan gövdesi buharlaştı ve enseden çıkış yaptın."), true);
    }

    public static void triggerSpecialAbility(ServerPlayerEntity player) {
        TitanType type = getTitan(player.getUuid());
        if (type == TitanType.NONE) return;

        int cd = ABILITY_COOLDOWN.getOrDefault(player.getUuid(), 0);
        if (cd > 0) {
            player.sendMessage(Text.literal("§cYeteneğin dolması için bekle: " + (cd / 20) + "s"), true);
            return;
        }

        ServerWorld world = player.getServerWorld();
        Vec3d look = player.getRotationVec(1.0f);
        ABILITY_COOLDOWN.put(player.getUuid(), 80);

        switch (type) {
            case ATTACK -> {
                world.playSound(null, player.getBlockPos(), ModSounds.ATTACK_TITAN_ROAR, SoundCategory.PLAYERS, 2.0f, 1.0f);
                player.setVelocity(look.multiply(2.2));
                player.velocityModified = true;
                world.getOtherEntities(player, player.getBoundingBox().expand(5.0)).forEach(e -> {
                    if (e instanceof LivingEntity target) {
                        target.damage(player.getDamageSources().mobAttack(player), 28.0f);
                        target.takeKnockback(2.5, -look.x, -look.z);
                    }
                });
            }
            case ARMORED -> {
                world.playSound(null, player.getBlockPos(), ModSounds.HARDENING_CRYSTAL, SoundCategory.PLAYERS, 2.0f, 1.0f);
                player.setVelocity(look.x * 2.8, 0.2, look.z * 2.8);
                player.velocityModified = true;
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 100, 3));
            }
            case COLOSSAL -> {
                world.spawnParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 3, player.getZ(), 40, 4.0, 4.0, 4.0, 0.2);
                world.getOtherEntities(player, player.getBoundingBox().expand(9.0)).forEach(e -> {
                    if (e instanceof LivingEntity target) {
                        target.setOnFireFor(6);
                        target.damage(player.getDamageSources().inFire(), 22.0f);
                    }
                });
            }
            case FEMALE, WARHAMMER -> {
                world.playSound(null, player.getBlockPos(), ModSounds.HARDENING_CRYSTAL, SoundCategory.PLAYERS, 2.0f, 1.2f);
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 120, 4));
                BlockPos front = player.getBlockPos().add((int)(look.x * 4), 0, (int)(look.z * 4));
                for (int y = 0; y < 5; y++) {
                    world.setBlockState(front.up(y), Blocks.PACKED_ICE.getDefaultState());
                }
            }
            case BEAST -> {
                for (int i = -2; i <= 2; i++) {
                    SmallFireballEntity rock = new SmallFireballEntity(world, player, look.x + i * 0.12, look.y, look.z + i * 0.12);
                    rock.setPosition(player.getX(), player.getEyeY(), player.getZ());
                    world.spawnEntity(rock);
                }
            }
            case JAW, CART -> {
                player.setVelocity(look.x * 2.5, 0.9, look.z * 2.5);
                player.velocityModified = true;
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 140, 3));
            }
            case FOUNDING -> {
                world.playSound(null, player.getBlockPos(), ModSounds.FOUNDING_ACTIVATE, SoundCategory.PLAYERS, 2.5f, 1.0f);
                world.getOtherEntities(player, new Box(player.getBlockPos()).expand(32.0)).forEach(e -> {
                    if (e instanceof LivingEntity target) {
                        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 200, 5));
                        target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 200, 0));
                    }
                });
            }
            default -> {}
        }
    }

    public static void tickPlayer(ServerPlayerEntity player) {
        UUID uuid = player.getUuid();
        int cd = ABILITY_COOLDOWN.getOrDefault(uuid, 0);
        if (cd > 0) ABILITY_COOLDOWN.put(uuid, cd - 1);

        TitanType type = getTitan(uuid);
        if (type == TitanType.NONE) return;

        int left = REMAINING_TICKS.getOrDefault(uuid, 0) - 1;
        if (left <= 0) {
            revert(player);
            return;
        }
        REMAINING_TICKS.put(uuid, left);

        player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 3, false, false));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 40, 2, false, false));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 40, 1, false, false));

        if (player.age % 20 == 0) {
            player.getServerWorld().spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + type.scale, player.getZ(), 2, 0.8, 0.8, 0.8, 0.02);
        }
    }
}
