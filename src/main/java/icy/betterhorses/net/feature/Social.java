package icy.betterhorses.net.feature;

import icy.betterhorses.net.BhVoice;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class Social implements HorseFeature {

    private static final int LOOK_EVERY = 40;
    private static final int MEET_ODDS = 8;
    private static final double SEEN_RANGE = 48.0D;
    private static final int SNORT_LENGTH = 34;
    private static final int SNORT_SOUND = 7;
    private static final int BITE_EVERY = 11;

    private @Nullable Meeting meeting;
    private long meetAt = -1L;
    private long snortAt;

    public @Nullable Meeting meeting() {
        return meeting;
    }

    void join(Meeting with) {
        meeting = with;
    }

    void leave(AbstractHorse horse) {
        meeting = null;
        meetAt = horse.level().getGameTime() + 2400L + horse.getRandom().nextInt(3600);
        IHorseData.of(horse).bh_setGreeting(Greeting.NONE);
    }

    boolean ready(long now) {
        return meeting == null && meetAt >= 0L && now >= meetAt;
    }

    @Override
    public void tick(AbstractHorse horse, IHorseData data) {
        if (!(horse.level() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        if (meeting != null) {
            meeting.tick(level, horse);
            return;
        }
        if (horse.isEating() && horse.tickCount % BITE_EVERY == 0 && !data.bh_getBreed().isUndead()) {
            horse.playSound(ModSounds.HORSE_GRAZE, 0.25F, (horse.isBaby() ? 1.3F : 0.9F) + horse.getRandom().nextFloat() * 0.2F);
        }
        Greeting playing = data.bh_getGreeting();
        if (playing.clip() == Greeting.SNORT) {
            long t = now - playing.since();
            if (t == SNORT_SOUND) BhVoice.snort(horse, 0.7F);
            if (t >= SNORT_LENGTH || horse.isVehicle()) data.bh_setGreeting(Greeting.NONE);
            return;
        }
        RandomSource random = horse.getRandom();
        if (meetAt < 0L) {
            meetAt = now + 200L + random.nextInt(1200);
            snortAt = now + random.nextInt(2400);
        }
        if ((horse.tickCount + horse.getId()) % LOOK_EVERY != 0
                || now < meetAt && now < snortAt
                || !Meeting.free(horse) || !level.hasNearbyAlivePlayer(horse.getX(), horse.getY(), horse.getZ(), SEEN_RANGE)) {
            return;
        }
        if (now >= meetAt && random.nextInt(MEET_ODDS) == 0 && Meeting.seek(level, horse)) return;
        if (now >= snortAt && horse.getNavigation().isDone()) {
            snortAt = now + 1200L + random.nextInt(2400);
            data.bh_setGreeting(new Greeting(Greeting.SNORT, now, Vec3.ZERO));
        }
    }

    @Override
    public void onRemoved(AbstractHorse horse, IHorseData data) {
        if (meeting != null) meeting.end();
    }
}
