package com.doruk.aotmod.registry;

import com.doruk.aotmod.AotMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {
    public static final SoundEvent TITAN_TRANSFORM = registerSound("titan_transform");
    public static final SoundEvent ODM_HOOK_FIRE = registerSound("odm_hook_fire");
    public static final SoundEvent FOUNDING_ACTIVATE = registerSound("founding_activate");
    public static final SoundEvent ATTACK_TITAN_ROAR = registerSound("attack_titan_roar");
    public static final SoundEvent HARDENING_CRYSTAL = registerSound("hardening_crystal");
    public static final SoundEvent PURE_TITAN_ROAR = registerSound("pure_titan_roar");
    public static final SoundEvent COLOSSAL_BETRAYAL_THEME = registerSound("colossal_betrayal_theme");

    private static SoundEvent registerSound(String name) {
        Identifier id = new Identifier(AotMod.MOD_ID, name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void register() {}
}
