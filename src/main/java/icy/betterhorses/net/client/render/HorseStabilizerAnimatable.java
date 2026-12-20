package icy.betterhorses.net.client.render;

import icy.betterhorses.net.client.BhClientCaches;

import icy.betterhorses.net.HorseStabilizerState;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import icy.betterhorses.net.anim.BonePose;
import icy.betterhorses.net.anim.Clip;
import icy.betterhorses.net.anim.ClipPlayer;
import icy.betterhorses.net.anim.Sequence;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.function.Function;

public final class HorseStabilizerAnimatable {
    private static final Sequence DEPLOY_AND_GLIDE = Sequence.of("animation", Sequence.Loop.ONCE)
            .then("wingflap", Sequence.Loop.LOOP);
    private static final Sequence GLIDE_LOOP = Sequence.loop("wingflap");
    private static final Map<AbstractHorse, HorseStabilizerAnimatable> INSTANCES = new WeakHashMap<>();

    private static final Map<Integer, HorseStabilizerAnimatable> BY_ID = new HashMap<>();

    private final ClipPlayer player = new ClipPlayer();

    private @Nullable AbstractHorse horse;
    private HorseStabilizerState state = HorseStabilizerState.CLOSED;
    private boolean active;
    private boolean deploySequenceRequested;

    public static HorseStabilizerAnimatable get(AbstractHorse horse) {
        return INSTANCES.computeIfAbsent(horse, ignored -> new HorseStabilizerAnimatable());
    }

    public static @Nullable HorseStabilizerAnimatable getById(int entityId) {
        return BY_ID.get(entityId);
    }

    public static void remove(AbstractHorse horse) {
        HorseStabilizerAnimatable value = INSTANCES.remove(horse);
        if (value != null) {
            BY_ID.remove(horse.getId(), value);
            value.horse = null;
        }
    }

    public static void reset() {
        INSTANCES.clear();
        BY_ID.clear();
    }

    public void syncFromHorse(AbstractHorse horse, HorseStabilizerState state) {
        this.horse = horse;
        BY_ID.put(horse.getId(), this);

        boolean nextActive = state != HorseStabilizerState.CLOSED;
        if (nextActive && !this.active) {
            this.deploySequenceRequested = true;
            this.player.reset();
        } else if (!nextActive && this.active) {
            this.deploySequenceRequested = false;
            this.player.reset();
        }

        this.active = nextActive;
        this.state = state;
    }

    public boolean isActive() {
        return this.active;
    }

    public HorseStabilizerState getState() {
        return this.state;
    }

    public void animate(double age, float partialTick, boolean frozen, Function<String, Clip> clips, BonePose pose) {
        this.player.process(age, partialTick, frozen, clips, this::decide);
        this.player.pose(pose);
    }

    private boolean decide(ClipPlayer player) {
        if (!this.active) {
            return false;
        }

        if (this.deploySequenceRequested) {
            this.deploySequenceRequested = false;
            return player.play(DEPLOY_AND_GLIDE);
        }

        if (!Objects.equals(player.current(), DEPLOY_AND_GLIDE) && !Objects.equals(player.current(), GLIDE_LOOP)) {
            return player.play(GLIDE_LOOP);
        }

        return true;
    }

    static {
        BhClientCaches.register(HorseStabilizerAnimatable::reset);
    }
}
