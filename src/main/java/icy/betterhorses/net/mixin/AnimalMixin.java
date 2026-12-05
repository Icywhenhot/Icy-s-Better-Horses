package icy.betterhorses.net.mixin;

import icy.betterhorses.net.tuning.FoalRules;
import icy.betterhorses.net.tuning.Tuning;
import icy.betterhorses.net.BhHorseKind;
import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.BhCriteria;
import icy.betterhorses.net.BhStamps;
import icy.betterhorses.net.BhHorseSpawnRules;
import icy.betterhorses.net.HorseBreed;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.entity.BhBreedHorse;
import icy.betterhorses.net.feature.Bonding;
import icy.betterhorses.net.registry.BhContent;
import icy.betterhorses.net.registry.GenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(Animal.class)
public abstract class AnimalMixin {

    @com.llamalad7.mixinextras.injector.ModifyExpressionValue(method = "spawnChildFromBreeding", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/Animal;getBreedOffspring(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/AgeableMob;"))
    private net.minecraft.world.entity.AgeableMob bh_babySpawn(net.minecraft.world.entity.AgeableMob child,
            @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) Animal partner) {
        icy.betterhorses.net.hook.BhLivingEvents.babySpawn((Animal) (Object) this, partner, child);
        return child;
    }

    @Inject(method = "checkAnimalSpawnRules", at = @At("HEAD"), cancellable = true)
    private static void bh_relaxHorseGroundCheck(EntityType<? extends Animal> type,
                                                 LevelAccessor level,
                                                 MobSpawnType reason,
                                                 BlockPos pos,
                                                 RandomSource random,
                                                 CallbackInfoReturnable<Boolean> cir) {
        if (BhHorseSpawnRules.appliesTo(type)) {
            cir.setReturnValue(BhHorseSpawnRules.checkHorseLikeGroundRules(type, level, reason, pos));
        }
    }

    @Inject(method = "setInLove", at = @At("HEAD"), cancellable = true)
    private void bh_geldedNoLove(@Nullable Player player, CallbackInfo ci) {
        if ((Object) this instanceof AbstractHorse horse && IHorseData.of(horse).bh_isGelded()) {
            ci.cancel();
        }
    }

    @Inject(method = "canMate", at = @At("HEAD"), cancellable = true)
    private void bh_blockSameGenderBreeding(Animal other, CallbackInfoReturnable<Boolean> cir) {
        Animal self = (Animal) (Object) this;
        if (!BhConfig.genderBreedingEnabled()
                || !(self instanceof AbstractHorse selfHorse) || !(other instanceof AbstractHorse otherHorse)
                || !BhHorseKind.managed(selfHorse) || !BhHorseKind.managed(otherHorse)) {
            return;
        }
        ResourceKey<GenderType> selfGender = IHorseData.of(selfHorse).bh_getGender();
        ResourceKey<GenderType> otherGender = IHorseData.of(otherHorse).bh_getGender();
        if (selfGender.equals(otherGender)) {
            cir.setReturnValue(false);
        }
    }

    @Unique private @Nullable ServerPlayer bh_breeder = null;

    @Inject(method = "finalizeSpawnChildFromBreeding", at = @At("HEAD"))
    private void bh_captureBreeder(ServerLevel level, Animal partner, AgeableMob child, CallbackInfo ci) {
        Animal self = (Animal) (Object) this;
        ServerPlayer breeder = self.getLoveCause();
        this.bh_breeder = breeder != null ? breeder : partner.getLoveCause();
    }

    @Inject(method = "finalizeSpawnChildFromBreeding", at = @At("TAIL"))
    private void bh_finalizeHorseChild(ServerLevel level, Animal partner, AgeableMob child, CallbackInfo ci) {
        Animal self = (Animal) (Object) this;
        ServerPlayer breeder = this.bh_breeder;
        this.bh_breeder = null;
        if (!(self instanceof AbstractHorse selfHorse)
                || !(partner instanceof AbstractHorse partnerHorse)
                || !(child instanceof AbstractHorse childHorse)
                || !BhHorseKind.managed(selfHorse)) {
            return;
        }

        IHorseData selfData = IHorseData.of(selfHorse);
        IHorseData partnerData = IHorseData.of(partnerHorse);
        IHorseData childData = IHorseData.of(childHorse);

        childData.bh_setGender(self.getRandom().nextBoolean() ? BhContent.MALE.key() : BhContent.FEMALE.key());

        bh_bondFoal(level, selfData, partnerData, childHorse);

        if (childHorse instanceof BhBreedHorse) {
            bh_awardFoal(breeder, childData);
            return;
        }

        HorseBreed selfBreed = selfData.bh_getBreed();
        HorseBreed partnerBreed = partnerData.bh_getBreed();
        if (selfBreed.isRealBreed() && partnerBreed.isRealBreed()) {
            if (selfBreed == partnerBreed) {
                childData.bh_setBreed(selfBreed);
                childData.bh_setMixedBreed(false);
            } else {
                HorseBreed chosen = self.getRandom().nextBoolean() ? selfBreed : partnerBreed;
                childData.bh_setBreed(chosen);
                childData.bh_setMixedBreed(true);
            }
        } else {
            HorseBreed species = HorseBreed.speciesFor(childHorse);
            childData.bh_setBreed(species != null ? species : HorseBreed.UNKNOWN_SPECIES);
            childData.bh_setMixedBreed(false);
        }

        bh_inheritBetterStat(selfHorse, partnerHorse, childHorse, Attributes.MAX_HEALTH, VANILLA_MAX_HEALTH, FoalRules.Stat.HEALTH);
        bh_inheritBetterStat(selfHorse, partnerHorse, childHorse, Attributes.MOVEMENT_SPEED, VANILLA_MAX_SPEED, FoalRules.Stat.SPEED);
        bh_inheritBetterStat(selfHorse, partnerHorse, childHorse, Attributes.JUMP_STRENGTH, VANILLA_MAX_JUMP, FoalRules.Stat.JUMP);

        childHorse.setHealth(childHorse.getMaxHealth());

        if (childHorse instanceof Horse childHorseEntity) {
            HorseBreed childBreed = childData.bh_getBreed();
            HorseBreed.Coat coat = childBreed.rollCoat(self.getRandom());
            if (coat != null) {
                ((HorseAccessor) childHorseEntity).bh_setVariantAndMarkings(coat.color(), coat.markings());
            }
        }

        bh_awardFoal(breeder, childData);
    }

    private static void bh_bondFoal(ServerLevel level, IHorseData a, IHorseData b, AbstractHorse foal) {
        for (UUID owner : new UUID[]{a.bh_getOwner(), b.bh_getOwner()}) {
            ServerPlayer player = owner == null ? null : level.getServer().getPlayerList().getPlayer(owner);
            if (player == null || player.level() != level || player.distanceToSqr(foal) > FOAL_WATCH_SQ
                    || icy.betterhorses.net.HorseTracker.atBondLimit(owner)) {
                continue;
            }
            foal.setTamed(true);
            foal.setOwnerUUID(owner);
            IHorseData data = IHorseData.of(foal);
            data.bh_setOwner(owner);
            data.bh_setBond(Bonding.foalBond(a, b));
            return;
        }
    }

    private static final double FOAL_WATCH_SQ = 16.0D * 16.0D;

    private static void bh_awardFoal(@Nullable ServerPlayer breeder, IHorseData childData) {
        BhCriteria.fire(breeder, BhCriteria.FOAL);
        BhStamps.award(breeder, childData.bh_getBreed(), BhStamps.BRED);
        if (childData.bh_isMixedBreed()) {
            BhCriteria.fire(breeder, BhCriteria.MIXED_FOAL);
        }
    }

    private static final double VANILLA_MAX_HEALTH = 30.0D;
    private static final double VANILLA_MAX_SPEED = 0.3375D;
    private static final double VANILLA_MAX_JUMP = 1.0D;

    private static void bh_inheritBetterStat(AbstractHorse p1, AbstractHorse p2, AbstractHorse child,
                                             Attribute attr, double cap, FoalRules.Stat stat) {
        AttributeInstance p1Attr = p1.getAttribute(attr);
        AttributeInstance p2Attr = p2.getAttribute(attr);
        AttributeInstance childAttr = child.getAttribute(attr);
        if (p1Attr == null || p2Attr == null || childAttr == null) return;

        double rolled = Tuning.foals().inherit(p1Attr.getBaseValue(), p2Attr.getBaseValue(), stat, p1.getRandom());
        childAttr.setBaseValue(Math.max(0.0D, Math.min(cap, rolled)));
    }
}
