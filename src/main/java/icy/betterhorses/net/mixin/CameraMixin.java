package icy.betterhorses.net.mixin;

import net.minecraft.util.Mth;
import icy.betterhorses.net.BhBreedData;
import icy.betterhorses.net.BhHorseKind;
import icy.betterhorses.net.ICoachSleeper;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.client.ChargeShakeController;
import icy.betterhorses.net.entity.BhBreedDonkey;
import icy.betterhorses.net.entity.CartType;
import icy.betterhorses.net.entity.GiganteusHorse;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.registry.BhContent;
import icy.betterhorses.net.registry.BreedType;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow public abstract float getXRot();

    @Shadow public abstract float getYRot();

    @Shadow protected abstract void setRotation(float yRot, float xRot);

    @Shadow public abstract Entity getEntity();

    @Shadow public abstract boolean isDetached();

    @Shadow protected abstract void setPosition(Vec3 pos);

    @Inject(method = "setup", at = @At("TAIL"))
    private void bh_sleepOnCoach(BlockGetter level, Entity viewer, boolean detached, boolean mirrored, float partialTick, CallbackInfo ci) {
        if (!Minecraft.getInstance().options.getCameraType().isFirstPerson()
                || !(getEntity() instanceof LivingEntity sleeper) || !sleeper.isSleeping()) {
            return;
        }
        HorseCartEntity coach = ((ICoachSleeper) sleeper).bh_sleepingCoach();
        if (coach != null) {
            float scale = sleeper.getScale();
            setPosition(coach.renderBed(partialTick, new Vec3(1.75D * scale, 0.6D * scale, 0.0D)));
            setRotation(coach.gluedRenderYaw(partialTick) + 90.0F, 0.0F);
        }
    }

    @ModifyArg(method = "setup", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;setPosition(DDD)V"), index = 1)
    private double bh_raiseRidingView(double x, double y, double z) {
        Minecraft client = Minecraft.getInstance();
        Entity rider = getEntity();
        if (rider == null || rider != client.player) return y;

        Entity vehicle = rider.getVehicle();
        if (vehicle != null && !isDetached()
                && BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType()).getNamespace().equals("trotting_wagons")) {
            return y + 0.5D;
        }
        AbstractHorse horse = vehicle instanceof AbstractHorse mount ? mount
                : vehicle instanceof HorseCartEntity cart && !cart.type().isLarge() ? cart.boundHorse() : null;
        if (horse == null) return y;

        IHorseData data = IHorseData.of(horse);
        if (data.bh_hasCartGear()) {
            return BhHorseKind.managed(horse) && !data.bh_getCartType().isLarge()
                    && BhBreedData.of(data.bh_getBreedKey()).archetype() == BhContent.DRAFT.get()
                    ? y + 0.5D : y;
        }
        if (vehicle != horse || !client.options.getCameraType().isFirstPerson()) {
            return y;
        }

        double lift = 0.0D;
        if (horse instanceof GiganteusHorse) {
            lift = 0.65D;
        } else if (horse instanceof BhBreedDonkey donkey) {
            lift = switch (donkey.bhSize()) {
                case BreedType.LARGE -> 0.6D;
                case BreedType.SMALL -> 0.125D;
                default -> 0.4D;
            };
        } else if (horse instanceof Donkey) {
            lift = 0.3D;
        }
        if (lift == 0.0D) return y;

        Vec3 eye = new Vec3(x, y, z);
        var hit = rider.level().clip(new ClipContext(eye, eye.add(0.0D, lift + 0.1D, 0.0D),
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, rider));
        return Mth.clamp(hit.getLocation().y - 0.1D, y, y + lift);
    }

    @ModifyArg(method = "setup", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;getMaxZoom(D)D"))
    private double bh_cartZoom(double distance) {
        Entity rider = getEntity();
        if (rider == null || rider != Minecraft.getInstance().player) return distance;

        CartType type;
        if (rider.getVehicle() instanceof HorseCartEntity cart) {
            type = cart.type();
        } else if (rider.getVehicle() instanceof AbstractHorse horse && IHorseData.of(horse).bh_hasCartGear()) {
            type = IHorseData.of(horse).bh_getCartType();
        } else {
            return distance;
        }
        return Math.max(distance, switch (type) {
            case BUGGY -> 6.0D;
            case WAGON -> 8.0D;
            case COACH -> 12.0D;
        });
    }

    @Inject(method = "setup", at = @At("TAIL"))
    private void bh_applyChargeShake(BlockGetter level, Entity entity, boolean detached,
                                     boolean mirrored, float partialTick, CallbackInfo ci) {
        if (entity == null || entity != Minecraft.getInstance().player
                || !BhHorseKind.managed(entity.getVehicle())) return;

        float yaw = ChargeShakeController.yawOffset();
        float pitch = ChargeShakeController.pitchOffset();
        if (yaw == 0.0F && pitch == 0.0F) return;

        setRotation(getYRot() + yaw, getXRot() + pitch);
    }
}
