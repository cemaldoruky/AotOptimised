package com.doruk.aotmod.network;

import com.doruk.aotmod.AotMod;
import com.doruk.aotmod.item.OdmGearItem;
import com.doruk.aotmod.registry.ModItems;
import com.doruk.aotmod.registry.ModSounds;
import com.doruk.aotmod.titan.TitanManager;
import com.doruk.aotmod.titan.TitanType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

import java.util.UUID;

public class AotNetworking {
    public static final Identifier ODM_ACTION_ID = new Identifier(AotMod.MOD_ID, "odm_action");
    public static final Identifier TITAN_SYNC_ID = new Identifier(AotMod.MOD_ID, "titan_sync");

    public static void sendOdmAction(int actionCode) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(actionCode);
        ClientPlayNetworking.send(ODM_ACTION_ID, buf);
    }

    public static void syncTitanState(ServerPlayerEntity player, TitanType type) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeUuid(player.getUuid());
        buf.writeString(type.id);
        player.getServerWorld().getPlayers().forEach(p -> ServerPlayNetworking.send(p, TITAN_SYNC_ID, PacketByteBufs.copy(buf)));
    }

    public static void registerServerPackets() {
        ServerPlayNetworking.registerGlobalReceiver(ODM_ACTION_ID, (server, player, handler, buf, responseSender) -> {
            int action = buf.readInt();
            server.execute(() -> handleAction(player, action));
        });
    }

    public static void registerClientPackets() {
        ClientPlayNetworking.registerGlobalReceiver(TITAN_SYNC_ID, (client, handler, buf, responseSender) -> {
            UUID uuid = buf.readUuid();
            String titanId = buf.readString();
            client.execute(() -> TitanManager.setClientTitan(uuid, TitanType.fromId(titanId)));
        });
    }

    private static void handleAction(ServerPlayerEntity player, int action) {
        if (action == 4) {
            TitanManager.triggerSpecialAbility(player);
            return;
        }
        if (action == 5) {
            TitanManager.revert(player);
            return;
        }
        if (action == 6) {
            for (int i = 0; i < player.getInventory().size(); i++) {
                ItemStack st = player.getInventory().getStack(i);
                if (st.isOf(ModItems.SPARE_BLADE_BOX)) {
                    st.decrement(1);
                    player.getInventory().offerOrDrop(new ItemStack(ModItems.ULTRAHARD_BLADE));
                    player.sendMessage(Text.literal("§a[ODM] Yeni Ultra Sert Çelik Bıçak takıldı!"), true);
                    return;
                }
            }
            return;
        }

        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof OdmGearItem)) return;

        if (action == 1 || action == 2) {
            HitResult hit = player.raycast(55.0, 0.0f, false);
            if (hit.getType() != HitResult.Type.MISS) {
                Vec3d dir = hit.getPos().subtract(player.getEyePos()).normalize();
                double sideOffset = (action == 1) ? -0.15 : 0.15;
                player.setVelocity(dir.x * 1.65 + sideOffset, dir.y * 1.45 + 0.35, dir.z * 1.65);
                player.velocityModified = true;
                player.fallDistance = 0;
                player.getServerWorld().playSound(null, player.getBlockPos(), ModSounds.ODM_HOOK_FIRE, SoundCategory.PLAYERS, 1.0f, 1.2f);
            }
        } else if (action == 3) {
            Vec3d look = player.getRotationVec(1.0f);
            player.addVelocity(look.x * 0.28, 0.06, look.z * 0.28);
            player.velocityModified = true;
            player.fallDistance = 0;
            player.getServerWorld().spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.5, player.getZ(), 2, 0.1, 0.1, 0.1, 0.01);
        }
    }
}
