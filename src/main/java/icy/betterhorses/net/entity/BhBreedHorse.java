package icy.betterhorses.net.entity;

import net.minecraft.world.level.block.state.BlockState;
import icy.betterhorses.net.BhHorseBackup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import icy.betterhorses.net.BhBreedData;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.ModEntities;
import icy.betterhorses.net.feature.breed.MuleLine;
import icy.betterhorses.net.feature.breed.MuleSire;
import icy.betterhorses.net.registry.ArchetypeType;
import icy.betterhorses.net.tuning.FoalRules;
import icy.betterhorses.net.tuning.Tuning;
import icy.betterhorses.net.registry.BhRegistries;
import icy.betterhorses.net.registry.BreedCoatSet;
import icy.betterhorses.net.registry.BreedType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;

public abstract class BhBreedHorse extends Horse implements BhBreedEntity {

    private static final EntityDataAccessor<Integer> BH_COAT =
            SynchedEntityData.defineId(BhBreedHorse.class, EntityDataSerializers.INT);

    private static final String COAT_TAG = "BH_Coat";

    protected BhBreedHorse(EntityType<? extends Horse> type, Level level) {
        super(type, level);
    }

    public BreedCoatSet bhCoatSet() {
        ResourceKey<BreedType> key = bhFixedBreed();
        BreedType type = BhRegistries.breedTypeRegistry().getValue(key.identifier());
        if (type == null) {
            throw new IllegalStateException("No BreedType registered for " + key.identifier()
                    + " - is its DeferredRegister<BreedType> targeting BhRegistries.BREED_TYPES actually registered?");
        }
        return type.coats();
    }

    protected boolean bhIsDonkey() {
        return false;
    }

    public int bhSize() {
        BreedType type = BhRegistries.breedTypeRegistry().getValue(bhFixedBreed().identifier());
        return type == null ? BreedType.MEDIUM : type.size();
    }

    public static AttributeSupplier.Builder bhAttributes(ArchetypeType arch) {
        return AbstractHorse.createBaseHorseAttributes()
                .add(Attributes.MAX_HEALTH, arch.midHealth())
                .add(Attributes.MOVEMENT_SPEED, arch.midSpeed())
                .add(Attributes.JUMP_STRENGTH, arch.midJump())
                .add(Attributes.STEP_HEIGHT, arch.stepHeight());
    }

    private BhBreedData bhStats() {
        return BhBreedData.of(bhFixedBreed());
    }

    private void bhRollStats() {
        BhBreedData arch = bhStats();
        setBase(Attributes.MAX_HEALTH, arch.rollHealth(this.random));
        setBase(Attributes.MOVEMENT_SPEED, arch.rollSpeed(this.random));
        setBase(Attributes.JUMP_STRENGTH, arch.rollJump(this.random));
        setHealth(getMaxHealth());
    }

    private void bhInheritStats(BhBreedHorse a, BhBreedHorse b) {
        BhBreedData arch = bhStats();
        setBase(Attributes.MAX_HEALTH, arch.clampHealth(foal(a, b, Attributes.MAX_HEALTH, FoalRules.Stat.HEALTH)));
        setBase(Attributes.MOVEMENT_SPEED, arch.clampSpeed(foal(a, b, Attributes.MOVEMENT_SPEED, FoalRules.Stat.SPEED)));
        setBase(Attributes.JUMP_STRENGTH, arch.clampJump(foal(a, b, Attributes.JUMP_STRENGTH, FoalRules.Stat.JUMP)));
        setHealth(getMaxHealth());
    }

    private double foal(BhBreedHorse a, BhBreedHorse b, Holder<Attribute> attr, FoalRules.Stat stat) {
        return Tuning.foals().inherit(a.getAttributeBaseValue(attr), b.getAttributeBaseValue(attr), stat, this.random);
    }

    private void setBase(Holder<Attribute> attr, double value) {
        AttributeInstance inst = getAttribute(attr);
        if (inst != null) {
            inst.setBaseValue(value);
        }
    }

    @Override
    public int getMaxTemper() {
        return icy.betterhorses.net.feature.breed.WildTraits.maxTemper(this, super.getMaxTemper());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BH_COAT, 0);
    }

    public int bhCoat() {
        return bhCoatSet().clamp(this.entityData.get(BH_COAT));
    }

    public void bhSetCoat(int index) {
        this.entityData.set(BH_COAT, bhCoatSet().clamp(index));
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt(COAT_TAG, this.entityData.get(BH_COAT));
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        BhHorseBackup.forget(this);
        int saved = input.getIntOr(COAT_TAG, -1);
        this.entityData.set(BH_COAT, saved < 0 ? bhCoatSet().roll(this.random) : bhCoatSet().clamp(saved));
    }

    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            EntitySpawnReason reason,
            SpawnGroupData groupData) {
        SpawnGroupData result =
                super.finalizeSpawn(level, difficulty, reason, groupData);
        bhSetCoat(bhCoatSet().roll(this.random));
        bhRollStats();
        return result;
    }

    public void bhConvertFrom(AbstractHorse from) {
        BhBreedData arch = bhStats();
        setBase(Attributes.MAX_HEALTH,
                arch.clampHealth(from.getAttributeBaseValue(Attributes.MAX_HEALTH)));
        setBase(Attributes.MOVEMENT_SPEED,
                arch.clampSpeed(from.getAttributeBaseValue(Attributes.MOVEMENT_SPEED)));
        setBase(Attributes.JUMP_STRENGTH,
                arch.clampJump(from.getAttributeBaseValue(Attributes.JUMP_STRENGTH)));
        setHealth(getMaxHealth());
        bhSetCoat(bhCoatSet().roll(this.random));
    }

    protected void bhInheritCoat(int coatA, int coatB) {
        if (this.random.nextBoolean()) {
            int fresh = bhCoatSet().rollOther(this.random, coatA, coatB);
            if (fresh >= 0) {
                bhSetCoat(fresh);
                return;
            }
        }
        bhSetCoat(this.random.nextBoolean() ? coatA : coatB);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
    }

    @Override
    public AgeableMob getBreedOffspring(
            ServerLevel level,
            AgeableMob partner) {
        if (partner instanceof AbstractHorse horse && IHorseData.of(horse).bh_getBreed().isUndead()) {
            return null;
        }
        if (partner instanceof BhBreedHorse other) {
            if (bhIsDonkey() != other.bhIsDonkey()) {
                int sum = bhSize() + other.bhSize();
                int size = sum / 2 + (sum % 2 == 0 ? 0 : this.random.nextInt(2));
                BhBreedMule mule = ModEntities.MULES.get(size).create(level, EntitySpawnReason.BREEDING);
                if (mule == null) {
                    return null;
                }
                ((BhBreedHorse) mule).bhInheritStats(this, other);
                MuleSire.apply(this, other, mule);
                mule.bhSetLine(MuleLine.born(IHorseData.of(this).bh_getBreed(), IHorseData.of(other).bh_getBreed(), this.random));
                mule.bhSetCoat(mule.bhCoatSet().roll(this.random));
                return mule;
            }
            boolean sameBreed = other.getType() == this.getType();
            BhBreedHorse source = sameBreed || this.random.nextBoolean() ? this : other;
            Entity created =
                    source.getType().create(level, EntitySpawnReason.BREEDING);
            if (!(created instanceof BhBreedHorse foal)) {
                return null;
            }
            ((IHorseData) foal).bh_setBreedKey(source.bhFixedBreed());
            ((IHorseData) foal).bh_setMixedBreed(!sameBreed);
            if (sameBreed) {
                foal.bhInheritCoat(this.bhCoat(), other.bhCoat());
            } else {
                foal.bhInheritCoat(source.bhCoat(), source.bhCoat());
            }
            foal.bhInheritStats(this, other);
            return foal;
        }
        return super.getBreedOffspring(level, partner);
    }
}
