package icy.betterhorses.net;

import icy.betterhorses.net.client.ChargeShakeController;
import icy.betterhorses.net.client.ClientHorseRoster;
import icy.betterhorses.net.client.ClientTrustCache;
import icy.betterhorses.net.client.HorseGearController;
import icy.betterhorses.net.client.HorseInfoScreen;
import icy.betterhorses.net.client.HorseRosterScreen;
import icy.betterhorses.net.client.HorseStabilizerSoundController;
import icy.betterhorses.net.client.RadialMenuScreen;
import icy.betterhorses.net.client.render.BanditRenderer;
import icy.betterhorses.net.client.render.BhModelLayers;
import icy.betterhorses.net.client.render.CowboyGearRenderer;
import icy.betterhorses.net.client.render.BhJumpClips;
import icy.betterhorses.net.client.render.BhBreedCarpets;
import icy.betterhorses.net.client.render.BhNamedCoats;
import icy.betterhorses.net.client.render.BhTackTextures;
import icy.betterhorses.net.client.render.DonkeyRenderer;
import icy.betterhorses.net.client.render.MuleRenderer;
import icy.betterhorses.net.client.render.AsinaraDonkeyModel;
import icy.betterhorses.net.client.render.MiniatureDonkeyModel;
import icy.betterhorses.net.client.render.LargeDonkeyModel;
import icy.betterhorses.net.client.render.UndeadHorseRenderer;
import icy.betterhorses.net.client.render.FriesianHorseRenderer;
import icy.betterhorses.net.client.render.PercheronHorseRenderer;
import icy.betterhorses.net.client.render.BelgianHorseRenderer;
import icy.betterhorses.net.client.render.GiganteusHorseRenderer;
import icy.betterhorses.net.client.render.PrzewalskiHorseRenderer;
import icy.betterhorses.net.client.render.TarpanHorseRenderer;
import icy.betterhorses.net.client.render.ClydesdaleHorseRenderer;
import icy.betterhorses.net.client.render.ShireHorseRenderer;
import icy.betterhorses.net.client.render.HorseCartRenderer;
import icy.betterhorses.net.client.render.rig.RigAssets;
import icy.betterhorses.net.client.render.HaflingerHorseRenderer;
import icy.betterhorses.net.client.render.IcelandicHorseRenderer;
import icy.betterhorses.net.client.render.MediumHorseRenderer;
import icy.betterhorses.net.client.render.SmallHorseRenderer;
import icy.betterhorses.net.entity.IcelandicHorse;
import icy.betterhorses.net.entity.BhUndeadHorse;
import icy.betterhorses.net.ModMenus;
import icy.betterhorses.net.client.CartScreen;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import icy.betterhorses.net.network.BhRearPayload;
import icy.betterhorses.net.network.BhChargePayload;
import icy.betterhorses.net.network.CartMenuPayload;
import icy.betterhorses.net.network.CallHorsePayload;
import icy.betterhorses.net.network.HorseRecallPayload;
import icy.betterhorses.net.network.HorseChargeShakePayload;
import icy.betterhorses.net.network.HorseJumpPayload;
import icy.betterhorses.net.network.HorseManageResultPayload;
import icy.betterhorses.net.network.HorseRosterSyncPayload;
import icy.betterhorses.net.network.BreedDataPayload;
import icy.betterhorses.net.network.ConfigSyncPayload;
import icy.betterhorses.net.network.TrustSyncPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import icy.betterhorses.net.client.StagecoachCarry;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import icy.betterhorses.net.client.RiderPanel;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.ChatFormatting;
import icy.betterhorses.net.client.BhHandbookPreview;
import icy.betterhorses.net.client.BhHandbookNotes;
import icy.betterhorses.net.client.BhModMenuIntegration;
import icy.lib.IcyBooks;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;


import java.util.UUID;
import icy.betterhorses.net.network.TuningPayload;
import icy.betterhorses.net.tuning.Tuning;
import icy.betterhorses.net.client.BhClientCaches;

public class IcysBetterHorsesClient implements ClientModInitializer {

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("icys-better-horses", "general"));
    private static final double RADIAL_REACH = 12.0D;

    public static KeyMapping CALL_KEY;
    public static KeyMapping RADIAL_KEY;
    public static KeyMapping MANAGE_KEY;
    public static KeyMapping GEAR_KEY;
    public static KeyMapping GEAR_DOWN_KEY;
    public static KeyMapping REAR_KEY;
    public static KeyMapping FREE_LOOK_KEY;
    public static KeyMapping CART_MENU_KEY;
    public static KeyMapping CHARGE_KEY;

    private static final double BH_ROUSE_SCAN = 32.0D;

    private boolean callKeyWasDown = false;
    private boolean tookServerBreeds = false;

    private static EntityRendererProvider<BhUndeadHorse> undead(ModelLayerLocation body, ModelLayerLocation saddle,
                                                                 ModelLayerLocation carpet, ModelLayerLocation armor,
                                                                 ModelLayerLocation chest, BhTackTextures textures) {
        return context -> new UndeadHorseRenderer(context, body, saddle, carpet, armor, chest, textures);
    }

    @Override
    public void onInitializeClient() {
        IcyBooks.preview(Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "breed_preview"), new BhHandbookPreview());
        IcyBooks.state(Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "stable_handbook"), BhHandbookPreview::stamps);
        IcyBooks.state(Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "stable_handbook"), BhHandbookNotes::fill);
        IcyBooks.action(Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "open_config"), () -> {
            Minecraft mc = Minecraft.getInstance();
            if (FabricLoader.getInstance().isModLoaded("cloth-config")) {
                mc.gui.setScreen(BhModMenuIntegration.buildScreen(mc.gui.screen()));
            } else if (mc.player != null) {
                mc.player.sendSystemMessage(Component.translatable("handbook.icys-better-horses.settings.no_cloth"));
            }
        });
        Map.of(
                "kofi", "https://ko-fi.com/icywhenhot_icy",
                "patreon", "https://www.patreon.com/Icywhenhot",
                "youtube", "https://www.youtube.com/@IcywhenhotMC",
                "modrinth", "https://modrinth.com/mod/icys-better-horses",
                "curseforge", "https://www.curseforge.com/minecraft/mc-mods/icys-better-horses"
        ).forEach((key, url) -> IcyBooks.action(Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "credits_" + key),
                () -> ConfirmLinkScreen.confirmLinkNow(Minecraft.getInstance().gui.screen(), java.net.URI.create(url))));
        CALL_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.icys-better-horses.call",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_P,
                CATEGORY));
        RADIAL_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.icys-better-horses.radial",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_R,
                CATEGORY));
        MANAGE_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.icys-better-horses.manage",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_G,
                CATEGORY));

        GEAR_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.icys-better-horses.gear",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_V,
                CATEGORY));
        GEAR_DOWN_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.icys-better-horses.gear_down",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_Z,
                CATEGORY));

        REAR_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.icys-better-horses.rear",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_H,
                CATEGORY));

        FREE_LOOK_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.icys-better-horses.free_look",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_LCONTROL,
                CATEGORY));

        CART_MENU_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.icys-better-horses.cart_menu",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_LALT,
                CATEGORY));

        CHARGE_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.icys-better-horses.charge",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_B,
                CATEGORY));

        RiderPanel.register();

        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.HORSE_CART, HorseCartRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.BANDIT, BanditRenderer::new);
        MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, ModMenus.CART, CartScreen::new);

        BhModelLayers.register();
        CowboyGearRenderer.register();
        BhTackTextures.register();
        BhNamedCoats.register();
        BhBreedCarpets.register();
        BhJumpClips.register();
        RigAssets.register();
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.LARGE_SKELETON_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.LARGE_UNDEAD_HORSE, BhModelLayers.PERCHERON_SADDLE, BhModelLayers.PERCHERON_CARPET,
                BhModelLayers.PERCHERON_ARMOR, BhModelLayers.PERCHERON_CHEST, BhTackTextures.PERCHERON));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.MEDIUM_SKELETON_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.MEDIUM_UNDEAD_HORSE, BhModelLayers.MEDIUM_SADDLE, BhModelLayers.MEDIUM_CARPET,
                BhModelLayers.MEDIUM_ARMOR, BhModelLayers.MEDIUM_CHEST, BhTackTextures.MEDIUM));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.SMALL_SKELETON_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.SMALL_UNDEAD_HORSE, BhModelLayers.SMALL_SADDLE, BhModelLayers.SMALL_CARPET,
                BhModelLayers.SMALL_ARMOR, BhModelLayers.SMALL_CHEST, BhTackTextures.SMALL));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.LARGE_ZOMBIE_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.LARGE_UNDEAD_HORSE, BhModelLayers.PERCHERON_SADDLE, BhModelLayers.PERCHERON_CARPET,
                BhModelLayers.PERCHERON_ARMOR, BhModelLayers.PERCHERON_CHEST, BhTackTextures.PERCHERON));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.MEDIUM_ZOMBIE_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.MEDIUM_UNDEAD_HORSE, BhModelLayers.MEDIUM_SADDLE, BhModelLayers.MEDIUM_CARPET,
                BhModelLayers.MEDIUM_ARMOR, BhModelLayers.MEDIUM_CHEST, BhTackTextures.MEDIUM));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.SMALL_ZOMBIE_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.SMALL_UNDEAD_HORSE, BhModelLayers.SMALL_SADDLE, BhModelLayers.SMALL_CARPET,
                BhModelLayers.SMALL_ARMOR, BhModelLayers.SMALL_CHEST, BhTackTextures.SMALL));
        for (List<EntityType<BhUndeadHorse>> kind : List.of(ModEntities.STRAYS, ModEntities.SCULKS,
                ModEntities.HUSKS, ModEntities.DROWNEDS)) {
            EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, kind.get(0), undead(
                    BhModelLayers.LARGE_UNDEAD_HORSE, BhModelLayers.PERCHERON_SADDLE, BhModelLayers.PERCHERON_CARPET,
                    BhModelLayers.PERCHERON_ARMOR, BhModelLayers.PERCHERON_CHEST, BhTackTextures.PERCHERON));
            EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, kind.get(1), undead(
                    BhModelLayers.MEDIUM_UNDEAD_HORSE, BhModelLayers.MEDIUM_SADDLE, BhModelLayers.MEDIUM_CARPET,
                    BhModelLayers.MEDIUM_ARMOR, BhModelLayers.MEDIUM_CHEST, BhTackTextures.MEDIUM));
            EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, kind.get(2), undead(
                    BhModelLayers.SMALL_UNDEAD_HORSE, BhModelLayers.SMALL_SADDLE, BhModelLayers.SMALL_CARPET,
                    BhModelLayers.SMALL_ARMOR, BhModelLayers.SMALL_CHEST, BhTackTextures.SMALL));
        }
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.ICELANDIC_HORSE, context ->
                new IcelandicHorseRenderer(context,
                        BhModelLayers.ICELANDIC_HORSE,
                        BhModelLayers.ICELANDIC_HORSE_BABY));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.FRIESIAN_HORSE, context ->
                new FriesianHorseRenderer(context,
                        BhModelLayers.FRIESIAN_HORSE,
                        BhModelLayers.FRIESIAN_HORSE_BABY));

        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.HAFLINGER_HORSE, HaflingerHorseRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.PRZEWALSKI_HORSE, PrzewalskiHorseRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.TARPAN_HORSE, TarpanHorseRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.GIGANTEUS_HORSE, context ->
                new GiganteusHorseRenderer(context,
                        BhModelLayers.GIGANTEUS_HORSE, BhModelLayers.GIGANTEUS_HORSE_BABY));

        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.ANDALUSIAN_DONKEY, context -> new DonkeyRenderer(context,
                BhModelLayers.ANDALUSIAN_DONKEY, BhModelLayers.ANDALUSIAN_DONKEY_BABY,
                BhModelLayers.ANDALUSIAN_DONKEY_SADDLE, BhModelLayers.ANDALUSIAN_DONKEY_SADDLE_BABY,
                BhModelLayers.ANDALUSIAN_DONKEY_CARPET, BhModelLayers.ANDALUSIAN_DONKEY_CARPET_BABY,
                BhModelLayers.ANDALUSIAN_DONKEY_ARMOR, BhModelLayers.ANDALUSIAN_DONKEY_ARMOR_BABY,
                BhModelLayers.ANDALUSIAN_DONKEY_CHEST, BhModelLayers.ANDALUSIAN_DONKEY_CHEST_BABY,
                BhTackTextures.ANDALUSIAN_DONKEY));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.ASINARA_DONKEY, context -> new DonkeyRenderer(context, AsinaraDonkeyModel::new,
                BhModelLayers.ASINARA_DONKEY, BhModelLayers.ASINARA_DONKEY_BABY,
                BhModelLayers.ASINARA_DONKEY_SADDLE, BhModelLayers.ASINARA_DONKEY_SADDLE_BABY,
                BhModelLayers.ASINARA_DONKEY_CARPET, BhModelLayers.ASINARA_DONKEY_CARPET_BABY,
                BhModelLayers.ASINARA_DONKEY_ARMOR, BhModelLayers.ASINARA_DONKEY_ARMOR_BABY,
                BhModelLayers.ASINARA_DONKEY_CHEST, BhModelLayers.ASINARA_DONKEY_CHEST_BABY,
                BhTackTextures.ASINARA_DONKEY));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.MAMMOTH_DONKEY, context -> new DonkeyRenderer(context, LargeDonkeyModel::new, BhModelLayers.MAMMOTH_DONKEY, BhModelLayers.MAMMOTH_DONKEY_BABY,
                BhModelLayers.MAMMOTH_DONKEY_SADDLE, BhModelLayers.MAMMOTH_DONKEY_SADDLE_BABY,
                BhModelLayers.MAMMOTH_DONKEY_CARPET, BhModelLayers.MAMMOTH_DONKEY_CARPET_BABY,
                BhModelLayers.MAMMOTH_DONKEY_ARMOR, BhModelLayers.MAMMOTH_DONKEY_ARMOR_BABY,
                BhModelLayers.MAMMOTH_DONKEY_CHEST, BhModelLayers.MAMMOTH_DONKEY_CHEST_BABY,
                BhTackTextures.MAMMOTH_DONKEY));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.MINIATURE_DONKEY, context -> new DonkeyRenderer(context, MiniatureDonkeyModel::new, BhModelLayers.MINIATURE_DONKEY, BhModelLayers.MINIATURE_DONKEY_BABY,
                BhModelLayers.MINIATURE_DONKEY_SADDLE, BhModelLayers.MINIATURE_DONKEY_SADDLE_BABY,
                BhModelLayers.MINIATURE_DONKEY_CARPET, BhModelLayers.MINIATURE_DONKEY_CARPET_BABY,
                BhModelLayers.MINIATURE_DONKEY_ARMOR, BhModelLayers.MINIATURE_DONKEY_ARMOR_BABY,
                BhModelLayers.MINIATURE_DONKEY_CHEST, BhModelLayers.MINIATURE_DONKEY_CHEST_BABY,
                BhTackTextures.MINIATURE_DONKEY));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.PEGA_DONKEY, context -> new DonkeyRenderer(context, LargeDonkeyModel::new, BhModelLayers.PEGA_DONKEY, BhModelLayers.PEGA_DONKEY_BABY,
                BhModelLayers.PEGA_DONKEY_SADDLE, BhModelLayers.PEGA_DONKEY_SADDLE_BABY,
                BhModelLayers.PEGA_DONKEY_CARPET, BhModelLayers.PEGA_DONKEY_CARPET_BABY,
                BhModelLayers.PEGA_DONKEY_ARMOR, BhModelLayers.PEGA_DONKEY_ARMOR_BABY,
                BhModelLayers.PEGA_DONKEY_CHEST, BhModelLayers.PEGA_DONKEY_CHEST_BABY,
                BhTackTextures.PEGA_DONKEY));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.POITOU_DONKEY, context -> new DonkeyRenderer(context, LargeDonkeyModel::new, BhModelLayers.POITOU_DONKEY, BhModelLayers.POITOU_DONKEY_BABY,
                BhModelLayers.POITOU_DONKEY_SADDLE, BhModelLayers.POITOU_DONKEY_SADDLE_BABY,
                BhModelLayers.POITOU_DONKEY_CARPET, BhModelLayers.POITOU_DONKEY_CARPET_BABY,
                BhModelLayers.POITOU_DONKEY_ARMOR, BhModelLayers.POITOU_DONKEY_ARMOR_BABY,
                BhModelLayers.POITOU_DONKEY_CHEST, BhModelLayers.POITOU_DONKEY_CHEST_BABY,
                BhTackTextures.POITOU_DONKEY));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.ZAMORANO_DONKEY, context -> new DonkeyRenderer(context,
                BhModelLayers.ZAMORANO_DONKEY, BhModelLayers.ZAMORANO_DONKEY_BABY,
                BhModelLayers.ZAMORANO_DONKEY_SADDLE, BhModelLayers.ZAMORANO_DONKEY_SADDLE_BABY,
                BhModelLayers.ZAMORANO_DONKEY_CARPET, BhModelLayers.ZAMORANO_DONKEY_CARPET_BABY,
                BhModelLayers.ZAMORANO_DONKEY_ARMOR, BhModelLayers.ZAMORANO_DONKEY_ARMOR_BABY,
                BhModelLayers.ZAMORANO_DONKEY_CHEST, BhModelLayers.ZAMORANO_DONKEY_CHEST_BABY,
                BhTackTextures.ZAMORANO_DONKEY));

        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.APPALOOSA_HORSE, context ->
                new MediumHorseRenderer<>(context, BhModelLayers.APPALOOSA_HORSE));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.THOROUGHBRED_HORSE, MediumHorseRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.AMERICAN_PAINT_HORSE, MediumHorseRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.ANDALUSIAN_HORSE, MediumHorseRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.MUSTANG_HORSE, MediumHorseRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.QUARTER_HORSE, MediumHorseRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.SMALL_MULE, ctx -> new MuleRenderer(ctx, 0));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.MEDIUM_MULE, ctx -> new MuleRenderer(ctx, 1));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.LARGE_MULE, ctx -> new MuleRenderer(ctx, 2));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.ARABIAN_HORSE, SmallHorseRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.MORGAN_HORSE, SmallHorseRenderer::new);

        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.PERCHERON_HORSE, context ->
                new PercheronHorseRenderer(context,
                        BhModelLayers.PERCHERON_HORSE,
                        BhModelLayers.PERCHERON_HORSE_BABY));

        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.SHIRE_HORSE, context ->
                new ShireHorseRenderer(context,
                        BhModelLayers.SHIRE_HORSE,
                        BhModelLayers.SHIRE_HORSE_BABY));

        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.BELGIAN_HORSE, context ->
                new BelgianHorseRenderer(context,
                        BhModelLayers.BELGIAN_HORSE,
                        BhModelLayers.BELGIAN_HORSE_BABY));

        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.CLYDESDALE_HORSE, context ->
                new ClydesdaleHorseRenderer(context,
                        BhModelLayers.CLYDESDALE_HORSE,
                        BhModelLayers.CLYDESDALE_HORSE_BABY));

        registerClientHandlers();
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
            icy.betterhorses.net.client.render.BhEquineGait.remove(entity.getId());
            icy.betterhorses.net.client.render.BhRiderMotion.remove(entity.getId());
            icy.betterhorses.net.client.render.BhRiderMotion.remove(icy.betterhorses.net.client.render.BhEquineGait.previewId(entity.getId()));
            if (entity instanceof net.minecraft.world.entity.animal.equine.AbstractHorse horse) {
                icy.betterhorses.net.client.render.HorseStabilizerAnimatable.remove(horse);
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
        ClientTickEvents.END_CLIENT_TICK.register(StagecoachCarry::tick);
        ItemTooltipCallback.EVENT.register((stack, ctx, flag, lines) -> {
            Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (!id.getNamespace().equals(IcysBetterHorses.MOD_ID) || lines.isEmpty()) {
                return;
            }
            String key = "item." + id.getNamespace() + "." + id.getPath() + ".tooltip";
            if (Language.getInstance().has(key)) {
                lines.add(1, Component.translatable(key).withStyle(ChatFormatting.GRAY));
            }
        });
    }

    private void registerClientHandlers() {
        ClientPlayNetworking.registerGlobalReceiver(HorseRosterSyncPayload.TYPE, (payload, context) ->
                context.client().execute(() -> ClientHorseRoster.setEntries(payload.entries())));

        ClientPlayNetworking.registerGlobalReceiver(HorseManageResultPayload.TYPE, (payload, context) ->
                context.client().execute(() -> ClientHorseRoster.onActionResult(
                        payload.horseId(),
                        HorseManageAction.fromId(payload.actionOrdinal()),
                        payload.success(),
                        payload.messageKey())));

        ClientPlayNetworking.registerGlobalReceiver(TrustSyncPayload.TYPE, (payload, context) ->
                context.client().execute(() -> ClientTrustCache.set(payload.trustingOwners())));

        ClientPlayNetworking.registerGlobalReceiver(HorseChargeShakePayload.TYPE, (payload, context) ->
                context.client().execute(ChargeShakeController::trigger));

        ClientPlayNetworking.registerGlobalReceiver(HorseJumpPayload.TYPE, (payload, context) ->
                context.client().execute(() -> {
                    if (context.client().level != null
                            && context.client().level.getEntity(payload.horseId()) instanceof AbstractHorse horse) {
                        IHorseData.of(horse).bh_cueJump();
                    }
                }));

        ClientPlayNetworking.registerGlobalReceiver(ConfigSyncPayload.TYPE, (payload, context) ->
                context.client().execute(() -> {
                    if (context.client().hasSingleplayerServer()) {
                        return;
                    }
                    BhConfig.adoptServer(payload.disabledFeatures(), payload.classAbilities(),
                            payload.breedAbilities(), payload.disabledAbilities(), payload.tuning(), payload.breedingFoods());
                }));

        ClientPlayNetworking.registerGlobalReceiver(TuningPayload.TYPE, (payload, context) ->
                context.client().execute(() -> {
                    if (context.client().hasSingleplayerServer()) {
                        return;
                    }
                    int warned = Tuning.apply(payload.files(), msg -> IcysBetterHorses.LOGGER.debug("[tuning] server {}", msg));
                    if (warned > 0) {
                        IcysBetterHorses.LOGGER.info("[tuning] server tuning had {} warnings", warned);
                    }
                    tookServerBreeds = true;
                }));

        ClientPlayNetworking.registerGlobalReceiver(BreedDataPayload.TYPE, (payload, context) ->
                context.client().execute(() -> {
                    if (context.client().hasSingleplayerServer()) {
                        return;
                    }
                    BhBreedData.replaceAll(payload.toMap());
                    tookServerBreeds = true;
                }));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> sendChargeChoice());

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            BhConfig.dropServer();
            if (tookServerBreeds) {
                BhBreedData.resetToBuiltIn();
                Tuning.reset();
                tookServerBreeds = false;
            }
            BhClientCaches.resetAll();
        });
    }

    private void onClientTick(Minecraft client) {
        HorseStabilizerSoundController.tick(client);
        if (client.player == null || client.level == null) return;

        boolean callClicked = false;
        while (CALL_KEY.consumeClick()) {
            callClicked = true;
        }
        boolean callKeyDown = CALL_KEY.isDown();
        if ((callClicked || callKeyDown) && !callKeyWasDown) {
            if (bh_anyHorseRoused(client)) {
                ClientPlayNetworking.send(new HorseRecallPayload());
            } else if (BhHorseKind.managed(client.player.getVehicle())
                    && client.player.getVehicle() instanceof AbstractHorse mount) {
                client.setScreenAndShow(new HorseInfoScreen(mount));
            } else {
                ClientPlayNetworking.send(new CallHorsePayload());
            }
        }
        callKeyWasDown = callKeyDown;

        while (RADIAL_KEY.consumeClick()) {
            bh_tryOpenRadial(client);
        }

        while (MANAGE_KEY.consumeClick()) {
            if (client.gui.screen() != null) continue;
            if (BhFeature.HORSE_MANAGEMENT.on()) {
                client.setScreenAndShow(new HorseRosterScreen());
            } else {
                client.gui.hud.setOverlayMessage(Component.translatable("message.icys-better-horses.manage.disabled"), false);
            }
        }

        while (GEAR_KEY.consumeClick()) {
            bh_shiftGear(client, 1);
        }

        while (GEAR_DOWN_KEY.consumeClick()) {
            bh_shiftGear(client, -1);
        }

        while (REAR_KEY.consumeClick()) {
            bh_tryRear(client);
        }

        while (CART_MENU_KEY.consumeClick()) {
            bh_tryOpenCart(client);
        }

        while (CHARGE_KEY.consumeClick()) {
            bh_toggleCharge(client);
        }
    }

    private static void bh_toggleCharge(Minecraft client) {
        if (!BhFeature.HORSE_COMBAT.on()
                || BhConfig.serverManaged() && !BhConfig.featureEnabled(BhFeature.HORSE_CHARGE)) {
            client.gui.chatListener().handleOverlay(
                    Component.translatable("message.icys-better-horses.charge.blocked"));
            return;
        }
        boolean on = !BhConfig.ownFeature(BhFeature.HORSE_CHARGE);
        BhConfig.setOwnFeature(BhFeature.HORSE_CHARGE, on);
        sendChargeChoice();
        client.gui.chatListener().handleOverlay(Component.translatable(on
                ? "message.icys-better-horses.charge.on"
                : "message.icys-better-horses.charge.off"));
    }

    public static void sendChargeChoice() {
        if (ClientPlayNetworking.canSend(BhChargePayload.TYPE)) {
            ClientPlayNetworking.send(new BhChargePayload(BhConfig.ownFeature(BhFeature.HORSE_CHARGE)));
        }
    }

    private static void bh_shiftGear(Minecraft client, int by) {
        LocalPlayer player = client.player;
        if (player == null || client.gui.screen() != null) {
            return;
        }
        if (!BhHorseKind.managed(player.getControlledVehicle())
                || !(player.getControlledVehicle() instanceof AbstractHorse horse)
                || horse.getControllingPassenger() != player) {
            return;
        }

        int gear = HorseGearController.INSTANCE.shift(horse, by);
        String gait = switch (gear) {
            case BhGears.WALK_GEAR -> "walk";
            case BhGears.TROT_GEAR -> horse instanceof IcelandicHorse ? "tolt" : "trot";
            case BhGears.CANTER_GEAR -> "canter";
            case BhGears.GALLOP_GEAR -> "gallop";
            default -> "halt";
        };
        client.gui.chatListener().handleOverlay(
                Component.translatable("message.icys-better-horses.gait." + gait));
    }

    private static void bh_tryRear(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.gui.screen() != null) {
            return;
        }

        AbstractHorse horse = BhHorseKind.managed(player.getControlledVehicle())
                && player.getControlledVehicle() instanceof AbstractHorse mount
                ? mount
                : bh_lookedAtHorse(player);
        if (horse == null) {
            return;
        }

        ClientPlayNetworking.send(new BhRearPayload(horse.getId()));
    }

    private static void bh_tryOpenCart(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.gui.screen() != null) {
            return;
        }

        Entity vehicle = player.getVehicle();
        Entity target = vehicle instanceof HorseCartEntity
                || vehicle instanceof AbstractHorse horse && IHorseData.of(horse).bh_hasCartGear()
                ? vehicle
                : bh_lookedAtCartTarget(player);
        if (target == null) {
            return;
        }

        ClientPlayNetworking.send(new CartMenuPayload(target.getId()));
    }

    private static @Nullable Entity bh_lookedAtCartTarget(LocalPlayer player) {
        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = eye.add(look.scale(RADIAL_REACH));
        AABB searchBox = player.getBoundingBox().expandTowards(look.scale(RADIAL_REACH)).inflate(1.0D);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                player, eye, end, searchBox,
                entity -> (entity instanceof HorseCartEntity || BhHorseKind.managed(entity))
                        && entity.isPickable(),
                RADIAL_REACH * RADIAL_REACH);
        return hit == null ? null : hit.getEntity();
    }

    private static boolean bh_anyHorseRoused(Minecraft client) {
        UUID self = client.player.getUUID();
        AABB box = client.player.getBoundingBox().inflate(BH_ROUSE_SCAN);
        for (AbstractHorse horse : client.level.getEntitiesOfClass(AbstractHorse.class, box)) {
            IHorseData data = IHorseData.of(horse);
            if (data.bh_getCombatState() != 0 && self.equals(data.bh_getOwner())) {
                return true;
            }
        }
        return false;
    }

    private static void bh_tryOpenRadial(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.gui.screen() != null) {
            return;
        }
        AbstractHorse horse = bh_lookedAtHorse(player);
        if (horse == null || !horse.isTamed()) {
            return;
        }
        UUID owner = IHorseData.of(horse).bh_getOwner();
        if (owner != null
                && !owner.equals(player.getUUID())
                && !ClientTrustCache.isTrustedBy(owner)) {
            return;
        }
        client.setScreenAndShow(new RadialMenuScreen(horse.getId()));
    }

    private static AbstractHorse bh_lookedAtHorse(LocalPlayer player) {
        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = eye.add(look.scale(RADIAL_REACH));
        AABB searchBox = player.getBoundingBox().expandTowards(look.scale(RADIAL_REACH)).inflate(1.0D);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                player, eye, end, searchBox,
                entity -> BhHorseKind.managed(entity) && entity.isPickable(),
                RADIAL_REACH * RADIAL_REACH);
        return hit != null && hit.getEntity() instanceof AbstractHorse horse ? horse : null;
    }
}
