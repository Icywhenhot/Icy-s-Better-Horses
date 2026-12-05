package icy.betterhorses.net.gametest;

import icy.betterhorses.net.IHorseData;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.equine.Horse;

public class SmokeGameTest {
    @GameTest
    public void horseSpawnsWithModData(GameTestHelper helper) {
        Horse horse = helper.spawn(EntityType.HORSE, 2, 2, 2);
        helper.assertTrue(horse instanceof IHorseData, "horse should carry the mod's data");
        helper.succeed();
    }
}
