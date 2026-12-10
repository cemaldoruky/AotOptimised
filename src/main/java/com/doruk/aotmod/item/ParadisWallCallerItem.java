package com.doruk.aotmod.item;

import com.doruk.aotmod.registry.ModEntities;
import net.minecraft.block.Blocks;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ParadisWallCallerItem extends Item {
    public ParadisWallCallerItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient && world instanceof ServerWorld sw) {
            BlockPos center = user.getBlockPos();
            int radius = 36;
            int height = 28;
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    double dist = Math.sqrt(x * x + z * z);
                    if (dist >= radius - 1.5 && dist <= radius + 1.5) {
                        for (int y = -1; y < height; y++) {
                            sw.setBlockState(center.add(x, y, z), Blocks.STONE_BRICKS.getDefaultState());
                        }
                    }
                }
            }
            ModEntities.PURE_TITAN.spawn(sw, center.add(radius + 10, 1, 0), SpawnReason.SPAWN_EGG);
            ModEntities.ABNORMAL_TITAN.spawn(sw, center.add(-radius - 10, 1, 5), SpawnReason.SPAWN_EGG);
            user.sendMessage(Text.literal("§6[Paradis] §fSur Maria halkası ve dış bölgede Saf/Anormal Titanlar oluşturuldu!"), false);
        }
        return TypedActionResult.success(user.getStackInHand(hand));
    }
}
