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

    public String pack() {
        return clip < 0 ? "" : clip + " " + since + " " + spot.x + " " + spot.y + " " + spot.z;
    }

    public static Greeting unpack(String packed) {
        if (packed.isEmpty()) return NONE;
        String[] bits = packed.split(" ");
        return new Greeting(Integer.parseInt(bits[0]), Long.parseLong(bits[1]),
                new Vec3(Double.parseDouble(bits[2]), Double.parseDouble(bits[3]), Double.parseDouble(bits[4])));
    }
}
