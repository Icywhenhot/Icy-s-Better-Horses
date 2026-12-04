package icy.betterhorses.net.anim;

public record Clip(String name, double length, Track[] tracks) {

    public static final int SCALE = 0;
    public static final int ROTATION = 1;
    public static final int POSITION = 2;

    public record Key(double time, double length, double from, double to) {}

    public record Track(String bone, Key[][][] channels) {}

    public int track(String bone) {
        for (int i = 0; i < this.tracks.length; i++) {
            if (this.tracks[i].bone().equals(bone)) {
                return i;
            }
        }
        return -1;
    }
}
