package icy.betterhorses.net;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

public final class BhVoice {

    private BhVoice() {}

    public static void neigh(AbstractHorse horse, float volume, float pitch) {
        if (!breed(horse).neighs()) {
            horse.playAmbientSound();
            return;
        }
        say(horse, ModSounds.HORSE_NEIGH, volume, pitch);
    }

    public static void snort(AbstractHorse horse, float volume) {
        say(horse, snortOf(breed(horse)), volume, 0.94F + horse.getRandom().nextFloat() * 0.12F);
    }

    public static void nicker(AbstractHorse horse, float volume) {
        if (!breed(horse).neighs()) {
            snort(horse, volume);
            return;
        }
        say(horse, ModSounds.HORSE_NICKER, volume, 0.94F + horse.getRandom().nextFloat() * 0.12F);
    }

    public static void warn(AbstractHorse horse, float volume, float pitch) {
        HorseBreed breed = breed(horse);
        if (breed.isDonkey() || breed.isMule()) {
            angry(horse, volume);
            return;
        }
        say(horse, breed.isUndead() ? snortOf(breed) : ModSounds.HORSE_ANGRY_SNORT, volume, pitch);
    }

    public static void squeal(AbstractHorse horse, float volume) {
        if (!breed(horse).neighs()) {
            warn(horse, volume, 1.0F);
            return;
        }
        say(horse, ModSounds.HORSE_SQUEAL, volume, 0.95F + horse.getRandom().nextFloat() * 0.1F);
    }

    public static void angry(AbstractHorse horse, float volume) {
        SoundEvent sound = IHorseData.of(horse).bh_getAngrySound();
        if (sound != null) {
            say(horse, sound, volume, 1.0F);
        }
    }

    private static void say(AbstractHorse horse, SoundEvent sound, float volume, float pitch) {
        horse.playSound(sound, volume, horse.isBaby() ? pitch * 1.4F : pitch);
    }

    private static SoundEvent snortOf(HorseBreed breed) {
        if (breed.isDonkey()) return ModSounds.DONKEY_SNORT;
        if (breed.isMule()) return ModSounds.MULE_SNORT;
        if (breed.isDrowned()) return ModSounds.DROWNED_HORSE_SNORT;
        if (breed.isZombie()) return ModSounds.ZOMBIE_HORSE_SNORT;
        return breed.isSkeleton() ? ModSounds.SKELETON_HORSE_SNORT : ModSounds.HORSE_SNORT;
    }

    private static HorseBreed breed(AbstractHorse horse) {
        return IHorseData.of(horse).bh_getBreed();
    }
}
