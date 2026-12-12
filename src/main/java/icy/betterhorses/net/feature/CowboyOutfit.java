package icy.betterhorses.net.feature;

import icy.betterhorses.net.BhHorseAttributes;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.ModItems;
import icy.betterhorses.net.tuning.Tune;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class CowboyOutfit implements HorseFeature {

    public static final Tune HORSE_SPEED = Tune.of("wrangler", "outfit_horse_speed", 0.1D).within(0.0D, 1.0D);

    private static final String KEY = "cowboy_outfit";

    private double applied;

    public static boolean wearing(LivingEntity rider) {
        ItemStack hat = rider.getItemBySlot(EquipmentSlot.HEAD);
        return (hat.is(ModItems.COWBOY_HAT) || hat.is(ModItems.CAPTAIN_HAT) || hat.is(ModItems.SOMBRERO))
                && rider.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.PONCHO)
                && rider.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.CHAPS)
                && rider.getItemBySlot(EquipmentSlot.FEET).is(ModItems.COWBOY_BOOTS);
    }

    @Override
    public void tick(AbstractHorse horse, IHorseData data) {
        if (horse.level().isClientSide() || horse.tickCount % 10 != 0) {
            return;
        }
        double want = horse.getControllingPassenger() instanceof Player rider && wearing(rider) ? HORSE_SPEED.get() : 0.0D;
        if (want != applied) {
            applied = want;
            BhHorseAttributes.apply(horse, Attributes.MOVEMENT_SPEED, BhHorseAttributes.Source.GEAR, KEY, want,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        }
    }

    @Override
    public void onRemoved(AbstractHorse horse, IHorseData data) {
        applied = 0.0D;
        BhHorseAttributes.clear(horse, Attributes.MOVEMENT_SPEED, BhHorseAttributes.Source.GEAR, KEY);
    }
}
