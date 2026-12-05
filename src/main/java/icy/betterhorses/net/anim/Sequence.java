package icy.betterhorses.net.anim;

import java.util.ArrayList;
import java.util.List;

public record Sequence(List<Step> steps) {

    public enum Loop {
        ONCE, HOLD, LOOP
    }

    public record Step(String clip, Loop loop) {}

    public static Sequence of(String clip, Loop loop) {
        return new Sequence(List.of(new Step(clip, loop)));
    }

    public static Sequence loop(String clip) {
        return of(clip, Loop.LOOP);
    }

    public static Sequence hold(String clip) {
        return of(clip, Loop.HOLD);
    }

    public Sequence then(String clip, Loop loop) {
        List<Step> next = new ArrayList<>(this.steps);
        next.add(new Step(clip, loop));
        return new Sequence(List.copyOf(next));
    }
}
