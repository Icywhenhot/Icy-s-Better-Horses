package icy.betterhorses.net;

import icy.betterhorses.net.client.ChargeShakeController;
import icy.betterhorses.net.client.ClientHorseRoster;
import icy.betterhorses.net.client.ClientTrustCache;
import icy.betterhorses.net.client.HorseGearController;
import icy.betterhorses.net.client.HorseInfoScreen;
import icy.betterhorses.net.client.HorseRosterScreen;
import icy.betterhorses.net.client.HorseStabilizerSoundController;
import icy.betterhorses.net.client.RadialMenuScreen;
import icy.betterhorses.net.client.render.BhModelLayers;
import icy.betterhorses.net.client.render.DonkeyRenderer;
import icy.betterhorses.net.client.render.AsinaraDonkeyModel;
import icy.betterhorses.net.client.render.LargeDonkeyModel;
import icy.betterhorses.net.client.render.MiniatureDonkeyModel;
import icy.betterhorses.net.client.render.MuleRenderer;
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
import icy.betterhorses.net.network.BhRearPayload;
import icy.betterhorses.net.network.CartMenuPayload;
import icy.betterhorses.net.network.CallHorsePayload;
import icy.betterhorses.net.network.HorseRecallPayload;
import icy.betterhorses.net.network.HorseChargeShakePayload;
import icy.betterhorses.net.network.HorseJumpPayload;
import icy.betterhorses.net.network.HorseManageResultPayload;
import icy.betterhorses.net.network.HorseRosterSyncPayload;
import icy.betterhorses.net.network.BreedDataPayload;
import icy.betterhorses.net.network.ConfigSyncPayload;
import icy.betterhorses.net.network.BhChargePayload;
import icy.betterhorses.net.network.TrustSyncPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import icy.betterhorses.net.client.render.BanditRenderer;
import icy.betterhorses.net.client.render.CowboyGearGeometry;
import icy.betterhorses.net.client.HatIcons;
import icy.betterhorses.net.client.StagecoachCarry;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.item.DyeColor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.DyedItemColor;
import icy.betterhorses.net.client.BhHandbookPreview;
import icy.betterhorses.net.client.BhHandbookNotes;
import icy.lib.IcyBooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import icy.betterhorses.net.client.render.BhJumpClips;
import icy.betterhorses.net.client.render.BhBreedCarpets;
import icy.betterhorses.net.client.render.BhNamedCoats;
import icy.betterhorses.net.client.render.BhTackTextures;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import java.util.Map;
import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import icy.betterhorses.net.client.RiderPanel;
import icy.betterhorses.net.client.BhHudOverlay;
import icy.betterhorses.net.client.HorseDriveInput;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

import java.util.UUID;
import icy.betterhorses.net.network.TuningPayload;
import icy.betterhorses.net.tuning.Tuning;
import icy.betterhorses.net.client.BhClientCaches;

@Mod(value = IcysBetterHorses.MOD_ID, dist = Dist.CLIENT)
public class IcysBetterHorsesClient {

    private static final String CATEGORY = "key.categories.icys-better-horses";
    private static final double RADIAL_REACH = 12.0D;

    public static KeyMapping CALL_KEY;
    public static KeyMapping RADIAL_KEY;
    public static KeyMapping MANAGE_KEY;
    public static KeyMapping GEAR_KEY;
    public static KeyMapping GEAR_DOWN_KEY;
    public static KeyMapping REAR_KEY;
    public static KeyMapping FREE_LOOK_KEY;
    public static KeyMapping CART_MENU_KEY;
    public static KeyMapping RIDER_PANEL_KEY;
    public static KeyMapping CHARGE_KEY;

    private static final double BH_ROUSE_SCAN = 32.0D;

    private boolean callKeyWasDown = false;
    private static boolean tookServerBreeds = false;

    public IcysBetterHorsesClient(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::registerKeyMappings);
        modEventBus.addListener(this::registerRenderers);
        modEventBus.addListener(BhModelLayers::register);
        modEventBus.addListener(this::registerMenuScreens);
        modEventBus.addListener(this::registerItemColors);
        modEventBus.addListener((net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional event) -> {
            event.register(HatIcons.COWBOY_HAT);
            event.register(HatIcons.COWBOY_HAT_DYED);
            event.register(HatIcons.SOMBRERO);
        });
        modEventBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            ItemProperties.register(ModItems.PONCHO, ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "poncho_color"),
                    (stack, level, entity, seed) -> stack.getOrDefault(ModItems.PONCHO_COLOR, DyeColor.RED).getId() / 16.0F);
            for (Item item : new Item[]{ModItems.CHAPS, ModItems.COWBOY_BOOTS}) {
                ItemProperties.register(item, ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "dyed"),
                        (stack, level, entity, seed) -> stack.has(DataComponents.DYED_COLOR) ? 1.0F : 0.0F);
            }
        }));
        modEventBus.addListener(this::registerReloadListeners);
        NeoForge.EVENT_BUS.addListener(this::onItemTooltip);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, HorseDriveInput::onInputUpdate);
        BhHudOverlay.register();
        NeoForge.EVENT_BUS.addListener(this::onDisconnect);
        NeoForge.EVENT_BUS.addListener(this::onLogin);
        NeoForge.EVENT_BUS.addListener(this::onEntityLeave);
        NeoForge.EVENT_BUS.addListener(RiderPanel::onScreenInit);
        NeoForge.EVENT_BUS.addListener(RiderPanel::onKey);
        IcyBooks.preview(ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "breed_preview"), new BhHandbookPreview());
        IcyBooks.state(ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "stable_handbook"), BhHandbookPreview::stamps);
        IcyBooks.state(ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "stable_handbook"), BhBookmark::turn);
        IcyBooks.state(ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "stable_handbook"), BhHandbookNotes::fill);
        IcyBooks.zoom(ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "stable_handbook"), () -> BhConfig.bookSize() / 100.0);
        IcyBooks.action(ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "open_config"), () -> {
            Minecraft mc = Minecraft.getInstance();
            if (ModList.get().isLoaded("cloth_config")) {
                mc.setScreen(icy.betterhorses.net.client.BhConfigScreen.create(mc.screen));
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
        ).forEach((key, url) -> IcyBooks.action(ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "credits_" + key),
                () -> ConfirmLinkScreen.confirmLinkNow(Minecraft.getInstance().screen, url)));
        if (ModList.get().isLoaded("cloth_config")) {
            modContainer.registerExtensionPoint(IConfigScreenFactory.class,
                    (container, parent) -> icy.betterhorses.net.client.BhConfigScreen.create(parent));
        }

    }

    private void registerKeyMappings(RegisterKeyMappingsEvent event) {
        CALL_KEY = new KeyMapping(
                "key.icys-better-horses.call",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                CATEGORY);
        RADIAL_KEY = new KeyMapping(
                "key.icys-better-horses.radial",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                CATEGORY);
        MANAGE_KEY = new KeyMapping(
                "key.icys-better-horses.manage",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                CATEGORY);

        GEAR_KEY = new KeyMapping(
                "key.icys-better-horses.gear",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                CATEGORY);
        GEAR_DOWN_KEY = new KeyMapping(
                "key.icys-better-horses.gear_down",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_Z,
                CATEGORY);

        REAR_KEY = new KeyMapping(
                "key.icys-better-horses.rear",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                CATEGORY);

        FREE_LOOK_KEY = new KeyMapping(
                "key.icys-better-horses.free_look",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_CONTROL,
                CATEGORY);

        CART_MENU_KEY = new KeyMapping(
                "key.icys-better-horses.cart_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_ALT,
                CATEGORY);

        RIDER_PANEL_KEY = new KeyMapping(
                "key.icys-better-horses.rider_panel",
                KeyConflictContext.GUI,
                KeyModifier.CONTROL,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_E,
                CATEGORY);

        CHARGE_KEY = new KeyMapping(
                "key.icys-better-horses.charge",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                CATEGORY);

        event.register(CALL_KEY);
        event.register(RADIAL_KEY);
        event.register(MANAGE_KEY);
        event.register(GEAR_KEY);
        event.register(GEAR_DOWN_KEY);
        event.register(REAR_KEY);
        event.register(FREE_LOOK_KEY);
        event.register(CART_MENU_KEY);
        event.register(RIDER_PANEL_KEY);
        event.register(CHARGE_KEY);
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BANDIT, BanditRenderer::new);
        event.registerEntityRenderer(ModEntities.LARGE_SKELETON_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.LARGE_UNDEAD_HORSE, BhModelLayers.PERCHERON_SADDLE, BhModelLayers.PERCHERON_CARPET,
                BhModelLayers.PERCHERON_ARMOR, BhModelLayers.PERCHERON_CHEST, BhTackTextures.PERCHERON));
        event.registerEntityRenderer(ModEntities.MEDIUM_SKELETON_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.MEDIUM_UNDEAD_HORSE, BhModelLayers.MEDIUM_SADDLE, BhModelLayers.MEDIUM_CARPET,
                BhModelLayers.MEDIUM_ARMOR, BhModelLayers.MEDIUM_CHEST, BhTackTextures.MEDIUM));
        event.registerEntityRenderer(ModEntities.SMALL_SKELETON_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.SMALL_UNDEAD_HORSE, BhModelLayers.SMALL_SADDLE, BhModelLayers.SMALL_CARPET,
                BhModelLayers.SMALL_ARMOR, BhModelLayers.SMALL_CHEST, BhTackTextures.SMALL));
        event.registerEntityRenderer(ModEntities.LARGE_ZOMBIE_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.LARGE_UNDEAD_HORSE, BhModelLayers.PERCHERON_SADDLE, BhModelLayers.PERCHERON_CARPET,
                BhModelLayers.PERCHERON_ARMOR, BhModelLayers.PERCHERON_CHEST, BhTackTextures.PERCHERON));
        event.registerEntityRenderer(ModEntities.MEDIUM_ZOMBIE_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.MEDIUM_UNDEAD_HORSE, BhModelLayers.MEDIUM_SADDLE, BhModelLayers.MEDIUM_CARPET,
                BhModelLayers.MEDIUM_ARMOR, BhModelLayers.MEDIUM_CHEST, BhTackTextures.MEDIUM));
        event.registerEntityRenderer(ModEntities.SMALL_ZOMBIE_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.SMALL_UNDEAD_HORSE, BhModelLayers.SMALL_SADDLE, BhModelLayers.SMALL_CARPET,
                BhModelLayers.SMALL_ARMOR, BhModelLayers.SMALL_CHEST, BhTackTextures.SMALL));
        for (List<EntityType<BhUndeadHorse>> kind : List.of(ModEntities.STRAYS, ModEntities.SCULKS,
                ModEntities.HUSKS, ModEntities.DROWNEDS)) {
            event.registerEntityRenderer(kind.get(0), context -> new UndeadHorseRenderer(context,
                    BhModelLayers.LARGE_UNDEAD_HORSE, BhModelLayers.PERCHERON_SADDLE, BhModelLayers.PERCHERON_CARPET,
                    BhModelLayers.PERCHERON_ARMOR, BhModelLayers.PERCHERON_CHEST, BhTackTextures.PERCHERON));
            event.registerEntityRenderer(kind.get(1), context -> new UndeadHorseRenderer(context,
                    BhModelLayers.MEDIUM_UNDEAD_HORSE, BhModelLayers.MEDIUM_SADDLE, BhModelLayers.MEDIUM_CARPET,
                    BhModelLayers.MEDIUM_ARMOR, BhModelLayers.MEDIUM_CHEST, BhTackTextures.MEDIUM));
            event.registerEntityRenderer(kind.get(2), context -> new UndeadHorseRenderer(context,
                    BhModelLayers.SMALL_UNDEAD_HORSE, BhModelLayers.SMALL_SADDLE, BhModelLayers.SMALL_CARPET,
                    BhModelLayers.SMALL_ARMOR, BhModelLayers.SMALL_CHEST, BhTackTextures.SMALL));
        }
        event.registerEntityRenderer(ModEntities.HORSE_CART, HorseCartRenderer::new);
        event.registerEntityRenderer(ModEntities.ICELANDIC_HORSE, context ->
                new IcelandicHorseRenderer(context,
                        BhModelLayers.ICELANDIC_HORSE,
                        BhModelLayers.ICELANDIC_HORSE_BABY));
        event.registerEntityRenderer(ModEntities.FRIESIAN_HORSE, context ->
                new FriesianHorseRenderer(context,
                        BhModelLayers.FRIESIAN_HORSE,
                        BhModelLayers.FRIESIAN_HORSE_BABY));

        event.registerEntityRenderer(ModEntities.HAFLINGER_HORSE, HaflingerHorseRenderer::new);
        event.registerEntityRenderer(ModEntities.PRZEWALSKI_HORSE, PrzewalskiHorseRenderer::new);
        event.registerEntityRenderer(ModEntities.TARPAN_HORSE, TarpanHorseRenderer::new);
        event.registerEntityRenderer(ModEntities.GIGANTEUS_HORSE, context ->
                new GiganteusHorseRenderer(context,
                        BhModelLayers.GIGANTEUS_HORSE, BhModelLayers.GIGANTEUS_HORSE_BABY));

        event.registerEntityRenderer(ModEntities.ANDALUSIAN_DONKEY, context -> new DonkeyRenderer(context,
                BhModelLayers.ANDALUSIAN_DONKEY, BhModelLayers.ANDALUSIAN_DONKEY_BABY,
                BhModelLayers.ANDALUSIAN_DONKEY_SADDLE, BhModelLayers.ANDALUSIAN_DONKEY_SADDLE_BABY,
                BhModelLayers.ANDALUSIAN_DONKEY_CARPET, BhModelLayers.ANDALUSIAN_DONKEY_CARPET_BABY,
                BhModelLayers.ANDALUSIAN_DONKEY_ARMOR, BhModelLayers.ANDALUSIAN_DONKEY_ARMOR_BABY,
                BhModelLayers.ANDALUSIAN_DONKEY_CHEST, BhModelLayers.ANDALUSIAN_DONKEY_CHEST_BABY,
                BhTackTextures.ANDALUSIAN_DONKEY));
        event.registerEntityRenderer(ModEntities.ASINARA_DONKEY, context -> new DonkeyRenderer(context, AsinaraDonkeyModel::new,
                BhModelLayers.ASINARA_DONKEY, BhModelLayers.ASINARA_DONKEY_BABY,
                BhModelLayers.ASINARA_DONKEY_SADDLE, BhModelLayers.ASINARA_DONKEY_SADDLE_BABY,
                BhModelLayers.ASINARA_DONKEY_CARPET, BhModelLayers.ASINARA_DONKEY_CARPET_BABY,
                BhModelLayers.ASINARA_DONKEY_ARMOR, BhModelLayers.ASINARA_DONKEY_ARMOR_BABY,
                BhModelLayers.ASINARA_DONKEY_CHEST, BhModelLayers.ASINARA_DONKEY_CHEST_BABY,
                BhTackTextures.ASINARA_DONKEY));
        event.registerEntityRenderer(ModEntities.MAMMOTH_DONKEY, context -> new DonkeyRenderer(context,
                LargeDonkeyModel::new, BhModelLayers.MAMMOTH_DONKEY, BhModelLayers.MAMMOTH_DONKEY_BABY,
                BhModelLayers.MAMMOTH_DONKEY_SADDLE, BhModelLayers.MAMMOTH_DONKEY_SADDLE_BABY,
                BhModelLayers.MAMMOTH_DONKEY_CARPET, BhModelLayers.MAMMOTH_DONKEY_CARPET_BABY,
                BhModelLayers.MAMMOTH_DONKEY_ARMOR, BhModelLayers.MAMMOTH_DONKEY_ARMOR_BABY,
                BhModelLayers.MAMMOTH_DONKEY_CHEST, BhModelLayers.MAMMOTH_DONKEY_CHEST_BABY,
                BhTackTextures.MAMMOTH_DONKEY));
        event.registerEntityRenderer(ModEntities.MINIATURE_DONKEY, context -> new DonkeyRenderer(context,
                MiniatureDonkeyModel::new, BhModelLayers.MINIATURE_DONKEY, BhModelLayers.MINIATURE_DONKEY_BABY,
                BhModelLayers.MINIATURE_DONKEY_SADDLE, BhModelLayers.MINIATURE_DONKEY_SADDLE_BABY,
                BhModelLayers.MINIATURE_DONKEY_CARPET, BhModelLayers.MINIATURE_DONKEY_CARPET_BABY,
                BhModelLayers.MINIATURE_DONKEY_ARMOR, BhModelLayers.MINIATURE_DONKEY_ARMOR_BABY,
                BhModelLayers.MINIATURE_DONKEY_CHEST, BhModelLayers.MINIATURE_DONKEY_CHEST_BABY,
                BhTackTextures.MINIATURE_DONKEY));
        event.registerEntityRenderer(ModEntities.PEGA_DONKEY, context -> new DonkeyRenderer(context,
                LargeDonkeyModel::new, BhModelLayers.PEGA_DONKEY, BhModelLayers.PEGA_DONKEY_BABY,
                BhModelLayers.PEGA_DONKEY_SADDLE, BhModelLayers.PEGA_DONKEY_SADDLE_BABY,
                BhModelLayers.PEGA_DONKEY_CARPET, BhModelLayers.PEGA_DONKEY_CARPET_BABY,
                BhModelLayers.PEGA_DONKEY_ARMOR, BhModelLayers.PEGA_DONKEY_ARMOR_BABY,
                BhModelLayers.PEGA_DONKEY_CHEST, BhModelLayers.PEGA_DONKEY_CHEST_BABY,
                BhTackTextures.PEGA_DONKEY));
        event.registerEntityRenderer(ModEntities.POITOU_DONKEY, context -> new DonkeyRenderer(context,
                LargeDonkeyModel::new, BhModelLayers.POITOU_DONKEY, BhModelLayers.POITOU_DONKEY_BABY,
                BhModelLayers.POITOU_DONKEY_SADDLE, BhModelLayers.POITOU_DONKEY_SADDLE_BABY,
                BhModelLayers.POITOU_DONKEY_CARPET, BhModelLayers.POITOU_DONKEY_CARPET_BABY,
                BhModelLayers.POITOU_DONKEY_ARMOR, BhModelLayers.POITOU_DONKEY_ARMOR_BABY,
                BhModelLayers.POITOU_DONKEY_CHEST, BhModelLayers.POITOU_DONKEY_CHEST_BABY,
                BhTackTextures.POITOU_DONKEY));
        event.registerEntityRenderer(ModEntities.ZAMORANO_DONKEY, context -> new DonkeyRenderer(context,
                BhModelLayers.ZAMORANO_DONKEY, BhModelLayers.ZAMORANO_DONKEY_BABY,
                BhModelLayers.ZAMORANO_DONKEY_SADDLE, BhModelLayers.ZAMORANO_DONKEY_SADDLE_BABY,
                BhModelLayers.ZAMORANO_DONKEY_CARPET, BhModelLayers.ZAMORANO_DONKEY_CARPET_BABY,
                BhModelLayers.ZAMORANO_DONKEY_ARMOR, BhModelLayers.ZAMORANO_DONKEY_ARMOR_BABY,
                BhModelLayers.ZAMORANO_DONKEY_CHEST, BhModelLayers.ZAMORANO_DONKEY_CHEST_BABY,
                BhTackTextures.ZAMORANO_DONKEY));

        event.registerEntityRenderer(ModEntities.APPALOOSA_HORSE, context ->
                new MediumHorseRenderer<>(context, BhModelLayers.APPALOOSA_HORSE));
        event.registerEntityRenderer(ModEntities.THOROUGHBRED_HORSE, MediumHorseRenderer::new);
        event.registerEntityRenderer(ModEntities.AMERICAN_PAINT_HORSE, MediumHorseRenderer::new);
        event.registerEntityRenderer(ModEntities.ANDALUSIAN_HORSE, MediumHorseRenderer::new);
        event.registerEntityRenderer(ModEntities.MUSTANG_HORSE, MediumHorseRenderer::new);
        event.registerEntityRenderer(ModEntities.QUARTER_HORSE, MediumHorseRenderer::new);
        for (int i = 0; i < ModEntities.MULES.size(); i++) {
            int size = i;
            event.registerEntityRenderer(ModEntities.MULES.get(i), ctx -> new MuleRenderer(ctx, size));
        }
        event.registerEntityRenderer(ModEntities.ARABIAN_HORSE, SmallHorseRenderer::new);
        event.registerEntityRenderer(ModEntities.MORGAN_HORSE, SmallHorseRenderer::new);

        event.registerEntityRenderer(ModEntities.PERCHERON_HORSE, context ->
                new PercheronHorseRenderer(context,
                        BhModelLayers.PERCHERON_HORSE,
                        BhModelLayers.PERCHERON_HORSE_BABY));

        event.registerEntityRenderer(ModEntities.SHIRE_HORSE, context ->
                new ShireHorseRenderer(context,
                        BhModelLayers.SHIRE_HORSE,
                        BhModelLayers.SHIRE_HORSE_BABY));

        event.registerEntityRenderer(ModEntities.BELGIAN_HORSE, context ->
                new BelgianHorseRenderer(context,
                        BhModelLayers.BELGIAN_HORSE,
                        BhModelLayers.BELGIAN_HORSE_BABY));

        event.registerEntityRenderer(ModEntities.CLYDESDALE_HORSE, context ->
                new ClydesdaleHorseRenderer(context,
                        BhModelLayers.CLYDESDALE_HORSE,
                        BhModelLayers.CLYDESDALE_HORSE_BABY));
    }

    private void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.CART, CartScreen::new);
    }

    private void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> {
            BhTackTextures.clearCache();
            BhNamedCoats.clearCache();
            BhBreedCarpets.clearCache();
            BhJumpClips.load(manager);
            RigAssets.load(manager);
        });
    }

    private void onItemTooltip(ItemTooltipEvent event) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        List<Component> lines = event.getToolTip();
        if (!id.getNamespace().equals(IcysBetterHorses.RESOURCE_NAMESPACE) || lines.isEmpty()) {
            return;
        }
        String key = "item." + id.getNamespace() + "." + id.getPath() + ".tooltip";
        if (Language.getInstance().has(key)) {
            lines.add(1, Component.translatable(key).withStyle(ChatFormatting.GRAY));
        }
    }

    private static ItemColor dyed(int undyed) {
        return (stack, tintIndex) -> tintIndex == 0 ? DyedItemColor.getOrDefault(stack, undyed) : -1;
    }

    private void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> -1, ModItems.BANDIT_SPAWN_EGG);
        event.register(dyed(0xFF402D21), ModItems.COWBOY_HAT);
        event.register(dyed(0xFF000000 | CowboyGearGeometry.CHAPS_UNDYED), ModItems.CHAPS);
        event.register(dyed(0xFF000000 | CowboyGearGeometry.COWBOY_BOOTS_UNDYED), ModItems.COWBOY_BOOTS);
        event.register((stack, layer) -> -1,
                ModItems.BREED_SPAWN_EGGS.toArray(new Item[0]));
        event.register((stack, layer) -> -1,
                ModItems.UNDEAD_VARIANT_EGGS.toArray(new Item[0]));
        event.register((stack, layer) -> -1,
                Items.SKELETON_HORSE_SPAWN_EGG, Items.ZOMBIE_HORSE_SPAWN_EGG, Items.MULE_SPAWN_EGG);
    }

    public static void receiveHorseRoster(HorseRosterSyncPayload payload) {
        ClientHorseRoster.setEntries(payload.entries());
    }

    public static void receiveManageResult(HorseManageResultPayload payload) {
        ClientHorseRoster.onActionResult(
                payload.horseId(),
                HorseManageAction.fromId(payload.actionOrdinal()),
                payload.success(),
                payload.messageKey());
    }

    public static void receiveTrust(TrustSyncPayload payload) {
        ClientTrustCache.set(payload.trustingOwners());
    }

    public static void receiveChargeShake(HorseChargeShakePayload payload) {
        ChargeShakeController.trigger();
    }

    public static void receiveJump(HorseJumpPayload payload) {
        Minecraft client = Minecraft.getInstance();
        if (client.level != null
                && client.level.getEntity(payload.horseId()) instanceof AbstractHorse horse
                && horse.getControllingPassenger() != client.player) {
            IHorseData.of(horse).bh_cueJump();
        }
    }

    public static void receiveConfig(ConfigSyncPayload payload) {
        if (Minecraft.getInstance().hasSingleplayerServer()) return;
        BhConfig.adoptServer(payload.disabledFeatures(), payload.classAbilities(),
                payload.breedAbilities(), payload.disabledAbilities(), payload.tuning(), payload.breedingFoods());
    }

    public static void receiveBreeds(BreedDataPayload payload) {
        if (Minecraft.getInstance().hasSingleplayerServer()) return;
        BhBreedData.replaceAll(payload.toMap());
        tookServerBreeds = true;
    }

    public static void receiveTuning(TuningPayload payload) {
        if (Minecraft.getInstance().hasSingleplayerServer()) return;
        int warned = Tuning.apply(payload.files(), msg -> IcysBetterHorses.LOGGER.debug("[tuning] server {}", msg));
        if (warned > 0) {
            IcysBetterHorses.LOGGER.info("[tuning] server tuning had {} warnings", warned);
        }
        tookServerBreeds = true;
    }

    private void onDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        BhConfig.dropServer();
        if (tookServerBreeds) {
            BhBreedData.resetToBuiltIn();
            Tuning.reset();
            tookServerBreeds = false;
        }
        BhClientCaches.resetAll();
    }

    private void onEntityLeave(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide()) return;
        Entity entity = event.getEntity();
        int previewId = icy.betterhorses.net.client.render.BhHorseRenderState.previewId(entity.getId());
        icy.betterhorses.net.client.render.BhEquineGait.remove(entity.getId());
        icy.betterhorses.net.client.render.BhEquineGait.remove(previewId);
        icy.betterhorses.net.client.render.BhRiderMotion.remove(entity.getId());
        icy.betterhorses.net.client.render.BhRiderMotion.remove(previewId);
        icy.betterhorses.net.client.render.BhHorseRenderState.remove(entity.getId());
        if (entity instanceof AbstractHorse horse) {
            icy.betterhorses.net.client.render.HorseStabilizerAnimatable.remove(horse);
        }
    }

    private void onClientTick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        StagecoachCarry.tick(client);
        HorseStabilizerSoundController.tick(client);
        if (client.player == null || client.level == null) return;
        icy.betterhorses.net.client.render.HoofBeats.tick(client);

        boolean callClicked = false;
        while (CALL_KEY.consumeClick()) {
            callClicked = true;
        }
        boolean callKeyDown = CALL_KEY.isDown();
        if ((callClicked || callKeyDown) && !callKeyWasDown) {
            if (bh_anyHorseRoused(client)) {
                PacketDistributor.sendToServer(new HorseRecallPayload());
            } else if (BhHorseKind.managed(client.player.getVehicle())
                    && client.player.getVehicle() instanceof AbstractHorse mount) {
                client.setScreen(new HorseInfoScreen(mount));
            } else {
                PacketDistributor.sendToServer(new CallHorsePayload());
            }
        }
        callKeyWasDown = callKeyDown;

        while (RADIAL_KEY.consumeClick()) {
            bh_tryOpenRadial(client);
        }

        while (MANAGE_KEY.consumeClick()) {
            if (client.screen != null) {
                continue;
            }
            if (BhFeature.HORSE_MANAGEMENT.on()) {
                client.setScreen(new HorseRosterScreen());
            } else {
                client.gui.setOverlayMessage(
                        Component.translatable("message.icys-better-horses.manage.disabled"), false);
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
            client.gui.setOverlayMessage(Component.translatable("message.icys-better-horses.charge.blocked"), false);
            return;
        }
        boolean on = !BhConfig.ownFeature(BhFeature.HORSE_CHARGE);
        BhConfig.setOwnFeature(BhFeature.HORSE_CHARGE, on);
        sendChargeChoice();
        client.gui.setOverlayMessage(Component.translatable(on
                ? "message.icys-better-horses.charge.on"
                : "message.icys-better-horses.charge.off"), false);
    }

    public static void sendChargeChoice() {
        if (Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(new BhChargePayload(BhConfig.ownFeature(BhFeature.HORSE_CHARGE)));
        }
    }

    private void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        sendChargeChoice();
    }

    private static void bh_shiftGear(Minecraft client, int by) {
        LocalPlayer player = client.player;
        if (player == null || client.screen != null) {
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
        client.gui.setOverlayMessage(Component.translatable("message.icys-better-horses.gait." + gait), false);
    }

    private static void bh_tryRear(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.screen != null) {
            return;
        }

        AbstractHorse horse = BhHorseKind.managed(player.getControlledVehicle())
                && player.getControlledVehicle() instanceof AbstractHorse mount
                ? mount
                : bh_lookedAtHorse(player);
        if (horse == null) {
            return;
        }

        PacketDistributor.sendToServer(new BhRearPayload(horse.getId()));
    }

    private static void bh_tryOpenCart(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.screen != null) {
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

        PacketDistributor.sendToServer(new CartMenuPayload(target.getId()));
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
        if (player == null || client.screen != null) {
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
        client.setScreen(new RadialMenuScreen(horse.getId()));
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
