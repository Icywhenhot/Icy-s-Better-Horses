package icy.betterhorses.net.feature;

import icy.betterhorses.net.BhHorseTraits;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.tuning.BondRules;
import icy.betterhorses.net.tuning.Tuning;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class Bonding implements HorseFeature {

    private static final double MAX_STEP = 4.0D;
    private static final int FULL_JUMP = 90;
    private static final double BIG_JUMP_RISE = 2.0D;
    private static final int JUMP_TIMEOUT = 60;
    public static final int SAVE_WINDOW = 100;
    private static final TagKey<Item> SNACKS = TagKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "horse_snacks"));
    private static final Item[] TREATS = {Items.WHEAT, Items.SUGAR, Items.APPLE, Items.GOLDEN_CARROT};

    private double ridden;
    private double lastx = Double.NaN;
    private double lasty;
    private double lastz;
    private long day = -1;
    private int jumps;
    private int jumpBond;
    private int kills;
    private int saves;
    private double jumpFrom = Double.NaN;
    private double jumpPeak;
    private int jumpTicks;
    private @Nullable Identifier treat;
    private boolean treatKnown;
    private long treatReadyAt;
    private long gappleReadyAt;

    @Override
    public void tick(AbstractHorse horse, IHorseData data) {
        if (horse.level().isClientSide()) {
            return;
        }
        if (data.bh_getBreed().isZombie()) {
            treat = BuiltInRegistries.ITEM.getKey(Items.ROTTEN_FLESH);
            treatKnown = true;
            if (!treat.toString().equals(data.bh_getShownTreat())) {
                data.bh_showTreat(treat.toString());
            }
        }
        double x = horse.getX();
        double y = horse.getY();
        double z = horse.getZ();
        double step = Double.isNaN(lastx) ? 0.0D
                : Math.sqrt((x - lastx) * (x - lastx) + (y - lasty) * (y - lasty) + (z - lastz) * (z - lastz));
        lastx = x;
        lasty = y;
        lastz = z;

        UUID owner = data.bh_getOwner();
        if (owner != null && step <= MAX_STEP && !horse.isInWater() && !horse.isPassenger()
                && horse.getPassengers().stream().anyMatch(p -> owner.equals(p.getUUID()))) {
            ridden += step;
            BondRules rules = Tuning.bond();
            if (ridden >= rules.rideBlocks()) {
                ridden = Math.min(ridden - rules.rideBlocks(), rules.rideBlocks());
                BhHorseTraits.grantBond(data, rules.rideBond());
            }
        }

        if (!(horse.getControllingPassenger() instanceof ServerPlayer rider)
                || !rider.getUUID().equals(data.bh_getOwner())) {
            jumpFrom = Double.NaN;
            return;
        }

        if (!Double.isNaN(jumpFrom)) {
            jumpPeak = Math.max(jumpPeak, horse.getY());
            jumpTicks++;
            if (jumpTicks > 3 && horse.onGround()) {
                if (jumpPeak - jumpFrom >= BIG_JUMP_RISE) {
                    bigJump(horse, data);
                }
                jumpFrom = Double.NaN;
            } else if (jumpTicks > JUMP_TIMEOUT) {
                jumpFrom = Double.NaN;
            }
        }
    }

    public void startJump(AbstractHorse horse, int power) {
        if (power < FULL_JUMP) {
            return;
        }
        jumpFrom = horse.getY();
        jumpPeak = jumpFrom;
        jumpTicks = 0;
    }

    private void bigJump(AbstractHorse horse, IHorseData data) {
        rollDay(horse);
        BondRules rules = Tuning.bond();
        if (jumpBond >= rules.jumpDailyCap()) {
            return;
        }
        jumps++;
        if (jumps >= rules.jumpsPerBond()) {
            jumps = 0;
            jumpBond++;
            BhHorseTraits.grantBond(data, 1);
        }
    }

    public void mountedKill(AbstractHorse horse, IHorseData data) {
        rollDay(horse);
        if (kills < Tuning.bond().killDailyCap()) {
            kills++;
            BhHorseTraits.grantBond(data, Tuning.bond().killBond());
        }
    }

    public void saved(AbstractHorse horse, IHorseData data) {
        rollDay(horse);
        if (saves < Tuning.bond().saveDailyCap()) {
            saves++;
            BhHorseTraits.grantBond(data, Tuning.bond().saveBond());
        }
    }

    public static void hitByOwner(IHorseData data) {
        data.bh_setBond(data.bh_getBond() - Tuning.bond().hitLoss());
    }

    public static int foalBond(IHorseData a, IHorseData b) {
        return Math.min(Tuning.bond().foalCap(), (a.bh_getBond() + b.bh_getBond()) / 2);
    }

    private void rollDay(AbstractHorse horse) {
        long today = horse.level().getOverworldClockTime() / 24000L;
        if (today != day) {
            day = today;
            jumps = 0;
            jumpBond = 0;
            kills = 0;
            saves = 0;
        }
    }

    public boolean isTreat(AbstractHorse horse, ItemStack stack) {
        return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(treat(horse));
    }

    public void fedTreat(AbstractHorse horse, IHorseData data) {
        if (!treatKnown) {
            treatKnown = true;
            data.bh_showTreat(treat.toString());
        }
        long now = horse.level().getGameTime();
        if (now >= treatReadyAt) {
            treatReadyAt = now + Tuning.bond().treatCooldown();
            BhHorseTraits.grantBond(data, Tuning.bond().treatBond());
        }
    }

    public void fedGapple(AbstractHorse horse, IHorseData data) {
        long now = horse.level().getGameTime();
        if (now >= gappleReadyAt) {
            gappleReadyAt = now + Tuning.bond().gappleCooldown();
            BhHorseTraits.grantBond(data, Tuning.bond().gappleBond());
        }
    }

    private Identifier treat(AbstractHorse horse) {
        if (IHorseData.of(horse).bh_getBreed().isZombie()) {
            treat = BuiltInRegistries.ITEM.getKey(Items.ROTTEN_FLESH);
            return treat;
        }
        if (treat == null) {
            List<Item> pool = new ArrayList<>(List.of(TREATS));
            BuiltInRegistries.ITEM.get(SNACKS).ifPresent(set -> set.stream().map(Holder::value).forEach(pool::add));
            treat = BuiltInRegistries.ITEM.getKey(pool.get(horse.getRandom().nextInt(pool.size())));
        }
        return treat;
    }

    public void read(IHorseData data, CompoundTag tag) {
        ridden = tag.getDoubleOr("Ridden", 0.0D);
        day = tag.contains("Day") ? tag.getLongOr("Day", 0L) : -1;
        jumps = tag.getIntOr("Jumps", 0);
        jumpBond = tag.getIntOr("JumpBond", 0);
        kills = tag.getIntOr("Kills", 0);
        saves = tag.getIntOr("Saves", 0);
        treat = tag.contains("Treat") ? Identifier.tryParse(tag.getStringOr("Treat", "")) : null;
        treatKnown = treat != null && tag.getBooleanOr("TreatKnown", false);
        if (data.bh_getBreed().isZombie()) {
            treat = BuiltInRegistries.ITEM.getKey(Items.ROTTEN_FLESH);
            treatKnown = true;
        }
        treatReadyAt = tag.getLongOr("TreatReadyAt", 0L);
        gappleReadyAt = tag.getLongOr("GappleReadyAt", 0L);
        data.bh_showTreat(treatKnown ? treat.toString() : "");
    }

    public CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("Ridden", ridden);
        tag.putLong("Day", day);
        tag.putInt("Jumps", jumps);
        tag.putInt("JumpBond", jumpBond);
        tag.putInt("Kills", kills);
        tag.putInt("Saves", saves);
        if (treat != null) {
            tag.putString("Treat", treat.toString());
            tag.putBoolean("TreatKnown", treatKnown);
        }
        tag.putLong("TreatReadyAt", treatReadyAt);
        tag.putLong("GappleReadyAt", gappleReadyAt);
        return tag;
    }
}
