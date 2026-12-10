package com.doruk.aotmod.registry;

import com.doruk.aotmod.AotMod;
import com.doruk.aotmod.item.*;
import com.doruk.aotmod.titan.TitanType;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModItems {
    public static final Item ODM_GEAR = reg("odm_gear", new OdmGearItem(new FabricItemSettings().maxCount(1)));
    public static final Item ULTRAHARD_BLADE = reg("ultrahard_blade", new UltrahardBladeItem(new FabricItemSettings().maxCount(1)));
    public static final Item SPARE_BLADE_BOX = reg("spare_blade_box", new Item(new FabricItemSettings().maxCount(16)));
    public static final Item GAS_CANISTER = reg("gas_canister", new Item(new FabricItemSettings().maxCount(16)));
    public static final Item PARADIS_WALL_CALLER = reg("paradis_wall_caller", new ParadisWallCallerItem(new FabricItemSettings().maxCount(1)));

    public static final Item SYRINGE_ATTACK = reg("syringe_attack", new TitanSyringeItem(TitanType.ATTACK, new FabricItemSettings().maxCount(1)));
    public static final Item SYRINGE_ARMORED = reg("syringe_armored", new TitanSyringeItem(TitanType.ARMORED, new FabricItemSettings().maxCount(1)));
    public static final Item SYRINGE_COLOSSAL = reg("syringe_colossal", new TitanSyringeItem(TitanType.COLOSSAL, new FabricItemSettings().maxCount(1)));
    public static final Item SYRINGE_FEMALE = reg("syringe_female", new TitanSyringeItem(TitanType.FEMALE, new FabricItemSettings().maxCount(1)));
    public static final Item SYRINGE_BEAST = reg("syringe_beast", new TitanSyringeItem(TitanType.BEAST, new FabricItemSettings().maxCount(1)));
    public static final Item SYRINGE_JAW = reg("syringe_jaw", new TitanSyringeItem(TitanType.JAW, new FabricItemSettings().maxCount(1)));
    public static final Item SYRINGE_CART = reg("syringe_cart", new TitanSyringeItem(TitanType.CART, new FabricItemSettings().maxCount(1)));
    public static final Item SYRINGE_WARHAMMER = reg("syringe_warhammer", new TitanSyringeItem(TitanType.WARHAMMER, new FabricItemSettings().maxCount(1)));
    public static final Item SYRINGE_FOUNDING = reg("syringe_founding", new TitanSyringeItem(TitanType.FOUNDING, new FabricItemSettings().maxCount(1)));

    public static final Item PURE_TITAN_EGG = reg("pure_titan_spawn_egg", new SpawnEggItem(ModEntities.PURE_TITAN, 0xC68642, 0x8D5524, new FabricItemSettings()));
    public static final Item ABNORMAL_TITAN_EGG = reg("abnormal_titan_spawn_egg", new SpawnEggItem(ModEntities.ABNORMAL_TITAN, 0x8D5524, 0xFF0000, new FabricItemSettings()));

    public static final ItemGroup AOT_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            new Identifier(AotMod.MOD_ID, "aot_tab"),
            FabricItemGroup.builder()
                    .displayName(Text.translatable("itemGroup.aotmod.aot_tab"))
                    .icon(() -> new ItemStack(ODM_GEAR))
                    .entries((ctx, entries) -> {
                        entries.add(ODM_GEAR);
                        entries.add(ULTRAHARD_BLADE);
                        entries.add(SPARE_BLADE_BOX);
                        entries.add(GAS_CANISTER);
                        entries.add(PARADIS_WALL_CALLER);
                        entries.add(SYRINGE_ATTACK);
                        entries.add(SYRINGE_ARMORED);
                        entries.add(SYRINGE_COLOSSAL);
                        entries.add(SYRINGE_FEMALE);
                        entries.add(SYRINGE_BEAST);
                        entries.add(SYRINGE_JAW);
                        entries.add(SYRINGE_CART);
                        entries.add(SYRINGE_WARHAMMER);
                        entries.add(SYRINGE_FOUNDING);
                        entries.add(PURE_TITAN_EGG);
                        entries.add(ABNORMAL_TITAN_EGG);
                    }).build()
    );

    private static Item reg(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(AotMod.MOD_ID, name), item);
    }

    public static void register() {}
}
