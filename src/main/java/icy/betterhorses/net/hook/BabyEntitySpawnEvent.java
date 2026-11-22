package icy.betterhorses.net.hook;

import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.Nullable;

public class BabyEntitySpawnEvent {

    private final Mob parentA;
    private final Mob parentB;
    private final @Nullable AgeableMob child;

    public BabyEntitySpawnEvent(Mob parentA, Mob parentB, @Nullable AgeableMob child) {
        this.parentA = parentA;
        this.parentB = parentB;
        this.child = child;
    }

    public Mob getParentA() {
        return parentA;
    }

    public Mob getParentB() {
        return parentB;
    }

    public @Nullable AgeableMob getChild() {
        return child;
    }

    public boolean isCanceled() {
        return false;
    }
}
