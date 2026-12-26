package icy.betterhorses.net.feature;

import net.minecraft.world.phys.Vec3;

public record Greeting(int clip, long since, Vec3 spot) {

    public static final int GREET = 0;
    public static final int STOMP = 1;
    public static final int STARTLE = 2;
    public static final int SNORT = 3;

    public static final Greeting NONE = new Greeting(-1, 0L, Vec3.ZERO);

    public boolean touching() {
        return clip >= GREET && clip <= STARTLE;
    }
}
