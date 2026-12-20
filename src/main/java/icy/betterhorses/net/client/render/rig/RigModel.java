package icy.betterhorses.net.client.render.rig;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import icy.betterhorses.net.anim.BonePose;
import icy.betterhorses.net.anim.Clip;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class RigModel {

    private static final Direction[] FACES = {
            Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH, Direction.UP, Direction.DOWN};

    private record Quad(float[] positions, float[] uvs, float normalX, float normalY, float normalZ) {}

    private record Cube(Quad[] quads, double pivotX, double pivotY, double pivotZ,
                        double rotX, double rotY, double rotZ, double sizeX, double sizeY, double sizeZ) {}

    private record Bone(String name, float pivotX, float pivotY, float pivotZ,
                        float rotX, float rotY, float rotZ, Cube[] cubes, Bone[] children) {}

    private final Bone[] roots;
    private final Set<String> names;

    private RigModel(Bone[] roots, Set<String> names) {
        this.roots = roots;
        this.names = names;
    }

    public BonePose newPose() {
        return new BonePose(this.names);
    }

    public void render(PoseStack poseStack, VertexConsumer consumer, BonePose pose, int light, int overlay, int color) {
        for (Bone root : this.roots) {
            poseStack.pushPose();
            place(poseStack, root, pose.bone(root.name()));
            draw(poseStack, consumer, root, pose, light, overlay, color);
            poseStack.popPose();
        }
    }

    private static void draw(PoseStack poseStack, VertexConsumer consumer, Bone bone, BonePose pose, int light, int overlay, int color) {
        BonePose.Bone state = pose.bone(bone.name());
        if (state != null && state.hidden()) {
            return;
        }
        int tint = state == null ? color : FastColor.ARGB32.multiply(color, state.color());
        for (Cube cube : bone.cubes()) {
            poseStack.pushPose();
            drawCube(poseStack, consumer, cube, light, overlay, tint);
            poseStack.popPose();
        }
        for (Bone child : bone.children()) {
            poseStack.pushPose();
            place(poseStack, child, pose.bone(child.name()));
            draw(poseStack, consumer, child, pose, light, overlay, color);
            poseStack.popPose();
        }
    }

    private static void place(PoseStack poseStack, Bone bone, BonePose.Bone state) {
        if (state != null && state.moved()) {
            poseStack.translate(-state.get(Clip.POSITION, 0) / 16f, state.get(Clip.POSITION, 1) / 16f, state.get(Clip.POSITION, 2) / 16f);
        }
        poseStack.translate(bone.pivotX() / 16f, bone.pivotY() / 16f, bone.pivotZ() / 16f);

        float rotX = bone.rotX();
        float rotY = bone.rotY();
        float rotZ = bone.rotZ();
        if (state != null) {
            rotX += state.get(Clip.ROTATION, 0);
            rotY += state.get(Clip.ROTATION, 1);
            rotZ += state.get(Clip.ROTATION, 2);
        }
        if (rotZ != 0) {
            poseStack.mulPose(Axis.ZP.rotation(rotZ));
        }
        if (rotY != 0) {
            poseStack.mulPose(Axis.YP.rotation(rotY));
        }
        if (rotX != 0) {
            poseStack.mulPose(Axis.XP.rotation(rotX));
        }

        if (state != null && state.scaled()) {
            poseStack.scale(state.get(Clip.SCALE, 0), state.get(Clip.SCALE, 1), state.get(Clip.SCALE, 2));
        }
        poseStack.translate(-bone.pivotX() / 16f, -bone.pivotY() / 16f, -bone.pivotZ() / 16f);
    }

    private static void drawCube(PoseStack poseStack, VertexConsumer consumer, Cube cube, int light, int overlay, int color) {
        poseStack.translate(cube.pivotX() / 16f, cube.pivotY() / 16f, cube.pivotZ() / 16f);
        poseStack.mulPose(new Quaternionf().rotationXYZ(0, 0, (float) cube.rotZ()));
        poseStack.mulPose(new Quaternionf().rotationXYZ(0, (float) cube.rotY(), 0));
        poseStack.mulPose(new Quaternionf().rotationXYZ((float) cube.rotX(), 0, 0));
        poseStack.translate(-cube.pivotX() / 16f, -cube.pivotY() / 16f, -cube.pivotZ() / 16f);

        Matrix3f normals = poseStack.last().normal();
        Matrix4f matrix = new Matrix4f(poseStack.last().pose());
        for (Quad quad : cube.quads()) {
            if (quad == null) {
                continue;
            }
            Vector3f normal = normals.transform(new Vector3f(quad.normalX(), quad.normalY(), quad.normalZ()));
            if (normal.x() < 0 && (cube.sizeY() == 0 || cube.sizeZ() == 0)) {
                normal.mul(-1, 1, 1);
            }
            if (normal.y() < 0 && (cube.sizeX() == 0 || cube.sizeZ() == 0)) {
                normal.mul(1, -1, 1);
            }
            if (normal.z() < 0 && (cube.sizeX() == 0 || cube.sizeY() == 0)) {
                normal.mul(1, 1, -1);
            }
            float[] positions = quad.positions();
            float[] uvs = quad.uvs();
            for (int i = 0; i < 4; i++) {
                Vector4f point = matrix.transform(new Vector4f(positions[i * 3], positions[i * 3 + 1], positions[i * 3 + 2], 1));
                consumer.vertex(point.x(), point.y(), point.z(),
                        (color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, (color >>> 24) / 255.0F,
                        uvs[i * 2], uvs[i * 2 + 1], overlay, light, normal.x(), normal.y(), normal.z());
            }
        }
    }

    public static RigModel read(JsonObject json) {
        JsonObject geometry = json.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        JsonObject description = geometry.has("description") ? geometry.getAsJsonObject("description") : new JsonObject();
        int textureWidth = description.has("texture_width") ? description.get("texture_width").getAsInt() : 16;
        int textureHeight = description.has("texture_height") ? description.get("texture_height").getAsInt() : 16;

        List<JsonObject> tops = new ArrayList<>();
        Map<String, List<JsonObject>> children = new LinkedHashMap<>();
        Map<String, Boolean> seen = new LinkedHashMap<>();
        if (geometry.has("bones")) {
            for (JsonElement element : geometry.getAsJsonArray("bones")) {
                JsonObject bone = element.getAsJsonObject();
                seen.put(bone.get("name").getAsString(), true);
                if (bone.has("parent")) {
                    children.computeIfAbsent(bone.get("parent").getAsString(), key -> new ArrayList<>()).add(bone);
                } else {
                    tops.add(bone);
                }
            }
        }

        Bone[] roots = new Bone[tops.size()];
        for (int i = 0; i < roots.length; i++) {
            roots[i] = bakeBone(tops.get(i), children, textureWidth, textureHeight);
        }
        return new RigModel(roots, seen.keySet());
    }

    private static Bone bakeBone(JsonObject json, Map<String, List<JsonObject>> children, int textureWidth, int textureHeight) {
        String name = json.get("name").getAsString();
        double[] pivot = vec(json, "pivot");
        double[] rotation = vec(json, "rotation");
        Boolean mirror = json.has("mirror") ? json.get("mirror").getAsBoolean() : null;
        Float inflate = json.has("inflate") ? json.get("inflate").getAsFloat() : null;

        JsonArray cubeArray = json.has("cubes") ? json.getAsJsonArray("cubes") : new JsonArray();
        Cube[] cubes = new Cube[cubeArray.size()];
        for (int i = 0; i < cubes.length; i++) {
            cubes[i] = bakeCube(cubeArray.get(i).getAsJsonObject(), mirror, inflate, textureWidth, textureHeight);
        }

        List<JsonObject> kids = children.getOrDefault(name, List.of());
        Bone[] baked = new Bone[kids.size()];
        for (int i = 0; i < baked.length; i++) {
            baked[i] = bakeBone(kids.get(i), children, textureWidth, textureHeight);
        }

        return new Bone(name, (float) -pivot[0], (float) pivot[1], (float) pivot[2],
                (float) Math.toRadians(-rotation[0]), (float) Math.toRadians(-rotation[1]), (float) Math.toRadians(rotation[2]),
                cubes, baked);
    }

    private static Cube bakeCube(JsonObject json, Boolean boneMirror, Float boneInflate, int textureWidth, int textureHeight) {
        boolean mirror = json.has("mirror") ? json.get("mirror").getAsBoolean() : boneMirror == Boolean.TRUE;
        float inflate = (float) ((json.has("inflate") ? json.get("inflate").getAsFloat() : boneInflate != null ? boneInflate : 0) / 16d);
        double scale = 1 / 16d;
        double[] size = vec(json, "size");
        double[] origin = json.has("origin")
                ? new double[] {(json.getAsJsonArray("origin").get(0).getAsDouble() + size[0]) * -scale,
                        json.getAsJsonArray("origin").get(1).getAsDouble() * scale,
                        json.getAsJsonArray("origin").get(2).getAsDouble() * scale}
                : new double[3];
        double[] rotation = vec(json, "rotation");
        double[] pivot = vec(json, "pivot");

        float[][] corners = corners(origin, new double[] {size[0] * scale, size[1] * scale, size[2] * scale}, inflate);
        JsonElement uv = json.get("uv");
        Quad[] quads = new Quad[6];
        for (int i = 0; i < FACES.length; i++) {
            Direction face = FACES[i];
            if (flatAway(size, face)) {
                continue;
            }
            quads[i] = uv.isJsonArray()
                    ? boxQuad(corners, uv.getAsJsonArray(), size, face, mirror, textureWidth, textureHeight)
                    : faceQuad(corners, uv.getAsJsonObject(), face, mirror, textureWidth, textureHeight);
        }

        return new Cube(quads, -pivot[0], pivot[1], pivot[2],
                rotation[0] * -Mth.DEG_TO_RAD, rotation[1] * -Mth.DEG_TO_RAD, rotation[2] * Mth.DEG_TO_RAD,
                size[0], size[1], size[2]);
    }

    private static boolean flatAway(double[] size, Direction face) {
        if (size[0] == 0) {
            return face.getAxis() != Direction.Axis.X;
        }
        if (size[1] == 0) {
            return face.getAxis() != Direction.Axis.Y;
        }
        if (size[2] == 0) {
            return face.getAxis() != Direction.Axis.Z;
        }
        return false;
    }

    private static float[][] corners(double[] origin, double[] size, double inflate) {
        double x0 = origin[0] - inflate;
        double y0 = origin[1] - inflate;
        double z0 = origin[2] - inflate;
        double x1 = origin[0] + size[0] + inflate;
        double y1 = origin[1] + size[1] + inflate;
        double z1 = origin[2] + size[2] + inflate;
        return new float[][] {
                {(float) x0, (float) y0, (float) z0},
                {(float) x0, (float) y0, (float) z1},
                {(float) x0, (float) y1, (float) z0},
                {(float) x0, (float) y1, (float) z1},
                {(float) x1, (float) y1, (float) z0},
                {(float) x1, (float) y1, (float) z1},
                {(float) x1, (float) y0, (float) z0},
                {(float) x1, (float) y0, (float) z1}};
    }

    private static int[] faceCorners(Direction face, boolean boxUv, boolean mirror) {
        return switch (face) {
            case WEST -> mirror ? new int[] {4, 5, 7, 6} : new int[] {3, 2, 0, 1};
            case EAST -> mirror ? new int[] {3, 2, 0, 1} : new int[] {4, 5, 7, 6};
            case NORTH -> new int[] {2, 4, 6, 0};
            case SOUTH -> new int[] {5, 3, 1, 7};
            case UP -> mirror && !boxUv ? new int[] {0, 6, 7, 1} : new int[] {3, 5, 4, 2};
            case DOWN -> mirror && !boxUv ? new int[] {3, 5, 4, 2} : new int[] {0, 6, 7, 1};
        };
    }

    private static Quad boxQuad(float[][] corners, JsonArray uv, double[] size, Direction face, boolean mirror,
                                int textureWidth, int textureHeight) {
        double u = uv.get(0).getAsDouble();
        double v = uv.get(1).getAsDouble();
        double x = Mth.floor(size[0]);
        double y = Mth.floor(size[1]);
        double z = Mth.floor(size[2]);
        double[] rect = switch (face) {
            case WEST -> new double[] {u + z + x, v + z, z, y};
            case EAST -> new double[] {u, v + z, z, y};
            case NORTH -> new double[] {u + z, v + z, x, y};
            case SOUTH -> new double[] {u + z + x + z, v + z, x, y};
            case UP -> new double[] {u + z, v, x, z};
            case DOWN -> new double[] {u + z + x, v + z, x, -z};
        };
        return quad(corners, faceCorners(face, true, mirror), rect, 0, face, mirror, textureWidth, textureHeight);
    }

    private static Quad faceQuad(float[][] corners, JsonObject faces, Direction face, boolean mirror,
                                 int textureWidth, int textureHeight) {
        if (!faces.has(face.getName())) {
            return null;
        }
        JsonObject details = faces.getAsJsonObject(face.getName());
        JsonArray uv = details.getAsJsonArray("uv");
        JsonArray uvSize = details.getAsJsonArray("uv_size");
        double[] rect = {uv.get(0).getAsDouble(), uv.get(1).getAsDouble(), uvSize.get(0).getAsDouble(), uvSize.get(1).getAsDouble()};
        int degrees = details.has("uv_rotation") ? details.get("uv_rotation").getAsInt() : 0;
        if (degrees < 0) {
            degrees = 360 - (-degrees % 360);
        }
        return quad(corners, faceCorners(face, false, mirror), rect, (degrees % 360) / 90, face, mirror, textureWidth, textureHeight);
    }

    private static Quad quad(float[][] corners, int[] order, double[] rect, int quarterTurns, Direction face, boolean mirror,
                             int textureWidth, int textureHeight) {
        double u = rect[0];
        double v = rect[1];
        double uWidth = (u + rect[2]) / textureWidth;
        double vHeight = (v + rect[3]) / textureHeight;
        u /= textureWidth;
        v /= textureHeight;

        float normalX = face.getStepX();
        float normalY = face.getStepY();
        float normalZ = face.getStepZ();
        if (!mirror) {
            double swap = uWidth;
            uWidth = u;
            u = swap;
        } else {
            normalX = -normalX;
        }

        double[] uvs = switch (quarterTurns) {
            case 1 -> new double[] {uWidth, v, uWidth, vHeight, u, vHeight, u, v};
            case 2 -> new double[] {uWidth, vHeight, u, vHeight, u, v, uWidth, v};
            case 3 -> new double[] {u, vHeight, u, v, uWidth, v, uWidth, vHeight};
            default -> new double[] {u, v, uWidth, v, uWidth, vHeight, u, vHeight};
        };

        float[] positions = new float[12];
        float[] texture = new float[8];
        for (int i = 0; i < 4; i++) {
            float[] corner = corners[order[i]];
            positions[i * 3] = corner[0];
            positions[i * 3 + 1] = corner[1];
            positions[i * 3 + 2] = corner[2];
            texture[i * 2] = (float) uvs[i * 2];
            texture[i * 2 + 1] = (float) uvs[i * 2 + 1];
        }
        return new Quad(positions, texture, normalX, normalY, normalZ);
    }

    private static double[] vec(JsonObject json, String key) {
        if (!json.has(key)) {
            return new double[3];
        }
        JsonArray array = json.getAsJsonArray(key);
        return new double[] {array.get(0).getAsDouble(), array.get(1).getAsDouble(), array.get(2).getAsDouble()};
    }
}
