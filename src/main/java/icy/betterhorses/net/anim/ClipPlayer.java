package icy.betterhorses.net.anim;

import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

public final class ClipPlayer {

    private static final double IDLE = -1;
    private static final double FINISHED = -2;
    private static final int NO_KEYS = -2;
    private static final int BEFORE_FIRST = -1;
    private static final float[] REST = {1, 0, 0};

    @FunctionalInterface
    public interface Rule {
        boolean decide(ClipPlayer player);
    }

    private int transitionTicks;
    private double speed = 1;
    private boolean playing;
    private @Nullable Sequence sequence;
    private @Nullable Timeline timeline;
    private @Nullable Point from;
    private @Nullable Point point;
    private double time = IDLE;
    private double lastAge;

    public @Nullable Sequence current() {
        return this.sequence;
    }

    public void speed(double speed) {
        this.speed = speed;
    }

    public void transitionTicks(int ticks) {
        this.transitionTicks = ticks;
    }

    public boolean play(Sequence next) {
        if (next.steps().isEmpty() || next.equals(this.sequence)) {
            return true;
        }
        this.sequence = next;
        this.from = this.time > 0 ? this.point : null;
        this.point = null;
        return true;
    }

    public void reset() {
        this.playing = false;
        this.from = null;
        this.point = null;
        this.timeline = null;
        this.sequence = null;
        this.time = 0;
    }

    public void process(double age, float partialTick, boolean frozen, Function<String, Clip> clips, Rule rule) {
        boolean wasStopped = !this.playing;
        Sequence before = this.sequence;
        double beforeTime = this.time;
        double delta = partialTick == 1 ? 0 : (steady(age, this.lastAge) - this.lastAge) / 20f * this.speed;

        this.time = this.timeline == null ? IDLE : this.time < 0 ? this.time : Mth.clamp(this.time + delta, 0, this.timeline.total());
        if (partialTick != 1 || frozen) {
            this.lastAge = age;
        }

        this.playing = rule.decide(this);

        if (this.playing) {
            if (this.point == null || !Objects.equals(before, this.sequence)) {
                start(clips);
            } else if (this.time >= 0 || (delta < 0) == (this.time == FINISHED)) {
                advance(beforeTime, delta);
            }
        } else if (!wasStopped) {
            if (this.time >= 0) {
                this.time = this.timeline == null ? IDLE : this.timeline.lastEnd();
            }
        } else if (this.point != null && this.timeline != null && (this.time >= 0 || (delta < 0) == (this.time == FINISHED))) {
            advance(beforeTime, delta);
        }
    }

    public void pose(BonePose pose) {
        if (this.point == null || this.timeline == null || this.time < 0) {
            return;
        }
        double transition = this.timeline.transitionTime(this.time);
        int ticks = this.timeline.transitionLength();
        Clip.Track[] tracks = this.point.clip().tracks();
        Set<String> touched = transition >= 0 ? new HashSet<>() : null;

        for (int i = 0; i < tracks.length; i++) {
            BonePose.Bone bone = pose.bone(tracks[i].bone());
            if (bone == null) {
                continue;
            }
            if (touched != null) {
                touched.add(tracks[i].bone());
            }
            for (int channel = 0; channel < 3; channel++) {
                for (int axis = 0; axis < 3; axis++) {
                    bone.set(channel, axis, value(this.point, this.from, i, channel, axis, transition, ticks));
                }
            }
        }

        if (this.from != null && touched != null) {
            Clip.Track[] old = this.from.clip().tracks();
            for (int i = 0; i < old.length; i++) {
                if (touched.contains(old[i].bone())) {
                    continue;
                }
                BonePose.Bone bone = pose.bone(old[i].bone());
                if (bone == null) {
                    continue;
                }
                for (int channel = 0; channel < 3; channel++) {
                    for (int axis = 0; axis < 3; axis++) {
                        bone.set(channel, axis, value(this.from, null, i, channel, axis, transition, ticks));
                    }
                }
            }
        }
    }

    private void start(Function<String, Clip> clips) {
        if (this.sequence == null) {
            return;
        }
        this.timeline = Timeline.create(this.sequence, clips, this.transitionTicks);
        if (this.timeline == null) {
            return;
        }
        this.time = 0;
        this.point = this.timeline.point(this.time, this.point);
    }

    private void advance(double beforeTime, double advanced) {
        if (advanced == 0 || this.point == null || this.timeline == null) {
            return;
        }
        boolean backwards = advanced < 0;
        if (this.time < 0 && backwards == (this.time == FINISHED)) {
            this.time = backwards ? this.timeline.total() : 0;
        }

        int previousStage = this.timeline.animationStage(beforeTime);
        int stage = this.timeline.animationStage(this.time);
        if (this.from != null && previousStage != stage) {
            this.from = null;
        }

        if (previousStage != stage || this.time >= this.timeline.stages()[stage].end()) {
            if (!backwards && keepPlaying(this.point.loop(), this.timeline.stages()[previousStage])) {
                this.point = this.timeline.point(this.time, this.point);
                this.from = null;
                return;
            } else if (beforeTime < this.timeline.stages()[stage].end() && this.time < this.timeline.lastEnd()) {
                this.from = beforeTime < this.time ? this.point : this.timeline.point(this.timeline.stages()[stage].end(), null);
            }
        }

        this.point = this.timeline.point(this.time, this.point);
        if (advanced > 0 ? this.time >= this.timeline.total() : this.time == 0) {
            this.time = backwards ? IDLE : FINISHED;
        }
    }

    private boolean keepPlaying(Sequence.Loop loop, Stage stage) {
        return switch (loop) {
            case ONCE -> false;
            case HOLD -> {
                this.time = stage.end();
                yield true;
            }
            case LOOP -> {
                this.time = stage.start() + (this.time - stage.end());
                yield true;
            }
        };
    }

    private static double steady(double current, double compareTo) {
        if (current > compareTo) {
            return current;
        }
        if (current < compareTo - 1) {
            return compareTo;
        }
        return (int) compareTo + (current - (int) current);
    }

    private static float value(Point point, @Nullable Point previous, int track, int channel, int axis, double transition, int ticks) {
        if (transition >= 0) {
            return previous != null
                    ? blend(point, previous, track, channel, axis, transition, ticks)
                    : settle(point, track, channel, axis, transition, ticks);
        }
        Clip.Key[] keys = point.clip().tracks()[track].channels()[channel][axis];
        int index = point.indices()[track][channel][axis];
        if (keys.length == 0 || index == NO_KEYS) {
            return REST[channel];
        }
        Clip.Key start = keys[Mth.clamp(index, 0, keys.length - 1)];
        Clip.Key end = keys[Mth.clamp(index + 1, 0, keys.length - 1)];
        double delta = end.length() == 0 ? 0 : (point.time() - start.time()) / end.length();
        return (float) lerp(delta, start.to(), end.to());
    }

    private static float blend(Point point, Point previous, int track, int channel, int axis, double transition, int ticks) {
        Clip.Key[] keys = point.clip().tracks()[track].channels()[channel][axis];
        int index = point.indices()[track][channel][axis];
        if (keys.length == 0 || index == NO_KEYS) {
            return REST[channel];
        }
        Clip.Key target = keys[Mth.clamp(index, 0, keys.length - 1)];
        int old = previous.clip().track(point.clip().tracks()[track].bone());
        double start = old < 0 ? REST[channel] : wrap(value(previous, null, old, channel, axis, -1, ticks), channel);
        double delta = ticks == 0 ? 1 : Math.min(1, transition / ((float) ticks / 20d));
        return (float) lerp(delta, start, target.from());
    }

    private static float settle(Point point, int track, int channel, int axis, double transition, int ticks) {
        double delta = Math.min(1, transition / ((double) ticks / 20d));
        double start = wrap(value(point, null, track, channel, axis, -1, 0), channel);
        return (float) lerp(delta, start, REST[channel]);
    }

    private static double lerp(double delta, double from, double to) {
        return delta >= 1 ? to : Mth.lerp(delta, from, to);
    }

    private static double wrap(double value, int channel) {
        if (channel != Clip.ROTATION) {
            return value;
        }
        return Mth.wrapDegrees(value * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
    }

    private record Stage(double start, double end, boolean transition, Clip clip, Sequence.@Nullable Loop loop) {}

    private record Timeline(Stage[] stages) {

        static @Nullable Timeline create(Sequence sequence, Function<String, Clip> clips, int ticks) {
            List<Stage> stages = new ArrayList<>();
            double transition = ticks / 20f;
            double now = 0;
            for (Sequence.Step step : sequence.steps()) {
                Clip clip = clips.apply(step.clip());
                if (clip == null) {
                    continue;
                }
                if (transition > 0) {
                    stages.add(new Stage(now, now + transition, true, clip, null));
                    now += transition;
                }
                stages.add(new Stage(now, now + clip.length(), false, clip, step.loop()));
                now += clip.length();
            }
            if (stages.isEmpty()) {
                return null;
            }
            if (transition > 0) {
                stages.add(new Stage(now, now + transition, true, stages.get(stages.size() - 1).clip(), null));
            }
            return new Timeline(stages.toArray(new Stage[0]));
        }

        double lastEnd() {
            Stage last = this.stages[this.stages.length - 1];
            return last.transition() ? last.start() : last.end();
        }

        double total() {
            return this.stages[this.stages.length - 1].end();
        }

        int index(double time) {
            for (int i = 0; i < this.stages.length; i++) {
                if (time < this.stages[i].end()) {
                    return i;
                }
            }
            return this.stages.length - 1;
        }

        int transitionLength() {
            return this.stages[0].transition() ? Mth.ceil(this.stages[0].end() * 20) : 0;
        }

        double transitionTime(double time) {
            Stage stage = this.stages[index(time)];
            return stage.transition() ? time - stage.start() : -1;
        }

        int animationStage(double time) {
            int index = index(time);
            if (!this.stages[index].transition()) {
                return index;
            }
            return index >= this.stages.length - 1 ? index - 1 : index + 1;
        }

        Point point(double time, @Nullable Point existing) {
            int index = index(time);
            double offset = transitionLength() / 20d;
            Stage stage = this.stages[index];
            double at = time - stage.start();
            if (stage.transition()) {
                boolean resetting = index >= this.stages.length - 1;
                stage = this.stages[resetting ? index - 1 : index + 1];
                at = resetting ? stage.end() : stage.start() - offset;
            }
            double existingTime = existing == null ? 0 : stage.start() + existing.time();
            if (existing == null || existing.clip() != stage.clip() || total() - existingTime < existingTime) {
                return Point.of(stage.clip(), stage.loop(), at);
            }
            return existing.next(at);
        }
    }

    private record Point(Clip clip, Sequence.Loop loop, double time, int[][][] indices) {

        static Point of(Clip clip, Sequence.Loop loop, double time) {
            time = Mth.clamp(time, 0, clip.length());
            int[][][] indices = new int[clip.tracks().length][3][3];
            for (int i = 0; i < indices.length; i++) {
                seek(clip.tracks()[i], indices[i], time, false);
            }
            return new Point(clip, loop, time, indices);
        }

        Point next(double time) {
            if (Math.abs(time - this.time) < Mth.EPSILON) {
                return this;
            }
            time = Mth.clamp(time, 0, this.clip.length());
            Point next = new Point(this.clip, this.loop, time, this.indices);
            boolean backwards = time < this.time;
            for (int i = 0; i < this.indices.length; i++) {
                seek(this.clip.tracks()[i], this.indices[i], time, backwards);
            }
            return next;
        }

        private static void seek(Clip.Track track, int[][] indices, double time, boolean backwards) {
            for (int channel = 0; channel < 3; channel++) {
                for (int axis = 0; axis < 3; axis++) {
                    Clip.Key[] keys = track.channels()[channel][axis];
                    indices[channel][axis] = backwards
                            ? seekBack(keys, time, indices[channel][axis])
                            : seekForward(keys, time, indices[channel][axis]);
                }
            }
        }

        private static int seekForward(Clip.Key[] keys, double time, int from) {
            if (keys.length == 0) {
                return NO_KEYS;
            }
            if (keys[0].time() > time) {
                return BEFORE_FIRST;
            }
            for (int i = Math.max(0, from); i < keys.length; i++) {
                if (i + 1 < keys.length && keys[i + 1].time() >= time) {
                    return i;
                }
            }
            return keys.length - 1;
        }

        private static int seekBack(Clip.Key[] keys, double time, int from) {
            if (keys.length == 0) {
                return NO_KEYS;
            }
            for (int i = Math.min(from, keys.length - 1); i >= 0; i--) {
                if (i - 1 >= 0 && keys[i - 1].time() <= time) {
                    return i - 1;
                }
            }
            return BEFORE_FIRST;
        }
    }
}
