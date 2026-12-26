package icy.betterhorses.net.client.render;

import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Vector3f;

final class BhJumpRig {

    static final int X = 0;
    static final int Y = 1;
    static final int Z = 2;
    static final int XROT = 3;
    static final int YROT = 4;
    static final int ZROT = 5;

    private final float scale;
    private final float hipY;
    private final float hipZ;
    private final float[] rest = new float[BhJumpClips.POSE_SIZE];
    private final float[] pivotY = new float[4];
    private final float[] pivotZ = new float[4];

    final float[] out = new float[BhJumpClips.POSE_SIZE];

    private static final float NECK_SHARE = 0.6F;
    private static final float HEAD_SHARE = 0.4F;
    private static final float MAX_TURN = 1.15F;
    private static final float MAX_NECK = 0.75F;
    private static final float MAX_HEAD = 0.6F;

    private final Vector3f muzzle;
    private final Matrix3f neckRot = new Matrix3f();
    private final Matrix3f headRot = new Matrix3f();
    private final Matrix3f solver = new Matrix3f();
    private final Vector3f at = new Vector3f();
    private final Vector3f miss = new Vector3f();
    private final Vector3f[] slope = {new Vector3f(), new Vector3f(), new Vector3f()};

    private final Matrix3f bodyRot = new Matrix3f();
    private final Matrix3f legRot = new Matrix3f();
    private final Matrix3f both = new Matrix3f();
    private final Vector3f v = new Vector3f();
    private final Vector3f euler = new Vector3f();

    BhJumpRig(float scale, float bodyBottom, BhHorseModel.Rest body, BhHorseModel.Rest neck,
              BhHorseModel.Rest head, BhHorseModel.Rest leftEar, BhHorseModel.Rest rightEar,
              BhHorseModel.Rest tail, BhHorseModel.Rest[] legs, float[] levers, Vector3f muzzle) {
        this.scale = scale;
        this.muzzle = muzzle;
        this.hipY = body.y() + bodyBottom;
        this.hipZ = legs[2].z() - scale;
        put(BhJumpClips.BODY, body);
        put(BhJumpClips.NECK, neck);
        put(BhJumpClips.HEAD, head);
        put(BhJumpClips.LEFT_EAR, leftEar);
        put(BhJumpClips.RIGHT_EAR, rightEar);
        put(BhJumpClips.TAIL, tail);
        for (int i = 0; i < 4; i++) {
            put(BhJumpClips.FRONT_LEFT + i, legs[i]);
            pivotY[i] = i < 2 ? legs[i].y() - levers[i] : hipY;
            pivotZ[i] = i < 2 ? legs[i].z() : hipZ;
        }
    }

    private void put(int bone, BhHorseModel.Rest r) {
        int at = bone * 6;
        rest[at + X] = r.x();
        rest[at + Y] = r.y();
        rest[at + Z] = r.z();
        rest[at + XROT] = r.xRot();
        rest[at + YROT] = r.yRot();
        rest[at + ZROT] = r.zRot();
    }

    static float neckTurn(float[] bend) {
        return bend[0] * NECK_SHARE;
    }

    static float headTurn(float[] bend) {
        return bend[0] * HEAD_SHARE;
    }

    private void reach(float turn, float neck, float head, Vector3f to) {
        final int b = BhJumpClips.BODY * 6;
        final int n = BhJumpClips.NECK * 6;
        final int h = BhJumpClips.HEAD * 6;
        bodyRot.rotationZYX(out[b + ZROT], out[b + YROT], out[b + XROT]);
        neckRot.rotationZYX(out[n + ZROT], out[n + YROT] + turn * NECK_SHARE, out[n + XROT] + neck);
        headRot.rotationZYX(out[h + ZROT], out[h + YROT] + turn * HEAD_SHARE, out[h + XROT] + head);
        headRot.transform(to.set(muzzle)).add(out[h + X], out[h + Y], out[h + Z]);
        neckRot.transform(to).add(out[n + X], out[n + Y], out[n + Z]);
        bodyRot.transform(to).add(out[b + X], out[b + Y], out[b + Z]);
    }

    void aim(float[] touching, float x, float y, float z, float[] bend) {
        solve(touching, 1.0F);
        final float nudge = 0.01F;
        for (int pass = 0; pass < 6; pass++) {
            reach(bend[0], bend[1], bend[2], at);
            miss.set(x, y, z).sub(at);
            if (miss.lengthSquared() < 0.01F) {
                return;
            }
            reach(bend[0] + nudge, bend[1], bend[2], slope[0]);
            reach(bend[0], bend[1] + nudge, bend[2], slope[1]);
            reach(bend[0], bend[1], bend[2] + nudge, slope[2]);
            for (Vector3f s : slope) {
                s.sub(at).div(nudge);
            }
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    solver.set(i, j, slope[i].dot(slope[j]) + (i == j ? 6.0F : 0.0F));
                }
            }
            v.set(slope[0].dot(miss), slope[1].dot(miss), slope[2].dot(miss));
            solver.invert().transform(v);
            bend[0] = Mth.clamp(bend[0] + Mth.clamp(v.x, -0.4F, 0.4F), -MAX_TURN, MAX_TURN);
            bend[1] = Mth.clamp(bend[1] + Mth.clamp(v.y, -0.4F, 0.4F), -MAX_NECK, MAX_NECK);
            bend[2] = Mth.clamp(bend[2] + Mth.clamp(v.z, -0.4F, 0.4F), -MAX_HEAD, MAX_HEAD);
        }
    }

    void solve(float[] pose, float pitchScale) {
        int b = BhJumpClips.BODY * 6;
        float bx = -pose[b] * Mth.DEG_TO_RAD * pitchScale;
        float by = -pose[b + 1] * Mth.DEG_TO_RAD;
        float bz = pose[b + 2] * Mth.DEG_TO_RAD;
        float obx = -pose[b + 3] * scale;
        float oby = -pose[b + 4] * scale;
        float obz = pose[b + 5] * scale;
        bodyRot.rotationZYX(bz, by, bx);

        bodyRot.transform(v.set(rest[b + X], rest[b + Y] - hipY, rest[b + Z] - hipZ));
        out[b + X] = v.x + obx;
        out[b + Y] = v.y + hipY + oby;
        out[b + Z] = v.z + hipZ + obz;
        out[b + XROT] = rest[b + XROT] + bx;
        out[b + YROT] = rest[b + YROT] + by;
        out[b + ZROT] = rest[b + ZROT] + bz;

        for (int bone = BhJumpClips.NECK; bone <= BhJumpClips.TAIL; bone++) {
            int at = bone * 6;
            out[at + X] = rest[at + X] - pose[at + 3] * scale;
            out[at + Y] = rest[at + Y] - pose[at + 4] * scale;
            out[at + Z] = rest[at + Z] + pose[at + 5] * scale;
            float xr = -pose[at] * Mth.DEG_TO_RAD;
            out[at + XROT] = rest[at + XROT] + (bone == BhJumpClips.NECK ? xr * pitchScale : xr);
            out[at + YROT] = rest[at + YROT] - pose[at + 1] * Mth.DEG_TO_RAD;
            out[at + ZROT] = rest[at + ZROT] + pose[at + 2] * Mth.DEG_TO_RAD;
        }

        for (int i = 0; i < 4; i++) {
            int at = (BhJumpClips.FRONT_LEFT + i) * 6;
            float lx = -pose[at] * Mth.DEG_TO_RAD;
            float ly = -pose[at + 1] * Mth.DEG_TO_RAD;
            float lz = pose[at + 2] * Mth.DEG_TO_RAD;
            float olx = -pose[at + 3] * scale;
            float oly = -pose[at + 4] * scale;
            float olz = pose[at + 5] * scale;
            float qx = rest[at + X];
            float px = qx;
            float py = pivotY[i];
            float pz = pivotZ[i];
            legRot.rotationZYX(lz, ly, lx);
            legRot.transform(v.set(qx - px, rest[at + Y] - py, rest[at + Z] - pz));
            if (i < 2) {
                v.add(px + olx, py + oly - hipY, pz + olz - hipZ);
                bodyRot.transform(v);
                out[at + X] = v.x + obx;
                out[at + Y] = v.y + hipY + oby;
                out[at + Z] = v.z + hipZ + obz;
                both.set(bodyRot).mul(legRot).getEulerAnglesZYX(euler);
                out[at + XROT] = rest[at + XROT] + euler.x;
                out[at + YROT] = rest[at + YROT] + euler.y;
                out[at + ZROT] = rest[at + ZROT] + euler.z;
            } else {
                out[at + X] = v.x + px + olx;
                out[at + Y] = v.y + py + oly;
                out[at + Z] = v.z + pz + olz;
                out[at + XROT] = rest[at + XROT] + lx;
                out[at + YROT] = rest[at + YROT] + ly;
                out[at + ZROT] = rest[at + ZROT] + lz;
            }
        }
    }
}
