package icy.betterhorses.net.entity;

import icy.betterhorses.net.Bandits;
import icy.betterhorses.net.ModItems;
import icy.betterhorses.net.goal.BanditRideGoal;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

public class Bandit extends Pillager {

    public static final int LOOKS = 4;
    public static final int CAPTAIN_LOOK = LOOKS;

    private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(Bandit.class, EntityDataSerializers.INT);

    private boolean wantsMount;
    private boolean captain;
    private BanditRideGoal ride;

    public Bandit(EntityType<? extends Pillager> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        ride = new BanditRideGoal(this);
        this.goalSelector.addGoal(1, ride);
    }

    public boolean charging() {
        return ride != null && ride.charging();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LOOK, 0);
    }

    public int look() {
        return this.entityData.get(LOOK);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                                  EntitySpawnReason reason, @Nullable SpawnGroupData groupData) {
        SpawnGroupData out = super.finalizeSpawn(level, difficulty, reason, groupData);
        captain = isPatrolLeader();
        this.entityData.set(LOOK, captain ? CAPTAIN_LOOK : this.random.nextInt(LOOKS));
        wantsMount = reason != EntitySpawnReason.EVENT && reason != EntitySpawnReason.CONVERSION && !isPassenger();
        return out;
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
        if (wantsMount) {
            wantsMount = false;
            mountUp(level);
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
            if (getTarget() == null && hitter != null && hitter.isAlive() && canAttack(hitter)) {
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
        horse.snapTo(getX(), getY(), getZ(), getYRot(), 0.0F);
        if (!level.addFreshEntity(horse)) {
            return;
        }
        if (!startRiding(horse, true, false)) {
            horse.discard();
            return;
        }
        Bandits.startRide(horse);
        if (captain) {
            setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean killedByPlayer) {
        super.dropCustomDeathLoot(level, source, killedByPlayer);
        if (killedByPlayer && this.random.nextDouble() < Bandits.HAT_DROP.get()) {
            int look = look();
            spawnAtLocation(level, new ItemStack(look == 1 || look == 3 ? ModItems.BROWN_COWBOY_HAT : ModItems.BLACK_COWBOY_HAT));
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
        AbstractHorse mount = getVehicle() instanceof AbstractHorse horse && Bandits.isMount(horse) ? horse : null;
        super.remove(reason);
        if (reason == Entity.RemovalReason.DISCARDED && mount != null && !mount.isTamed()) {
            mount.discard();
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("BH_Look", look());
        output.putBoolean("BH_Captain", captain);
        output.putBoolean("BH_WantsMount", wantsMount);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(LOOK, Math.clamp(input.getIntOr("BH_Look", 0), 0, CAPTAIN_LOOK));
        captain = input.getBooleanOr("BH_Captain", false);
        wantsMount = input.getBooleanOr("BH_WantsMount", false);
    }
}
