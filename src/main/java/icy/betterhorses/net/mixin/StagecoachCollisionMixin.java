package icy.betterhorses.net.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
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

    @WrapOperation(method = "collide", require = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getEntityCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private List<VoxelShape> bh_stagecoachWalls(Level level, Entity entity, AABB box, Operation<List<VoxelShape>> original) {
        List<VoxelShape> shapes = original.call(level, entity, box);
        List<VoxelShape> walls = Stagecoach.collisions(level, entity, box);
        if (walls.isEmpty()) {
            return shapes;
        }
        List<VoxelShape> out = new ArrayList<>(shapes.size() + walls.size());
        out.addAll(shapes);
        out.addAll(walls);
        return out;
    }
}
