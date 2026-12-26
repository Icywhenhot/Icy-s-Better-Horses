package icy.betterhorses.net.client.render;

import icy.betterhorses.net.HorseBreed;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.ModSounds;
import icy.betterhorses.net.entity.BhBreedHorse;
import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.WalkAnimationState;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class HoofBeats {

    private record Gait(float[] landings, float[] weights, float volume) {}

    private static final Gait WALK = new Gait(new float[]{0.0F, 0.25F, 0.5F, 0.75F}, new float[]{0.6F, 1.0F, 0.6F, 1.0F}, 0.5F);
    private static final Gait TOLT = new Gait(new float[]{0.0F, 0.25F, 0.5F, 0.75F}, new float[]{0.6F, 0.7F, 0.6F, 0.7F}, 0.42F);
    private static final Gait TROT = new Gait(new float[]{0.413F, 0.913F}, new float[]{0.75F, 0.75F}, 0.45F);
    private static final Gait CANTER = new Gait(new float[]{1.0F / 3.0F, 2.0F / 3.0F, 1.0F}, new float[]{0.65F, 0.8F, 0.95F}, 0.45F);
    private static final Gait GALLOP = new Gait(new float[]{0.0F, 0.167F, 0.25F, 0.417F}, new float[]{0.75F, 0.8F, 0.9F, 1.0F}, 0.45F);

    private static final double RANGE = 16.0D;
    private static final int BREATH_ODDS = 40;

    private float last = Float.NaN;

    public static void tick(Minecraft client) {
        if (client.isPaused()) return;
        Vec3 ear = client.gameRenderer.getMainCamera().getPosition();
        for (BhBreedHorse horse : client.level.getEntitiesOfClass(BhBreedHorse.class,
                client.player.getBoundingBox().inflate(RANGE * 2.0D), h -> h.isAlive() && h.position().distanceToSqr(ear) < RANGE * RANGE)) {
            if (client.level.tickRateManager().isEntityFrozen(horse)) continue;
            HorseCartEntity coach = HorseCartEntity.clientCoachOfPartner(horse);
            AbstractHorse lead = coach == null ? null : coach.boundHorse();
            WalkAnimationState walk = (lead == null ? horse : lead).walkAnimation;
            BhHorseModel.sense(horse, horse.getId(), walk.position(0.0F) * (horse.isBaby() ? 3.0F : 1.0F), Math.min(1.0F, walk.speed(0.0F)),
                    horse.tickCount, 0.0F, 0.0F, 0.0F);
        }
    }

    void follow(AbstractHorse horse, BhHorseRenderState state) {
        final float now = state.stridePhase / Mth.TWO_PI;
        final float from = last;
        last = now;
        if (Float.isNaN(from) || now == from || Math.abs(now - from) > 0.5F || state.entityId != horse.getId()
                || state.moveWeight < 0.3F || !state.onGround || state.isPassenger || state.swimWeight > 0.0F
                || state.jumpLegWeight > 0.3F || state.rearWeight > 0.3F || horse.isSilent()) {
            return;
        }
        Gait gait = state.runWeight > 0.5F ? GALLOP : state.canterWeight > 0.5F ? CANTER
                : state.toltWeight > 0.5F ? TOLT : state.trotWeight > 0.5F ? TROT : WALK;
        for (int i = 0; i < gait.landings.length; i++) {
            float at = gait.landings[i];
            if (Mth.floor(now - at) != Mth.floor(from - at)) {
                land(horse, gait, gait.weights[i]);
            }
        }
    }

    private static void land(AbstractHorse horse, Gait gait, float weight) {
        RandomSource random = horse.getRandom();
        HorseBreed breed = IHorseData.of(horse).bh_getBreed();
        boolean hard = hard(horse);
        SoundEvent sound = gait == WALK ? hard ? ModSounds.HOOF_HARD_WALK : ModSounds.HOOF_SOFT_WALK
                : hard ? ModSounds.HOOF_HARD : ModSounds.HOOF_SOFT;
        float volume = gait.volume * weight * (0.88F + random.nextFloat() * 0.17F);
        float pitch = 0.95F + random.nextFloat() * 0.11F;
        if (breed.isDonkey()) {
            volume *= 0.6F;
            pitch *= 1.18F;
        } else if (!horse.isTamed()) {
            volume *= 0.7F;
        }
        if (horse.isBaby()) {
            volume *= 0.6F;
            pitch *= 1.25F;
        }
        horse.level().playLocalSound(horse.getX(), horse.getY(), horse.getZ(), sound, horse.getSoundSource(), volume, pitch, false);
        if (gait == GALLOP && breed.neighs() && random.nextInt(BREATH_ODDS) == 0) {
            horse.level().playLocalSound(horse.getX(), horse.getEyeY(), horse.getZ(), SoundEvents.HORSE_BREATHE, horse.getSoundSource(), 0.5F, 1.0F, false);
        }
    }

    private static boolean hard(AbstractHorse horse) {
        BlockState top = horse.level().getBlockState(horse.blockPosition());
        if (top.is(Blocks.SNOW) || top.is(BlockTags.WOOL_CARPETS)) return false;
        BlockPos on = horse.getOnPos();
        BlockState ground = horse.level().getBlockState(on);
        return ground.is(Blocks.BEDROCK) || ground.getSoundType(horse.level(), on, horse) == SoundType.GLASS
                || ground.is(BlockTags.MINEABLE_WITH_PICKAXE) || ground.is(BlockTags.MINEABLE_WITH_AXE);
    }
}
