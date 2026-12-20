package icy.betterhorses.net.anim;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class BonePose {

    public static final class Bone {
        private final float[] values = {1, 1, 1, 0, 0, 0, 0, 0, 0};
        private boolean hidden;
        private int color = 0xFFFFFFFF;

        public float get(int channel, int axis) {
            return this.values[channel * 3 + axis];
        }

        void set(int channel, int axis, float value) {
            this.values[channel * 3 + axis] = value;
        }

        public boolean scaled() {
            return this.values[0] != 1 || this.values[1] != 1 || this.values[2] != 1;
        }

        public boolean moved() {
            return this.values[6] != 0 || this.values[7] != 0 || this.values[8] != 0;
        }

        public boolean hidden() {
            return this.hidden;
        }

        public void hide() {
            this.hidden = true;
        }

        public int color() {
            return this.color;
        }
    }

    private final Map<String, Bone> bones = new HashMap<>();

    public BonePose(Iterable<String> names) {
        for (String name : names) {
            this.bones.put(name, new Bone());
        }
    }

    public @Nullable Bone bone(String name) {
        return this.bones.get(name);
    }

    public void hide(String name) {
        Bone bone = this.bones.get(name);
        if (bone != null) {
            bone.hide();
        }
    }

    public void tint(String name, int color) {
        Bone bone = this.bones.get(name);
        if (bone != null) {
            bone.color = color;
        }
    }
}
