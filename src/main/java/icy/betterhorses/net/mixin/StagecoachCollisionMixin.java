package icy.betterhorses.net.mixin;

import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.world.phys.Vec3;
import icy.betterhorses.net.entity.Stagecoach;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(Entity.class)
public abstract class StagecoachCollisionMixin {

    @ModifyVariable(method = "collide", at = @At("STORE"), ordinal = 0)
    private List<VoxelShape> bh_stagecoachWalls(List<VoxelShape> shapes, Vec3 movement) {
        Entity self = (Entity) (Object) this;
        List<VoxelShape> walls = Stagecoach.collisions(self.level(), self, self.getBoundingBox().expandTowards(movement));
        if (walls.isEmpty()) {
            return shapes;
        }
        List<VoxelShape> out = new ArrayList<>(shapes.size() + walls.size());
        out.addAll(shapes);
        out.addAll(walls);
        return out;
    }
}
