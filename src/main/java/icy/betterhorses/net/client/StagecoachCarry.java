package icy.betterhorses.net.client;

import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.entity.Stagecoach;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

public final class StagecoachCarry {

    private static final double SEARCH = 12.0D;
    private static final Map<Integer, double[]> LAST = new HashMap<>();

    private StagecoachCarry() {
    }

    public static void tick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) {
            LAST.clear();
            return;
        }
        Map<Integer, double[]> seen = new HashMap<>();
        for (HorseCartEntity cart : minecraft.level.getEntitiesOfClass(HorseCartEntity.class,
                player.getBoundingBox().inflate(SEARCH), cart -> cart.type().isCoach())) {
            double[] now = {cart.getX(), cart.getY(), cart.getZ(), cart.getYRot()};
            double[] before = LAST.get(cart.getId());
            seen.put(cart.getId(), now);
            if (before == null || player.isPassenger() || player.isSleeping()) {
                continue;
            }
            Vec3 feet = player.position();
            if (!Stagecoach.standingOnFloor(feet, before[0], before[1], before[2], (float) before[3])) {
                continue;
            }
            double turn = Mth.wrapDegrees(now[3] - before[3]);
            double rad = Math.toRadians(turn);
            double rx = feet.x - before[0];
            double rz = feet.z - before[2];
            double nx = now[0] + rx * Math.cos(rad) - rz * Math.sin(rad);
            double nz = now[2] + rx * Math.sin(rad) + rz * Math.cos(rad);
            player.setPos(nx, feet.y + (now[1] - before[1]), nz);
            player.setYRot(player.getYRot() + (float) turn);
            player.setYHeadRot(player.getYHeadRot() + (float) turn);
            break;
        }
        LAST.clear();
        LAST.putAll(seen);
    }
}
