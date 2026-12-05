package icy.betterhorses.net.mixin;

import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.BhHorseBackup;
import icy.betterhorses.net.BhHorseKind;
import icy.betterhorses.net.BhSurge;
import icy.betterhorses.net.registry.BhContent;
import icy.betterhorses.net.HorseTracker;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.entity.BhBreedHorse;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.feature.breed.Ironclad;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.item.equipment.Equippable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "saveAsPassenger", at = @At("RETURN"))
    private void bh_saveAsPlainHorse(ValueOutput output, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && (Object) this instanceof BhBreedHorse horse
                && output instanceof TagValueOutput tagged) {
            BhHorseBackup.write(horse, tagged.buildResult());
        }
    }

    @Inject(method = "setRemoved", at = @At("HEAD"))
    private void bh_removeEffects(Entity.RemovalReason reason, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (!self.isRemoved() && self instanceof AbstractHorse horse) IHorseData.of(horse).bh_onRemoved();
    }

    @Unique
    private static final Identifier BH_MOUNTED_STEP_HEIGHT_ID =
            Identifier.fromNamespaceAndPath("icys-better-horses", "mounted_step_height");
    @Unique
    private static final Identifier BH_MOUNTED_BREAK_SPEED_ID =
            Identifier.fromNamespaceAndPath("icys-better-horses", "mounted_break_speed");
    @Unique private static final double BH_MOUNTED_STEP_HEIGHT_BONUS = 0.1D;
    @Unique private static final double BH_MOUNTED_BREAK_SPEED_BONUS = 2.75D;

    @Inject(method = "deflection", at = @At("HEAD"), cancellable = true)
    private void bh_ridersDeflectProjectiles(Projectile projectile, CallbackInfoReturnable<ProjectileDeflection> cir) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof Player)
                || !(self.getVehicle() instanceof AbstractHorse mount)
                || !Ironclad.deflectsProjectiles(IHorseData.of(mount))) {
            return;
        }
        if (!mount.level().isClientSide()) {
            BhSurge.pulse(IHorseData.of(mount), 0, 1);
            if (projectile instanceof AbstractArrow arrow) ((AbstractArrowAccessor) arrow).bh_setPierceLevel((byte) 0);
        }
        cir.setReturnValue(ProjectileDeflection.REVERSE);
    }

    @Inject(method = "isInWall", at = @At("HEAD"), cancellable = true)
    private void bh_cartRidersDoNotSuffocate(CallbackInfoReturnable<Boolean> cir) {
        if (((Entity) (Object) this).getVehicle() instanceof HorseCartEntity) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z", at = @At("RETURN"))
    private void bh_applyMountedHorseBonuses(
            Entity vehicle,
            boolean force,
            boolean sendGameEvent,
            CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (!cir.getReturnValueZ() || !(self instanceof ServerPlayer player)
                || !(vehicle instanceof AbstractHorse horse) || !BhHorseKind.managed(horse)) {
            return;
        }

        if (player.getUUID().equals(IHorseData.of(horse).bh_getOwner())) {
            HorseTracker.setLastRidden(player.getUUID(), horse);
        }

        @Nullable AttributeInstance stepHeight = horse.getAttribute(Attributes.STEP_HEIGHT);
        if (stepHeight != null && stepHeight.getModifier(BH_MOUNTED_STEP_HEIGHT_ID) == null) {
            stepHeight.addTransientModifier(new AttributeModifier(
                    BH_MOUNTED_STEP_HEIGHT_ID,
                    BH_MOUNTED_STEP_HEIGHT_BONUS,
                    AttributeModifier.Operation.ADD_VALUE));
        }

        @Nullable AttributeInstance breakSpeed = player.getAttribute(Attributes.BLOCK_BREAK_SPEED);
        if (breakSpeed != null) {
            breakSpeed.removeModifier(BH_MOUNTED_BREAK_SPEED_ID);
            breakSpeed.addTransientModifier(new AttributeModifier(
                    BH_MOUNTED_BREAK_SPEED_ID,
                    BH_MOUNTED_BREAK_SPEED_BONUS,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }

    @Inject(method = "removeVehicle", at = @At("HEAD"))
    private void bh_removeMountedHorseBonuses(CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayer player)
                || !(player.getVehicle() instanceof AbstractHorse horse)
                || !BhHorseKind.managed(horse)) return;
        if (horse.getPassengers().size() == 1) {
            @Nullable AttributeInstance stepHeight = horse.getAttribute(Attributes.STEP_HEIGHT);
            if (stepHeight != null) {
                stepHeight.removeModifier(BH_MOUNTED_STEP_HEIGHT_ID);
            }
        }

        @Nullable AttributeInstance breakSpeed = player.getAttribute(Attributes.BLOCK_BREAK_SPEED);
        if (breakSpeed != null) {
            breakSpeed.removeModifier(BH_MOUNTED_BREAK_SPEED_ID);
        }
    }

    @Inject(method = "removeVehicle", at = @At("HEAD"))
    private void bh_followersLeaveCart(CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayer player)) return;
        Entity vehicle = player.getVehicle();
        HorseCartEntity cart = vehicle instanceof HorseCartEntity riding ? riding
                : vehicle instanceof AbstractHorse horse ? IHorseData.of(horse).bh_getCartEntity() : null;
        if (cart != null && !cart.isRemoved()) {
            cart.releaseFollowersOf(player);
        }
    }

    @Inject(method = "removeVehicle", at = @At("HEAD"))
    private void bh_commandAfterDismount(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof ServerPlayer player) || !(player.getVehicle() instanceof AbstractHorse horse)) {
            return;
        }

        IHorseData data = IHorseData.of(horse);
        if (!player.getUUID().equals(data.bh_getOwner())) {
            return;
        }

        HorseTracker.setLastRidden(player.getUUID(), horse);
        switch (BhConfig.tuning().dismount()) {
            case FOLLOW -> data.bh_setCommand(BhContent.COMMAND_FOLLOW.key());
            case STAY -> data.bh_setCommand(BhContent.COMMAND_STAY.key());
            case WANDER -> {
                data.bh_setWanderCenter(horse.blockPosition());
                data.bh_setCommand(BhContent.COMMAND_WANDER.key());
            }
        }
    }

    @Inject(
            method = "interact",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Mob;canShearEquipment(Lnet/minecraft/world/entity/player/Player;)Z"
            ),
            cancellable = true)
    private void bh_blockNonOwnerHorseSaddleShearing(
            Player player,
            InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> cir) {
        Entity self = (Entity) (Object) this;
        if (self.level().isClientSide() || !(self instanceof AbstractHorse horse)) {
            return;
        }

        ItemStack held = player.getItemInHand(hand);
        boolean cartHitched = held.is(Items.SHEARS)
                && !player.isSecondaryUseActive()
                && IHorseData.of(horse).bh_hasCartGear()
                && !horse.getItemBySlot(EquipmentSlot.SADDLE).isEmpty();
        if (!cartHitched && !bh_shouldBlockHorseSaddleShearing(horse, player, held)) {
            return;
        }

        horse.playSound(SoundEvents.HORSE_ANGRY, 1.0F, 1.0F);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.translatable(cartHitched
                    ? "message.icys-better-horses.saddle_cart_attached"
                    : IHorseData.of(horse).bh_getBreed().noun("message.icys-better-horses.not_shear_owner")));
        }
        cir.setReturnValue(InteractionResult.CONSUME);
    }

    @Unique
    private static boolean bh_shouldBlockHorseSaddleShearing(AbstractHorse horse, Player player, ItemStack heldItem) {
        if (!heldItem.is(Items.SHEARS) || player.isSecondaryUseActive()) {
            return false;
        }

        IHorseData data = IHorseData.of(horse);
        if (data.bh_mayHandle(player.getUUID())) {
            return false;
        }

        ItemStack saddle = horse.getItemBySlot(EquipmentSlot.SADDLE);
        if (saddle.isEmpty()) {
            return false;
        }

        Equippable equippable = saddle.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.canBeSheared();
    }
}
