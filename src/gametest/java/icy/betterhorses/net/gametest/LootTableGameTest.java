package icy.betterhorses.net.gametest;

import icy.betterhorses.net.registry.BhBreeds;
import icy.betterhorses.net.HorseBreed;
import icy.betterhorses.net.ModEntities;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public class LootTableGameTest implements FabricGameTest {

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 20)
    public void everyBreedHasANonEmptyDefaultLootTable(GameTestHelper helper) {
        var lootData = helper.getLevel().getServer().reloadableRegistries();
        for (HorseBreed breed : HorseBreed.values()) {
            if (!breed.isRealBreed()) continue;
            EntityType<?> type = ModEntities.forBreed(BhBreeds.keyOf(breed));
            net.minecraft.world.entity.Entity made = type.create(helper.getLevel());
            ResourceKey<LootTable> id = made instanceof net.minecraft.world.entity.LivingEntity living
                    ? living.getLootTable() : type.getDefaultLootTable();
            LootTable table = lootData.getLootTable(id);
            helper.assertTrue(table != LootTable.EMPTY,
                    "expected " + breed + " (" + id + ") to have a loot table, got the empty one");
        }
        helper.succeed();
    }
}
