package icy.betterhorses.net.mixin;

import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.ModItems;
import icy.betterhorses.net.HorseStabilizerState;
import icy.betterhorses.net.client.render.BhMountedHorseVisibility;
import icy.betterhorses.net.client.render.BhBannerLayer;
import icy.betterhorses.net.client.render.BhBreedCarpets;
import icy.betterhorses.net.entity.BhBreedHorse;
import icy.betterhorses.net.client.render.BhHorseRenderState;
import icy.betterhorses.net.client.HorsePreviewCache;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import icy.betterhorses.net.client.render.HorseChestLayer;
import icy.betterhorses.net.client.render.HorseStabilizerAnimatable;
import icy.betterhorses.net.client.render.HorseStabilizerLayer;
import icy.betterhorses.net.client.render.IBhEquineStabilizerState;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.inventory.GearSlot;
import net.minecraft.util.Mth;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(AbstractHorseRenderer.class)
public abstract class AbstractHorseRendererMixin<
        T extends AbstractHorse,
        S extends EquineRenderState,
        M extends EntityModel<? super S>>
        extends AgeableMobRenderer<T, S, M> {

    protected AbstractHorseRendererMixin(EntityRendererProvider.Context context, M adultModel, M babyModel, float shadowRadius) {
        super(context, adultModel, babyModel, shadowRadius);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void bh_addStabilizerLayer(EntityRendererProvider.Context context, M adultModel, M babyModel, CallbackInfo ci) {
        this.addLayer(new HorseStabilizerLayer<>(this));
        this.addLayer(new HorseChestLayer<>(this));
        this.addLayer(new BhBannerLayer<>(this));
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void bh_captureStabilizerState(T entity, S state, float partialTick, CallbackInfo ci) {
        IBhEquineStabilizerState extState = (IBhEquineStabilizerState) state;
        Minecraft minecraft = Minecraft.getInstance();
        extState.bh_setBegTilt(entity instanceof IHorseData horseData ? horseData.bh_getBegTilt(partialTick) : 0.0F);
        if (state instanceof BhHorseRenderState breedState) {
            breedState.begTilt = extState.bh_getBegTilt();
            breedState.previewTint = HorsePreviewCache.tint(entity);
            breedState.carpet = entity instanceof IHorseData horseData && state.saddle.is(ModItems.UPGRADED_SADDLE)
                    ? horseData.bh_getCarpet()
                    : null;
            breedState.carpetTexture = breedState.carpet != null && entity instanceof BhBreedHorse breedHorse
                    ? BhBreedCarpets.carpet(breedHorse, breedState.carpet)
                    : null;
        }
        minecraft.getItemModelResolver().updateForLiving(extState.bh_getBanner(),
                entity instanceof IHorseData horseData && !entity.getBodyArmorItem().isEmpty()
                        ? horseData.bh_getBanner() : ItemStack.EMPTY,
                ItemDisplayContext.HEAD, entity);
        boolean riddenByPlayerInFirstPerson = minecraft.options.getCameraType() == CameraType.FIRST_PERSON
                && minecraft.player != null
                && entity.hasPassenger(minecraft.player);
        extState.bh_setMountedViewData(riddenByPlayerInFirstPerson, BhMountedHorseVisibility.getOpacity(entity));

        if (!(entity instanceof IHorseData data)) {
            extState.bh_setStabilizerData(false, HorseStabilizerState.CLOSED, entity.getId(), partialTick);
            extState.bh_setChestGear(false, false);
            return;
        }

        extState.bh_setChestGear(data.bh_hasGear(GearSlot.CHEST), data.bh_hasEnderChestGear());

        boolean hasStabilizer = data.bh_hasStabilizerItem();
        extState.bh_setStabilizerData(
                hasStabilizer, data.bh_getStabilizerState(), entity.getId(), partialTick);

        if (hasStabilizer) {
            HorseStabilizerAnimatable animatable = HorseStabilizerAnimatable.get(entity);
            animatable.syncFromHorse(entity, data.bh_getStabilizerState());
        }
    }

    @Unique private static final double BH_REIN_SIDE = 0.15D;
    @Unique private static final double BH_REIN_HEAD_HEIGHT = 1.45D;
    @Unique private static final double BH_REIN_HEAD_FORWARD = 0.75D;
    @Unique private static final double BH_REIN_HAND_HEIGHT = 0.4D;

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void bh_extractCartReins(T entity, S state, float partialTick, CallbackInfo ci) {
        if (!(entity instanceof IHorseData)) {
            return;
        }
        HorseCartEntity partnerOf = HorseCartEntity.clientCoachOfPartner(entity);
        AbstractHorse lead = partnerOf != null ? partnerOf.boundHorse() : entity;
        if (lead == null || !IHorseData.of(lead).bh_hasCartGear() || lead.getControllingPassenger() == null) {
            return;
        }

        float bodyYaw = Mth.rotLerp(partialTick, lead.yBodyRotO, lead.yBodyRot);
        float radians = -bodyYaw * ((float) Math.PI / 180.0F);
        Vec3 leadPos = lead.getPosition(partialTick);
        Vec3 horsePos = partnerOf != null ? leadPos.add(partnerOf.partnerOffset(bodyYaw)) : leadPos;
        HorseCartEntity cart = IHorseData.of(lead).bh_getCartEntity();
        Vec3 driverPos = leadPos.add(cart != null && !cart.isRemoved()
                ? HorseCartEntity.benchSeatOffset(lead, 0, cart.gluedRenderYaw(partialTick),
                        cart.renderTilt(partialTick), cart.renderLift(partialTick))
                : HorseCartEntity.benchSeatOffset(lead, 0, bodyYaw, 0.0F, 0.0F));
        Vec3 handShift = partnerOf != null ? new Vec3(-BH_REIN_SIDE, 0.0D, 0.0D).yRot(radians) : Vec3.ZERO;
        Level level = entity.level();

        List<EntityRenderState.LeashState> reins = state.leashStates == null
                ? new ArrayList<>()
                : new ArrayList<>(state.leashStates);
        for (int i = 0; i < 2; i++) {
            double side = i == 0 ? -BH_REIN_SIDE : BH_REIN_SIDE;
            Vec3 headOffset = new Vec3(side, BH_REIN_HEAD_HEIGHT, BH_REIN_HEAD_FORWARD).yRot(radians);
            Vec3 handOffset = new Vec3(side, BH_REIN_HAND_HEIGHT, 0.0D).yRot(radians);

            EntityRenderState.LeashState rein = new EntityRenderState.LeashState();
            rein.offset = headOffset;
            rein.start = horsePos.add(headOffset);
            rein.end = driverPos.add(handOffset).add(handShift);
            rein.slack = true;

            BlockPos startBlock = BlockPos.containing(rein.start);
            BlockPos endBlock = BlockPos.containing(rein.end);
            rein.startBlockLight = level.getBrightness(LightLayer.BLOCK, startBlock);
            rein.startSkyLight = level.getBrightness(LightLayer.SKY, startBlock);
            rein.endBlockLight = level.getBrightness(LightLayer.BLOCK, endBlock);
            rein.endSkyLight = level.getBrightness(LightLayer.SKY, endBlock);

            reins.add(rein);
        }
        state.leashStates = reins;
    }
}
