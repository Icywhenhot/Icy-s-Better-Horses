package icy.betterhorses.net;

import icy.betterhorses.net.entity.Bandit;
import io.redspace.irons_artifice.entity.ai.RangedGunAttackGoal;
import io.redspace.irons_artifice.item.FireDelayState;
import io.redspace.irons_artifice.item.GunItem;
import io.redspace.irons_artifice.item.GunplayManager;
import io.redspace.irons_artifice.registry.IronsArtificeItems;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

public final class BhGuns {

    private static final boolean REVOLVERS = ModList.get().isLoaded("irons_artifice");
    private static final boolean MUSKETS = ModList.get().isLoaded("musketmod");

    private BhGuns() {}

    public static ItemStack sidearm() {
        if (REVOLVERS) {
            return Revolver.fresh();
        }
        return MUSKETS ? Musket.fresh() : new ItemStack(Items.CROSSBOW);
    }

    public static boolean isGun(ItemStack stack) {
        return REVOLVERS && Revolver.is(stack) || MUSKETS && Musket.is(stack);
    }

    public static boolean isWeapon(ItemStack stack) {
        return stack.is(Items.CROSSBOW) || isGun(stack);
    }

    public static boolean reloading(LivingEntity who) {
        return who.isUsingItem() || REVOLVERS && Revolver.reloading(who.getMainHandItem());
    }

    public static boolean ready(LivingEntity who) {
        ItemStack stack = who.getMainHandItem();
        if (REVOLVERS && Revolver.is(stack)) {
            return Revolver.ready(who, stack);
        }
        return !MUSKETS || !Musket.is(stack) || Musket.ready(who, stack);
    }

    public static void fire(LivingEntity who, LivingEntity target) {
        ItemStack stack = who.getMainHandItem();
        if (REVOLVERS && Revolver.is(stack)) {
            Revolver.fire(who, target);
        } else if (MUSKETS && Musket.is(stack)) {
            Musket.fire(who, target, stack);
        }
    }

    public static void trainOnFoot(Bandit bandit) {
        if (REVOLVERS) {
            bandit.goalSelector.addGoal(3, Revolver.footwork(bandit));
        }
    }

    private static final class Revolver {
        static ItemStack fresh() {
            return new ItemStack(IronsArtificeItems.BLACKPOWDER_REVOLVER.get());
        }

        static boolean is(ItemStack stack) {
            return stack.getItem() instanceof GunItem;
        }

        static boolean reloading(ItemStack stack) {
            return GunItem.isReloading(stack);
        }

        static boolean ready(LivingEntity who, ItemStack stack) {
            if (GunItem.isReloading(stack)) {
                return false;
            }
            if (GunItem.getMagazine(stack).isEmpty()) {
                GunplayManager.attemptStartReload(who, stack);
                return false;
            }
            return !FireDelayState.isActive(who, stack);
        }

        static void fire(LivingEntity who, LivingEntity target) {
            Vec3 aim = target.getEyePosition().subtract(who.getEyePosition());
            GunplayManager.tryFire(who, aim.normalize());
        }

        static Goal footwork(Bandit bandit) {
            return new RangedGunAttackGoal<>(bandit);
        }
    }

    private static final class Musket {
        private static final float SPREAD = 2.0F;

        static ItemStack fresh() {
            return new ItemStack(ewewukek.musketmod.Items.MUSKET);
        }

        static boolean is(ItemStack stack) {
            return stack.getItem() instanceof ewewukek.musketmod.GunItem;
        }

        static boolean ready(LivingEntity who, ItemStack stack) {
            if (!ewewukek.musketmod.GunItem.canUse(who)) {
                return false;
            }
            if (ewewukek.musketmod.GunItem.isLoaded(stack)) {
                if (who.isUsingItem()) {
                    who.releaseUsingItem();
                }
                return true;
            }
            ewewukek.musketmod.GunItem.mobReload(who, InteractionHand.MAIN_HAND);
            return false;
        }

        static void fire(LivingEntity who, LivingEntity target, ItemStack stack) {
            ewewukek.musketmod.GunItem gun = (ewewukek.musketmod.GunItem) stack.getItem();
            Vec3 aim = ewewukek.musketmod.GunItem.addUniformSpread(gun.aimAt(who, target), who.getRandom(), SPREAD);
            gun.mobUse(who, InteractionHand.MAIN_HAND, aim);
        }
    }
}
