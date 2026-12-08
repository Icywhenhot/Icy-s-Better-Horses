package icy.betterhorses.net;

import icy.betterhorses.net.entity.Bandit;
import icy.betterhorses.net.entity.BhBreedHorse;
import icy.betterhorses.net.registry.BhBreeds;
import icy.betterhorses.net.tuning.Tune;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

public final class Bandits {

    public static final Tune PATROL_CHANCE = Tune.of("bandits", "patrol_chance", 0.5D).within(0.0D, 1.0D);
    public static final Tune ARMOR_CHANCE = Tune.of("bandits", "armor_chance", 0.4D).within(0.0D, 1.0D);
    private static final Tune LEATHER = Tune.of("bandits", "leather_weight", 40.0D).within(0.0D, 1000.0D);
    private static final Tune COPPER = Tune.of("bandits", "copper_weight", 25.0D).within(0.0D, 1000.0D);
    private static final Tune IRON = Tune.of("bandits", "iron_weight", 20.0D).within(0.0D, 1000.0D);
    private static final Tune GOLD = Tune.of("bandits", "gold_weight", 12.0D).within(0.0D, 1000.0D);
    private static final Tune DIAMOND = Tune.of("bandits", "diamond_weight", 3.0D).within(0.0D, 1000.0D);
    public static final Tune RING = Tune.of("bandits", "ring_radius", 3.5D).within(2.0D, 12.0D);
    public static final Tune HAT_DROP = Tune.of("bandits", "hat_drop_chance", 0.05D).within(0.0D, 1.0D);
    public static final Tune RAID_BANDITS = Tune.of("bandits", "raid_bandits_per_wave", 2.0D).within(0.0D, 12.0D);
    public static final Tune RAID_FIRST_WAVE = Tune.of("bandits", "raid_first_wave", 2.0D).within(1.0D, 10.0D);
    public static final Tune RAID_LEADER = Tune.of("bandits", "raid_leader_chance", 0.3D).within(0.0D, 1.0D);
    public static final Tune CHARGE_COOLDOWN = Tune.of("bandits", "charge_cooldown", 160.0D).within(20.0D, 6000.0D);

    public static final String MOUNT_TAG = "icys-better-horses.bandit_mount";
    private static final String RIDE_KEY = "bandit_ride";
    private static final double PLAYER_INPUT = 0.98D;

    private Bandits() {}

    public static boolean rollPatrol(RandomSource random) {
        return random.nextDouble() < PATROL_CHANCE.get();
    }

    public static @Nullable AbstractHorse mount(ServerLevel level, BlockPos pos, RandomSource random, boolean captain) {
        EntityType<? extends BhBreedHorse> type = captain ? ModEntities.GIGANTEUS_HORSE : breedFor(level, pos, random);
        AbstractHorse horse = type.create(level, EntitySpawnReason.JOCKEY);
        if (horse == null) {
            return null;
        }
        horse.snapTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
        horse.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.JOCKEY,
                new AgeableMob.AgeableMobGroupData(false));
        horse.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
        horse.setGuaranteedDrop(EquipmentSlot.SADDLE);
        Item armor = armor(random, captain);
        if (armor != null) {
            horse.setItemSlot(EquipmentSlot.BODY, new ItemStack(armor));
            horse.setGuaranteedDrop(EquipmentSlot.BODY);
        }
        if (captain) {
            IHorseData.of(horse).bh_getBannerContainer().setItem(0,
                    Raid.getOminousBannerInstance(level.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN)));
        }
        horse.addTag(MOUNT_TAG);
        ((IBanditHorse) horse).bh_setBanditHorse(true);
        return horse;
    }

    public static EntityType<? extends BhBreedHorse> breedFor(ServerLevel level, BlockPos pos, RandomSource random) {
        HorseBreed breed = HorseBreed.pickForBiome(level.getBiome(pos), random);
        if (breed == null || breed.isWild()) {
            breed = HorseBreed.anySpawning(random);
        }
        ResourceKey<icy.betterhorses.net.registry.BreedType> key = breed.isWild() ? null : BhBreeds.keyOf(breed);
        EntityType<? extends BhBreedHorse> type = key == null ? null : ModEntities.forBreed(key);
        return type != null ? type : ModEntities.MUSTANG_HORSE;
    }

    private static @Nullable Item armor(RandomSource random, boolean always) {
        if (!always && random.nextDouble() >= ARMOR_CHANCE.get()) {
            return null;
        }
        Tune[] weights = {LEATHER, COPPER, IRON, GOLD, DIAMOND};
        Item[] items = {Items.LEATHER_HORSE_ARMOR, Items.COPPER_HORSE_ARMOR, Items.IRON_HORSE_ARMOR,
                Items.GOLDEN_HORSE_ARMOR, Items.DIAMOND_HORSE_ARMOR};
        double total = 0.0D;
        for (Tune w : weights) {
            total += w.get();
        }
        if (total <= 0.0D) {
            return always ? Items.LEATHER_HORSE_ARMOR : null;
        }
        double roll = random.nextDouble() * total;
        for (int i = 0; i < weights.length; i++) {
            roll -= weights[i].get();
            if (roll < 0.0D) {
                return items[i];
            }
        }
        return items[items.length - 1];
    }

    public static void joinWave(Raid raid, ServerLevel level, BlockPos pos, int wave) {
        if (wave < RAID_FIRST_WAVE.ticks()) {
            return;
        }
        boolean lead = level.getRandom().nextDouble() < RAID_LEADER.get();
        for (int i = 0; i < RAID_BANDITS.ticks(); i++) {
            Bandit bandit = ModEntities.BANDIT.create(level, EntitySpawnReason.EVENT);
            if (bandit == null) {
                continue;
            }
            if (i == 0 && lead) {
                Raider old = raid.getLeader(wave);
                ItemStack banner = Raid.getOminousBannerInstance(level.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN));
                if (old != null) {
                    old.setPatrolLeader(false);
                    if (ItemStack.matches(old.getItemBySlot(EquipmentSlot.HEAD), banner)) {
                        old.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                    }
                }
                bandit.setPatrolLeader(true);
                raid.setLeader(wave, bandit);
            }
            raid.joinRaid(level, wave, bandit, pos, false);
        }
    }

    public static boolean isFeral(AbstractHorse horse) {
        return !horse.isTamed() && ((IBanditHorse) horse).bh_isBanditHorse();
    }

    public static boolean isMount(AbstractHorse horse) {
        return horse.entityTags().contains(MOUNT_TAG);
    }

    public static void startRide(AbstractHorse horse) {
        BhHorseAttributes.clear(horse, Attributes.MOVEMENT_SPEED, BhHorseAttributes.Source.ABILITY, RIDE_KEY);
        double speed = horse.getAttributeValue(Attributes.MOVEMENT_SPEED);
        if (speed <= 1.0E-4D) {
            return;
        }
        double boost = Mth.clamp(Math.sqrt(PLAYER_INPUT / speed) - 1.0D, 0.0D, 10.0D);
        BhHorseAttributes.apply(horse, Attributes.MOVEMENT_SPEED, BhHorseAttributes.Source.ABILITY, RIDE_KEY,
                boost, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    public static void endRide(AbstractHorse horse) {
        BhHorseAttributes.clear(horse, Attributes.MOVEMENT_SPEED, BhHorseAttributes.Source.ABILITY, RIDE_KEY);
        horse.removeTag(MOUNT_TAG);
    }
}
