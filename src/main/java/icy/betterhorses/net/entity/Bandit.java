package icy.betterhorses.net.entity;

import icy.betterhorses.net.Bandits;
import icy.betterhorses.net.BhGuns;
import icy.betterhorses.net.ModSounds;
import icy.betterhorses.net.goal.BanditRemountGoal;
import icy.betterhorses.net.goal.BanditRideGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class Bandit extends Pillager {

    private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(Bandit.class, EntityDataSerializers.INT);

    private boolean wantsMount;
    private boolean captain;
    private BanditRideGoal ride;
    private @Nullable UUID steed;
    private long whistledAt = Long.MIN_VALUE / 2;

    public Bandit(EntityType<? extends Pillager> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        ride = new BanditRideGoal(this);
        this.goalSelector.addGoal(1, ride);
        this.goalSelector.addGoal(1, new BanditRemountGoal(this));
        BhGuns.trainOnFoot(this);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        super.populateDefaultEquipmentSlots(random, difficulty);
        setItemSlot(EquipmentSlot.MAINHAND, BhGuns.sidearm());
    }

    @Override
    public void applyRaidBuffs(ServerLevel level, int wave, boolean unused) {
        if (!BhGuns.isGun(getMainHandItem())) {
            super.applyRaidBuffs(level, wave, unused);
        }
    }

    @Override
    public IllagerArmPose getArmPose() {
        if (BhGuns.isGun(getMainHandItem())) {
            return BhGuns.reloading(this) ? IllagerArmPose.CROSSBOW_CHARGE : IllagerArmPose.CROSSBOW_HOLD;
        }
        return super.getArmPose();
    }

    public boolean charging() {
        return ride != null && ride.charging();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LOOK, 0);
    }

    public BanditLook look() {
        return BanditLook.byId(this.entityData.get(LOOK));
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                                  MobSpawnType reason, @Nullable SpawnGroupData groupData) {
        SpawnGroupData out = super.finalizeSpawn(level, difficulty, reason, groupData);
        captain = isPatrolLeader();
        this.entityData.set(LOOK, BanditLook.pick(level.getBiome(blockPosition()), captain, this.random).ordinal());
        wantsMount = reason != MobSpawnType.CONVERSION && !isPassenger()
                && (reason != MobSpawnType.EVENT || getCurrentRaid() != null);
        return out;
    }

    public @Nullable AbstractHorse steed() {
        if (steed == null || !(level() instanceof ServerLevel level)) {
            return null;
        }
        if (level.getEntity(steed) instanceof AbstractHorse horse) {
            if (horse.isAlive() && !horse.isTamed()) {
                return horse;
            }
            forgetSteed();
        }
        return null;
    }

    public void forgetSteed() {
        steed = null;
    }

    public boolean remount(AbstractHorse horse) {
        if (!startRiding(horse, true)) {
            return false;
        }
        horse.addTag(Bandits.MOUNT_TAG);
        Bandits.startRide(horse);
        return true;
    }

    public void whistle() {
        level().playSound(null, getX(), getEyeY(), getZ(), ModSounds.CALL_WHISTLE, SoundSource.HOSTILE,
                4.0F, 0.9F + this.random.nextFloat() * 0.2F);
        whistledAt = level().getGameTime();
    }

    public long whistledAt() {
        return whistledAt;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && raidAlly(target)) {
            return;
        }
        LivingEntity before = getTarget();
        super.setTarget(target);
        if (target instanceof Player && target != before && level() instanceof ServerLevel level && !gangWhistled(level)) {
            whistle();
        }
    }

    public boolean raidAlly(Entity entity) {
        return getCurrentRaid() != null && entity instanceof Raider raider && raider.getCurrentRaid() == getCurrentRaid();
    }

    @Override
    public boolean requiresCustomPersistence() {
        if (getVehicle() instanceof AbstractHorse) {
            return isLeashed() || getCurrentRaid() != null;
        }
        return super.requiresCustomPersistence();
    }

    private boolean gangWhistled(ServerLevel level) {
        long now = level.getGameTime();
        for (Bandit b : level.getEntitiesOfClass(Bandit.class, getBoundingBox().inflate(48.0D))) {
            if (now - b.whistledAt < 200L) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isCaptain() {
        return isPatrolLeader() && (captain || super.isCaptain());
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(level() instanceof ServerLevel level)) {
            return;
        }
        if (wantsMount && (onGround() || isInWater() || isPassenger())) {
            wantsMount = false;
            if (!isPassenger() && !isInWater()) {
                mountUp(level);
            }
        }
        if (getVehicle() instanceof AbstractHorse horse) {
            if (horse.isDeadOrDying()) {
                stopRiding();
                return;
            }
            if (this.tickCount % 20 == 0 && Bandits.isMount(horse)) {
                Bandits.startRide(horse);
            }
            LivingEntity hitter = horse.getLastHurtByMob();
            if (getTarget() == null && hitter != null && hitter.isAlive() && canAttack(hitter) && !raidAlly(hitter)) {
                setTarget(hitter);
            }
            checkDespawn();
        }
    }

    private void mountUp(ServerLevel level) {
        AbstractHorse horse = Bandits.mount(level, blockPosition(), this.random, captain);
        if (horse == null) {
            return;
        }
        horse.moveTo(getX(), getY(), getZ(), getYRot(), 0.0F);
        if (!mountFits(level, horse)) {
            boolean found = false;
            for (BlockPos pos : BlockPos.withinManhattan(blockPosition(), 2, 1, 2)) {
                if (!level.isPositionEntityTicking(pos) || !level.getFluidState(pos).isEmpty()) {
                    continue;
                }
                Vec3 feet = Vec3.atBottomCenterOf(pos);
                horse.setPos(feet.x, feet.y, feet.z);
                if (mountFits(level, horse)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return;
            }
        }
        if (!level.addFreshEntity(horse)) {
            return;
        }
        if (!startRiding(horse, true)) {
            horse.discard();
            return;
        }
        Bandits.startRide(horse);
        steed = horse.getUUID();
        if (captain) {
            setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        }
    }

    private boolean mountFits(ServerLevel level, AbstractHorse horse) {
        AABB box = horse.getBoundingBox().expandTowards(0.0D, this.getBbHeight() * 0.65D, 0.0D);
        return level.getWorldBorder().isWithinBounds(box) && level.loadedAndEntityCanStandOn(horse.blockPosition().below(), horse)
                && level.noCollision(this, box) && level.getEntitiesOfClass(LivingEntity.class, box,
                entity -> entity != this && entity.isAlive()).isEmpty();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean killedByPlayer) {
        super.dropCustomDeathLoot(level, source, killedByPlayer);
        ItemStack hat = look().hat();
        if (!hat.isEmpty() && killedByPlayer && this.random.nextDouble() < Bandits.HAT_DROP.get()) {
            spawnAtLocation(hat);
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (isPassenger()) {
            stopRiding();
        }
    }

    @Override
    public void removeVehicle() {
        if (getVehicle() instanceof AbstractHorse horse && Bandits.isMount(horse)) {
            Bandits.endRide(horse);
        }
        super.removeVehicle();
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        AbstractHorse mount = getVehicle() instanceof AbstractHorse horse && Bandits.isMount(horse) ? horse
                : reason == Entity.RemovalReason.DISCARDED ? steed() : null;
        super.remove(reason);
        if (reason == Entity.RemovalReason.DISCARDED && mount != null && !mount.isTamed()
                && (!mount.isVehicle() || mount.hasPassenger(this))) {
            mount.discard();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);
        output.putInt("BH_Look", this.entityData.get(LOOK));
        output.putBoolean("BH_Captain", captain);
        output.putBoolean("BH_WantsMount", wantsMount);
        if (steed != null) {
            output.putUUID("BH_Steed", steed);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(LOOK, BanditLook.byId(input.getInt("BH_Look")).ordinal());
        captain = input.getBoolean("BH_Captain");
        wantsMount = input.getBoolean("BH_WantsMount");
        steed = input.hasUUID("BH_Steed") ? input.getUUID("BH_Steed") : null;
    }
}
