package icy.betterhorses.net;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ModSounds {

    private static final Map<String, SoundEvent> SOUNDS = new LinkedHashMap<>();

    public static final SoundEvent CALL_WHISTLE = register("call_whistle");
    public static final SoundEvent STABILIZER_INTRO = register("stabilizer_intro");
    public static final SoundEvent STABILIZER_LOOP = register("stabilizer_loop");

    public static final SoundEvent HORSE_ANGRY_SNORT = register("horse_angry_snort");
    public static final SoundEvent HORSE_NEIGH = register("horse_neigh");
    public static final SoundEvent HORSE_SNORT = register("horse_snort");
    public static final SoundEvent HORSE_CHARGE_THUD = register("horse_charge_thud");
    public static final SoundEvent HORSE_STOMP = register("horse_stomp");
    public static final SoundEvent DONKEY_SNORT = register("donkey_snort");
    public static final SoundEvent HORSE_NICKER = register("horse_nicker");
    public static final SoundEvent HORSE_SQUEAL = register("horse_squeal");
    public static final SoundEvent HORSE_GRAZE = register("horse_graze");
    public static final SoundEvent DONKEY_BRAY = register("donkey_bray");
    public static final SoundEvent DONKEY_FOAL = register("donkey_foal");
    public static final SoundEvent DONKEY_ANGRY = register("donkey_angry");
    public static final SoundEvent MULE_ANGRY = register("mule_angry");
    public static final SoundEvent MULE_SNORT = register("mule_snort");
    public static final SoundEvent MULE_CALL = register("mule_call");
    public static final SoundEvent ZOMBIE_HORSE_SNORT = register("zombie_horse_snort");
    public static final SoundEvent SKELETON_HORSE_SNORT = register("skeleton_horse_snort");
    public static final SoundEvent DROWNED_HORSE_SNORT = register("drowned_horse_snort");
    public static final SoundEvent HOOF_SOFT = register("hoof_soft");
    public static final SoundEvent HOOF_HARD = register("hoof_hard");
    public static final SoundEvent HOOF_SOFT_WALK = register("hoof_soft_walk");
    public static final SoundEvent HOOF_HARD_WALK = register("hoof_hard_walk");

    public static void register(RegisterEvent event) {
        event.register(Registries.SOUND_EVENT, helper -> SOUNDS.forEach((path, sound) ->
                helper.register(ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, path), sound)));
    }

    private static SoundEvent register(String path) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, path);
        SoundEvent sound = SoundEvent.createVariableRangeEvent(id);
        SOUNDS.put(path, sound);
        return sound;
    }

    private ModSounds() {}
}
