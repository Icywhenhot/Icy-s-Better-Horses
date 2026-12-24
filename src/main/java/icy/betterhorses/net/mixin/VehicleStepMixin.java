package icy.betterhorses.net.mixin;

import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import icy.betterhorses.net.BhHorseKind;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = ServerGamePacketListenerImpl.class, priority = 500)
public abstract class VehicleStepMixin {

    @Shadow public ServerPlayer player;

    @ModifyConstant(method = "handleMoveVehicle", constant = @Constant(doubleValue = 0.0625D), require = 0)
    private double bh_horseMissTolerance(double original) {
        return this.player.getRootVehicle() instanceof AbstractHorse ? 0.36D : original;
    }

    @WrapOperation(method = "handleMoveVehicle", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"))
    private void bh_replayLikeTheClient(Entity horse, MoverType type, Vec3 want, Operation<Void> move,
                                        ServerboundMoveVehiclePacket packet) {
        double x = horse.getX();
        double y = horse.getY();
        double z = horse.getZ();
        move.call(horse, type, want);
        if (!BhHorseKind.managed(horse)) {
            return;
        }
        double missX = packet.position().x - horse.getX();
        double missZ = packet.position().z - horse.getZ();
        double miss = missX * missX + missZ * missZ;
        if (miss <= 0.0625D) {
            return;
        }

        double fx = horse.getX();
        double fy = horse.getY();
        double fz = horse.getZ();
        boolean grounded = horse.onGround();
        horse.setPos(x, y, z);
        horse.setOnGround(true);
        move.call(horse, type, new Vec3(want.x, Math.min(want.y, -0.08D), want.z));
        double retryX = packet.position().x - horse.getX();
        double retryZ = packet.position().z - horse.getZ();
        if (retryX * retryX + retryZ * retryZ >= miss) {
            horse.setPos(fx, fy, fz);
            horse.setOnGround(grounded);
        }
    }
}
