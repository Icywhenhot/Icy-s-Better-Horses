package icy.betterhorses.net.gametest;

import java.util.List;
import icy.betterhorses.net.registry.CommandType;
import icy.betterhorses.net.registry.BhContent;
import icy.betterhorses.net.registry.BhBreeds;
import icy.betterhorses.net.registry.GenderType;
import net.minecraft.resources.ResourceKey;
import icy.betterhorses.net.HorseBreed;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.ModEntities;
import icy.betterhorses.net.ModItems;
import icy.betterhorses.net.inventory.GearSlot;
import net.minecraft.core.BlockPos;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.UUID;

public class HorseStateRoundTripGameTest {

    @GameTest
    public void fullStateRoundTripPerBreed(GameTestHelper helper) {
        helper.setBlock(2, 1, 2, net.minecraft.world.level.block.Blocks.STONE);
        int i = 0;
        for (HorseBreed breed : HorseBreed.values()) {
            if (!breed.isRealBreed()) continue;
            roundTripOneBreed(helper, breed, i++);
        }
        helper.succeed();
    }

    private void roundTripOneBreed(GameTestHelper helper, HorseBreed breed, int index) {
        String ctx = breed.id() + ": ";
        AbstractHorse original = helper.spawn(ModEntities.forBreed(BhBreeds.keyOf(breed)), 2, 2, 2);
        IHorseData data = IHorseData.of(original);

        UUID owner = UUID.randomUUID();
        data.bh_setOwner(owner);
        List<ResourceKey<CommandType>> commands = List.of(BhContent.COMMAND_FOLLOW.key(), BhContent.COMMAND_STAY.key(),
                BhContent.COMMAND_RETURN_HOME.key(), BhContent.COMMAND_SET_HOME.key(),
                BhContent.COMMAND_WANDER.key(), BhContent.COMMAND_ABILITY.key());
        ResourceKey<CommandType> command = commands.get(index % commands.size());
        data.bh_setCommand(command);
        int bond = 10 + (index * 7) % 90;
        data.bh_setBond(bond);
        data.bh_setReceivedNameTagBond(true);
        data.bh_setBondRemainder(index % 2);
        BlockPos home = helper.absolutePos(new BlockPos(1, 2, 1));
        data.bh_setHome(home);
        BlockPos wander = helper.absolutePos(new BlockPos(3, 2, 5));
        data.bh_setWanderCenter(wander);
        ResourceKey<GenderType> gender = index % 2 == 0 ? BhContent.FEMALE.key() : BhContent.MALE.key();
        data.bh_setGender(gender);
        data.bh_setBreed(breed);
        data.bh_setMixedBreed(true);
        int generation = 1 + index;
        data.bh_setGeneration(generation);
        long rescueReadyAt = 1000L + index;
        data.bh_setRescueReadyAt(rescueReadyAt);

        data.bh_getGearContainer().setItem(GearSlot.CHEST.ordinal(), new ItemStack(Items.CHEST));
        data.bh_getGearContainer().setItem(GearSlot.HOOVES.ordinal(), new ItemStack(ModItems.HORSE_HOOVES));
        data.bh_getGearContainer().setItem(GearSlot.MEDKIT.ordinal(), new ItemStack(ModItems.HORSE_MEDKIT));
        data.bh_getGearContainer().setItem(GearSlot.STABILIZER.ordinal(), new ItemStack(ModItems.HORSE_STABILIZER));
        data.bh_getChestContainer().setItem(0, new ItemStack(Items.DIAMOND, 3));
        data.bh_getChestContainer().setItem(26, new ItemStack(Items.GOLD_INGOT, 5));
        original.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(ModItems.UPGRADED_SADDLE));

        data.bh_setCartChest(new ItemStack(Items.CHEST));
        data.bh_getCartChestContainer().setItem(0, new ItemStack(Items.IRON_INGOT, 2));
        data.bh_getCartChestContainer().setItem(52, new ItemStack(Items.EMERALD, 1));
        data.bh_setCartPlough(new ItemStack(Items.IRON_HOE));

        ServerLevel level = helper.getLevel();
        CompoundTag saved = HorsePersistenceGameTest.save(original);
        AbstractHorse loaded = ModEntities.forBreed(BhBreeds.keyOf(breed)).create(level, EntitySpawnReason.COMMAND);
        helper.assertTrue(loaded != null, ctx + "failed to create a fresh horse for load");
        loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), saved));
        IHorseData loadedData = IHorseData.of(loaded);

        helper.assertTrue(owner.equals(loadedData.bh_getOwner()), ctx + "owner should survive");
        helper.assertTrue(loadedData.bh_getCommand() == command, ctx + "command should survive");
        helper.assertTrue(loadedData.bh_getBond() == bond, ctx + "bond should survive");
        helper.assertTrue(loadedData.bh_hasReceivedNameTagBond(), ctx + "received-name-tag-bond flag should survive");
        helper.assertTrue(loadedData.bh_getBondRemainder() == data.bh_getBondRemainder(),
                ctx + "bond remainder should survive");
        helper.assertTrue(home.equals(loadedData.bh_getHome()), ctx + "home should survive");
        helper.assertTrue(data.bh_getHomeDimension() != null && data.bh_getHomeDimension().equals(loadedData.bh_getHomeDimension()),
                ctx + "home dimension should survive");
        helper.assertTrue(wander.equals(loadedData.bh_getWanderCenter()), ctx + "wander center should survive");
        helper.assertTrue(loadedData.bh_getGender() == gender, ctx + "gender should survive");
        helper.assertTrue(loadedData.bh_getBreed() == breed, ctx + "breed should survive");
        helper.assertTrue(loadedData.bh_isMixedBreed(), ctx + "mixed-breed flag should survive");
        helper.assertTrue(loadedData.bh_getGeneration() == generation, ctx + "generation should survive");
        helper.assertTrue(loadedData.bh_getRescueReadyAt() == rescueReadyAt, ctx + "rescue-ready-at should survive");

        helper.assertTrue(loadedData.bh_getGearContainer().getItem(GearSlot.CHEST.ordinal()).is(Items.CHEST),
                ctx + "chest gear item should survive");
        helper.assertTrue(loadedData.bh_getGearContainer().getItem(GearSlot.HOOVES.ordinal()).is(ModItems.HORSE_HOOVES),
                ctx + "hooves gear item should survive");
        helper.assertTrue(loadedData.bh_getGearContainer().getItem(GearSlot.MEDKIT.ordinal()).is(ModItems.HORSE_MEDKIT),
                ctx + "medkit gear item should survive");
        helper.assertTrue(loadedData.bh_getGearContainer().getItem(GearSlot.STABILIZER.ordinal()).is(ModItems.HORSE_STABILIZER),
                ctx + "stabilizer gear item should survive");
        helper.assertTrue(loadedData.bh_hasGear(GearSlot.CHEST) && loadedData.bh_hasGear(GearSlot.HOOVES)
                        && loadedData.bh_hasGear(GearSlot.MEDKIT) && loadedData.bh_hasGear(GearSlot.STABILIZER),
                ctx + "gear flags should be recomputed to match the reloaded gear container");

        helper.assertTrue(loadedData.bh_getChestContainer().getItem(0).is(Items.DIAMOND)
                        && loadedData.bh_getChestContainer().getItem(0).getCount() == 3,
                ctx + "chest slot 0 should survive");
        helper.assertTrue(loadedData.bh_getChestContainer().getItem(26).is(Items.GOLD_INGOT),
                ctx + "chest last slot should survive");
        helper.assertTrue(loadedData.bh_hasUpgradedSaddle(), ctx + "upgraded saddle should survive (vanilla's own SaddleItem save)");

        helper.assertTrue(loadedData.bh_hasCartChest(), ctx + "cart chest flag should survive");
        helper.assertTrue(loadedData.bh_getCartChestContainer().getItem(0).is(Items.IRON_INGOT),
                ctx + "cart chest slot 0 should survive");
        helper.assertTrue(loadedData.bh_getCartChestContainer().getItem(52).is(Items.EMERALD),
                ctx + "cart chest last slot should survive");
        helper.assertTrue(loadedData.bh_hasCartPlough() && loadedData.bh_getCartPlough().is(Items.IRON_HOE),
                ctx + "cart plough should survive");
        boolean expectLarge = loadedData.bh_mayUseLargeCart();
        helper.assertTrue(loadedData.bh_getCartType().isLarge() == expectLarge,
                ctx + "cart type should default by class after load (wagon classes get the wagon)");
    }

    @GameTest(maxTicks = 20)
    public void transientFieldsResetOnReload(GameTestHelper helper) {
        helper.setBlock(2, 1, 2, net.minecraft.world.level.block.Blocks.STONE);
        AbstractHorse original = helper.spawn(ModEntities.CLYDESDALE_HORSE, 2, 2, 2);
        IHorseData data = IHorseData.of(original);
        data.bh_setBreed(HorseBreed.CLYDESDALE);
        data.bh_setStabilizerState(icy.betterhorses.net.HorseStabilizerState.OPEN);
        data.bh_setGaitGear(2);
        data.bh_setFreeLook(true);
        data.bh_setStompTicks(5);
        data.bh_setCombatTarget(UUID.randomUUID());
        data.bh_setSpookTicks(30);
        data.bh_setKickTicks(4);
        data.bh_setSurge(7);
        data.bh_setPerkSurge(9);
        data.bh_setPulse(11);
        data.bh_setCharge(13);
        data.bh_setCartId(UUID.randomUUID());

        ServerLevel level = helper.getLevel();
        CompoundTag saved = HorsePersistenceGameTest.save(original);
        AbstractHorse loaded = ModEntities.CLYDESDALE_HORSE.create(level, EntitySpawnReason.COMMAND);
        helper.assertTrue(loaded != null, "failed to create a fresh Clydesdale for load");
        loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), saved));
        IHorseData loadedData = IHorseData.of(loaded);

        helper.assertTrue(loadedData.bh_getStabilizerState() == icy.betterhorses.net.HorseStabilizerState.CLOSED,
                "stabilizer state is not persisted - resets to CLOSED (intentional, no BH_ key written for it)");
        helper.assertTrue(loadedData.bh_getGaitGear() == 0, "gait gear is not persisted (intentional)");
        helper.assertFalse(loadedData.bh_isFreeLook(), "free-look is not persisted (intentional, client display only)");
        helper.assertTrue(loadedData.bh_getCombatTarget() == null, "combat target is not persisted (intentional)");
        helper.succeed();
    }

    @GameTest(maxTicks = 20)
    public void homeDimensionIsRecordedWhenHomeIsSet(GameTestHelper helper) {
        helper.setBlock(2, 1, 2, net.minecraft.world.level.block.Blocks.STONE);
        AbstractHorse horse = helper.spawn(ModEntities.CLYDESDALE_HORSE, 2, 2, 2);
        IHorseData data = IHorseData.of(horse);
        data.bh_setBreed(HorseBreed.CLYDESDALE);

        data.bh_setHome(horse.blockPosition());

        helper.assertTrue(data.bh_getHomeDimension() != null,
                "bh_getHomeDimension() should record the dimension bh_setHome was called in, so "
                        + "HorseManagement.sendHome's cross-dimension check can fire for a loaded horse");
        helper.succeed();
    }
}
