package net.gobies.moreartifacts.init;

import net.gobies.moreartifacts.MoreArtifacts;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class MASounds {

    public static final DeferredRegister<SoundEvent> SOUNDS;
    public static final RegistryObject<SoundEvent> CURSED;
    public static final RegistryObject<SoundEvent> STORM_SHOCK;
    public static final RegistryObject<SoundEvent> MANA_SHIELD_HURT;
    public static final RegistryObject<SoundEvent> MANA_SHIELD_BREAK;
    public static final RegistryObject<SoundEvent> MANA_SHIELD_ENABLED;
    public static final RegistryObject<SoundEvent> MANA_SHIELD_DISABLED;
    public static final RegistryObject<SoundEvent> ANNIHILATION_HIT;
    public static final RegistryObject<SoundEvent> ANNIHILATION_STACK;
    public static final RegistryObject<SoundEvent> DEMONIC_CHARGE;
    public static final RegistryObject<SoundEvent> DEMONIC_SLASH;
    public static final RegistryObject<SoundEvent> DEMON_SWORD_DRAWN;
    public static final RegistryObject<SoundEvent> DEMON_SWORD_STORE;

    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
    }

    static {
        SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MoreArtifacts.MOD_ID);
        CURSED = SOUNDS.register("cursed", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MoreArtifacts.MOD_ID, "cursed")));
        STORM_SHOCK = SOUNDS.register("storm_shock", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MoreArtifacts.MOD_ID, "storm_shock")));
        MANA_SHIELD_HURT = SOUNDS.register("mana_shield_hurt", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MoreArtifacts.MOD_ID, "mana_shield_hurt")));
        MANA_SHIELD_BREAK = SOUNDS.register("mana_shield_break", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MoreArtifacts.MOD_ID, "mana_shield_break")));
        MANA_SHIELD_ENABLED = SOUNDS.register("mana_shield_enabled", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MoreArtifacts.MOD_ID, "mana_shield_enabled")));
        MANA_SHIELD_DISABLED = SOUNDS.register("mana_shield_disabled", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MoreArtifacts.MOD_ID, "mana_shield_disabled")));
        ANNIHILATION_HIT = SOUNDS.register("annihilation_hit", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MoreArtifacts.MOD_ID, "annihilation_hit")));
        ANNIHILATION_STACK = SOUNDS.register("annihilation_stack", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MoreArtifacts.MOD_ID, "annihilation_stack")));
        DEMONIC_CHARGE = SOUNDS.register("demonic_charge", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MoreArtifacts.MOD_ID, "demonic_charge")));
        DEMONIC_SLASH = SOUNDS.register("demonic_slash", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MoreArtifacts.MOD_ID, "demonic_slash")));
        DEMON_SWORD_DRAWN = SOUNDS.register("demon_sword_drawn", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MoreArtifacts.MOD_ID, "demon_sword_drawn")));
        DEMON_SWORD_STORE = SOUNDS.register("demon_sword_store", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MoreArtifacts.MOD_ID, "demon_sword_store")));
    }
}