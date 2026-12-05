package icy.betterhorses.net.gametest;

import icy.betterhorses.net.HorseBreed;
import icy.betterhorses.net.HorseTracker;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.ModEntities;
import icy.betterhorses.net.ModItems;
import icy.betterhorses.net.inventory.GearSlot;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class AbsorptionGameTest {

    @GameTest(maxTicks = 20)
    public void ownerFullyAbsorbingAHitStillRousesTheirHorse(GameTestHelper helper) {
        helper.setBlock(2, 1, 2, Blocks.STONE);
        AbstractHorse horse = helper.spawn(ModEntities.CLYDESDALE_HORSE, 2, 2, 2);
        IHorseData data = IHorseData.of(horse);
        data.bh_setBreed(HorseBreed.CLYDESDALE);
        horse.setTamed(true);
        data.bh_setBond(60);

        ServerLevel level = helper.getLevel();
        ServerPlayer owner = helper.makeMockServerPlayerInLevel();
        owner.setPos(helper.absoluteVec(new Vec3(2, 2, 3)));
        data.bh_setOwner(owner.getUUID());
        HorseTracker.register(horse);

        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 2, 2, 4);
        owner.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
        owner.getAbilities().invulnerable = false;
        owner.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 4));

        DamageSource source = level.damageSources().mobAttack(zombie);
        float health = owner.getHealth();
        float absorption = owner.getAbsorptionAmount();
        owner.hurtServer(level, source, 2.0F);
        helper.assertTrue(owner.getHealth() == health && owner.getAbsorptionAmount() < absorption,
                "setup: the hit should consume absorption without lowering health");

        helper.assertTrue(zombie.getUUID().equals(data.bh_getCombatTarget()),
                "the horse should still rouse and target the attacker even though the hit was fully absorbed");
        helper.succeed();
    }

    @GameTest(maxTicks = 20)
    public void horseFullyAbsorbingAHitStillUsesItsMedkit(GameTestHelper helper) {
        helper.setBlock(2, 1, 2, Blocks.STONE);
        AbstractHorse horse = helper.spawn(ModEntities.CLYDESDALE_HORSE, 2, 2, 2);
        IHorseData data = IHorseData.of(horse);
        data.bh_setBreed(HorseBreed.CLYDESDALE);
        data.bh_setOwner(UUID.randomUUID());
        horse.setTamed(true);
        data.bh_getGearContainer().setItem(GearSlot.MEDKIT.ordinal(), new ItemStack(ModItems.HORSE_MEDKIT));
        horse.setHealth(horse.getMaxHealth() * 0.4F);

        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 2, 2, 4);
        horse.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 4));
        float health = horse.getHealth();
        float absorption = horse.getAbsorptionAmount();

        ServerLevel level = helper.getLevel();
        DamageSource source = level.damageSources().mobAttack(zombie);
        horse.hurtServer(level, source, 2.0F);
        helper.assertTrue(horse.getHealth() == health && horse.getAbsorptionAmount() < absorption,
                "setup: the hit should consume absorption without lowering health");

        helper.assertTrue(
                data.bh_getGearContainer().getItem(GearSlot.MEDKIT.ordinal()).isEmpty(),
                "the medkit should be consumed even though the hit's health damage was fully absorbed");
        helper.assertTrue(horse.hasEffect(MobEffects.REGENERATION),
                "the medkit's regeneration effect should have been applied");
        helper.succeed();
    }
}
