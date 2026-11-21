package icy.betterhorses.net.goal;

import icy.betterhorses.net.BhAbility;
import icy.betterhorses.net.feature.breed.WildTraits;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

public final class WildWaryGoal extends AvoidEntityGoal<Player> {

    private final AbstractHorse horse;
    private final Predicate<LivingEntity> scary;

    private WildWaryGoal(AbstractHorse horse, float radius, double walk, double run, boolean armed) {
        super(horse, Player.class, radius, walk, run, e -> false);
        this.horse = horse;
        this.scary = e -> EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(e) && (armed ? armed(e) : !e.isShiftKeyDown());
    }

    public static WildWaryGoal wary(AbstractHorse horse) {
        return new WildWaryGoal(horse, WildTraits.WARY_RADIUS.f(), 1.0D, 1.3D, false);
    }

    public static WildWaryGoal armed(AbstractHorse horse) {
        return new WildWaryGoal(horse, WildTraits.WEAPON_RADIUS.f(), 1.5D, 1.9D, true);
    }

    private static boolean armed(LivingEntity e) {
        ItemStack held = e.getMainHandItem();
        return held.is(ItemTags.SWORDS) || held.is(ItemTags.AXES) || held.getItem() instanceof BowItem
                || held.getItem() instanceof CrossbowItem || held.getItem() instanceof TridentItem;
    }

    @Override
    public boolean canUse() {
        if (horse.isTamed() || horse.isVehicle() || horse.isLeashed() || !WildTraits.wild(horse)
                || !BhAbility.WILD_SKITTISH.on()) {
            return false;
        }
        toAvoid = null;
        double best = maxDist * maxDist;
        for (Player p : horse.level().getEntitiesOfClass(Player.class, horse.getBoundingBox().inflate(maxDist, 3.0D, maxDist), scary)) {
            double d = horse.distanceToSqr(p);
            if (d <= best && horse.hasLineOfSight(p)) {
                best = d;
                toAvoid = p;
            }
        }
        if (toAvoid == null) {
            return false;
        }
        Vec3 away = DefaultRandomPos.getPosAway(horse, 16, 7, toAvoid.position());
        if (away == null || toAvoid.distanceToSqr(away.x, away.y, away.z) < toAvoid.distanceToSqr(horse)) {
            return false;
        }
        path = pathNav.createPath(away.x, away.y, away.z, 0);
        return path != null;
    }
}
