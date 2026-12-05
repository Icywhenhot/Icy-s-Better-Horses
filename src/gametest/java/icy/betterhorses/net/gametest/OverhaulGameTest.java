package icy.betterhorses.net.gametest;

import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.ModEntities;
import icy.betterhorses.net.ModItems;
import icy.betterhorses.net.feature.HoofEnchants;
import icy.betterhorses.net.feature.SwimBoost;
import icy.betterhorses.net.inventory.GearSlot;
import net.minecraft.core.registries.Registries;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.Optional;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantments;

public class OverhaulGameTest {
    @GameTest
    public void horseshoeEnchantmentsReachTheHorse(GameTestHelper helper) {
        var horse = helper.spawn(ModEntities.CLYDESDALE_HORSE, 2, 2, 2);
        var data = IHorseData.of(horse);
        var enchants = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var shoes = new ItemStack(ModItems.HORSE_HOOVES);
        shoes.enchant(enchants.getOrThrow(HoofEnchants.MOMENTUM), 3);
        shoes.enchant(enchants.getOrThrow(Enchantments.FEATHER_FALLING), 4);
        data.bh_getGearContainer().setItem(GearSlot.HOOVES.ordinal(), shoes);
        helper.assertTrue(HoofEnchants.level(data, HoofEnchants.MOMENTUM) == 3, "momentum should be active");
        helper.assertTrue(Math.abs(HoofEnchants.fallScale(data) - 0.52F) < 0.0001F, "feather falling should cut fall damage");
        helper.succeed();
    }

    @GameTest
    public void medkitRequiresRegenerationPotion(GameTestHelper helper) {
        var recipe = (ShapedRecipe) helper.getLevel().getServer().getRecipeManager()
                .byKey(ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath("icys-better-horses", "horse_medkit_gear")))
                .orElseThrow().value();
        var regeneration = PotionContents.createItemStack(Items.POTION, Potions.REGENERATION);
        var water = PotionContents.createItemStack(Items.POTION, Potions.WATER);
        helper.assertTrue(recipe.getIngredients().stream().flatMap(Optional::stream).anyMatch(ingredient -> ingredient.test(regeneration)),
                "regeneration should be accepted");
        helper.assertFalse(recipe.getIngredients().stream().flatMap(Optional::stream).anyMatch(ingredient -> ingredient.test(water)),
                "water should be rejected");
        helper.succeed();
    }

    @GameTest
    public void drownedHorseKeepsItsRiderUnderwater(GameTestHelper helper) {
        var drowned = helper.spawn(ModEntities.MEDIUM_DROWNED_HORSE, 2, 2, 2);
        var zombie = helper.spawn(ModEntities.MEDIUM_ZOMBIE_HORSE, 4, 2, 2);
        helper.assertTrue(SwimBoost.sinks(drowned) && !drowned.dismountsUnderwater(), "drowned horse should ride below water");
        helper.assertFalse(SwimBoost.sinks(zombie), "ordinary zombie horse should float");
        helper.succeed();
    }

    @GameTest
    public void rejectedFireDamageDoesNotTriggerTarpanFury(GameTestHelper helper) {
        var tarpan = helper.spawn(ModEntities.TARPAN_HORSE, 2, 2, 2);
        var data = IHorseData.of(tarpan);
        tarpan.setTamed(true);
        tarpan.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40));
        helper.assertFalse(tarpan.hurtServer(helper.getLevel(), tarpan.damageSources().inFire(), 2.0F), "fire resistance should reject the hit");
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(data.bh_getSurge() == 0, "a rejected hit should leave fury inactive");
            helper.succeed();
        });
    }
}
