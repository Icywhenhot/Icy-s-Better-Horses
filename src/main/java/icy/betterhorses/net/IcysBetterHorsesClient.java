package icy.betterhorses.net;

import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import icy.betterhorses.net.client.BhHandbookPreview;
import icy.betterhorses.net.client.BhHandbookNotes;
import icy.betterhorses.net.client.render.AsinaraDonkeyModel;
import icy.betterhorses.net.client.render.rig.RigAssets;
import icy.lib.IcyBooks;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import icy.betterhorses.net.client.BhConfigScreen;
import icy.betterhorses.net.client.render.GiganteusHorseRenderer;
import icy.betterhorses.net.client.render.PrzewalskiHorseRenderer;
import icy.betterhorses.net.client.render.TarpanHorseRenderer;
import icy.betterhorses.net.client.render.DonkeyRenderer;
import icy.betterhorses.net.client.render.LargeDonkeyModel;
import icy.betterhorses.net.client.render.MiniatureDonkeyModel;
import icy.betterhorses.net.client.render.UndeadHorseRenderer;
import icy.betterhorses.net.client.render.MuleRenderer;
import icy.betterhorses.net.network.TuningPayload;
import icy.betterhorses.net.tuning.Tuning;
import net.minecraft.world.item.Items;
import java.util.List;
import icy.betterhorses.net.client.render.BhJumpClips;
import icy.betterhorses.net.client.render.BhBreedCarpets;
import icy.betterhorses.net.client.render.BhNamedCoats;
import icy.betterhorses.net.client.render.BhTackTextures;
import com.mojang.blaze3d.platform.InputConstants;
import icy.betterhorses.net.client.BhClientCaches;
import icy.betterhorses.net.client.CartScreen;
import icy.betterhorses.net.client.ChargeShakeController;
import icy.betterhorses.net.client.ClientHorseRoster;
import icy.betterhorses.net.client.ClientTrustCache;
import icy.betterhorses.net.client.BhHorseHud;
import icy.betterhorses.net.client.HorseGearController;
import icy.betterhorses.net.client.HorseInfoScreen;
import icy.betterhorses.net.client.HorseRosterScreen;
import icy.betterhorses.net.client.HorseStabilizerSoundController;
import icy.betterhorses.net.client.RadialMenuScreen;
import icy.betterhorses.net.client.render.BanditRenderer;
import icy.betterhorses.net.client.render.CowboyGearRenderer;
import icy.betterhorses.net.client.render.BelgianHorseRenderer;
import icy.betterhorses.net.client.render.BhClientHorseUnload;
import icy.betterhorses.net.client.render.BhModelLayers;
import icy.betterhorses.net.client.render.ClydesdaleHorseRenderer;
import icy.betterhorses.net.client.render.FriesianHorseRenderer;
import icy.betterhorses.net.client.render.HaflingerHorseRenderer;
import icy.betterhorses.net.client.render.HorseCartRenderer;
import icy.betterhorses.net.client.render.HorseStabilizerAnimatable;
import icy.betterhorses.net.client.render.IcelandicHorseRenderer;
import icy.betterhorses.net.client.render.MediumHorseRenderer;
import icy.betterhorses.net.client.render.PercheronHorseRenderer;
import icy.betterhorses.net.client.render.ShireHorseRenderer;
import icy.betterhorses.net.client.render.SmallHorseRenderer;
import icy.betterhorses.net.entity.HorseCartEntity;
import icy.betterhorses.net.entity.IcelandicHorse;
import icy.betterhorses.net.network.BhRearPayload;
import icy.betterhorses.net.network.BreedDataPayload;
import icy.betterhorses.net.network.CallHorsePayload;
import icy.betterhorses.net.network.CartMenuPayload;
import icy.betterhorses.net.network.ConfigSyncPayload;
import icy.betterhorses.net.network.HorseChargeShakePayload;
import icy.betterhorses.net.network.HorseJumpPayload;
import icy.betterhorses.net.network.HorseManageResultPayload;
import icy.betterhorses.net.network.HorseRecallPayload;
import icy.betterhorses.net.network.HorseRosterSyncPayload;
import icy.betterhorses.net.network.TrustSyncPayload;
import icy.betterhorses.net.network.BhChargePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import icy.betterhorses.net.client.RiderPanel;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import icy.betterhorses.net.item.Poncho;
import icy.betterhorses.net.client.HatIcons;
import icy.betterhorses.net.client.StagecoachCarry;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.UUID;

public final class IcysBetterHorsesClient implements ClientModInitializer {

    private static boolean tookServerBreeds = false;

    private static final String KEY_CATEGORY = "key.categories.icys-better-horses";
    private static final double RADIAL_REACH = 12.0D;

    private static final double REACH = 12.0D;
    private static final double ROUSE_SCAN = 32.0D;

    private static boolean callKeyWasDown = false;

    public static final KeyMapping CALL_KEY = new KeyMapping(
            "key.icys-better-horses.call",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_P,
            KEY_CATEGORY);

    public static final KeyMapping RADIAL_KEY = new KeyMapping(
            "key.icys-better-horses.radial",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            KEY_CATEGORY);

    public static final KeyMapping MANAGE_KEY = new KeyMapping(
            "key.icys-better-horses.manage",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            KEY_CATEGORY);

    public static final KeyMapping GEAR_KEY = new KeyMapping(
            "key.icys-better-horses.gear",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            KEY_CATEGORY);

    public static final KeyMapping GEAR_DOWN_KEY = new KeyMapping(
            "key.icys-better-horses.gear_down",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Z,
            KEY_CATEGORY);

    public static final KeyMapping REAR_KEY = new KeyMapping(
            "key.icys-better-horses.rear",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            KEY_CATEGORY);

    public static final KeyMapping FREE_LOOK_KEY = new KeyMapping(
            "key.icys-better-horses.free_look",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_CONTROL,
            KEY_CATEGORY);

    public static final KeyMapping CART_MENU_KEY = new KeyMapping(
            "key.icys-better-horses.cart_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_ALT,
            KEY_CATEGORY);

    public static final KeyMapping CHARGE_KEY = new KeyMapping(
            "key.icys-better-horses.charge",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            KEY_CATEGORY);

    @Override
    public void onInitializeClient() {
        BhNetworking.registerClient();
        registerKeyMappings();
        registerRenderers();
        BhModelLayers.register();
        MenuScreens.register(ModMenus.CART, CartScreen::new);
        registerItemColors();
        CowboyGearRenderer.register();
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.SADDLE_RACK, RenderType.cutout());
        ItemProperties.register(ModItems.PONCHO, new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "poncho_color"),
                (stack, level, entity, seed) -> Poncho.color(stack).getId() / 16.0F);
        ModelLoadingPlugin.register(context -> context.addModels(HatIcons.COWBOY_HAT, HatIcons.SOMBRERO));
        ClientTickEvents.END_CLIENT_TICK.register(IcysBetterHorsesClient::onClientTick);
        ClientTickEvents.END_CLIENT_TICK.register(StagecoachCarry::tick);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> sendChargeChoice());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> onDisconnect());
        ClientEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
            BhClientHorseUnload.handle(entity.getId());
            if (entity instanceof AbstractHorse horse) {
                HorseStabilizerAnimatable.remove(horse);
            }
        });
        HudRenderCallback.EVENT.register((gfx, delta) -> BhHorseHud.render(gfx));
        RiderPanel.register();
        IcyBooks.preview(new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "breed_preview"), new BhHandbookPreview());
        IcyBooks.state(new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "stable_handbook"), BhHandbookPreview::stamps);
        IcyBooks.state(new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "stable_handbook"), BhHandbookNotes::fill);
        IcyBooks.action(new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "open_config"), () -> {
            Minecraft mc = Minecraft.getInstance();
            if (FabricLoader.getInstance().isModLoaded("cloth-config")) {
                mc.setScreen(BhConfigScreen.create(mc.screen));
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
        ).forEach((key, url) -> IcyBooks.action(new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "credits_" + key),
                () -> ConfirmLinkScreen.confirmLinkNow(url, Minecraft.getInstance().screen, true)));
        ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (!id.getNamespace().equals(IcysBetterHorses.RESOURCE_NAMESPACE) || lines.isEmpty()) {
                return;
            }
            String key = "item." + id.getNamespace() + "." + id.getPath() + ".tooltip";
            if (Language.getInstance().has(key)) {
                lines.add(1, Component.translatable(key).withStyle(ChatFormatting.GRAY));
            }
        });
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                new SimpleSynchronousResourceReloadListener() {
                    @Override
                    public ResourceLocation getFabricId() {
                        return new ResourceLocation(IcysBetterHorses.RESOURCE_NAMESPACE, "client_caches");
                    }

                    @Override
                    public void onResourceManagerReload(ResourceManager manager) {
                        BhTackTextures.clearCache();
                        BhNamedCoats.clearCache();
                        BhBreedCarpets.clearCache();
                        BhJumpClips.load(manager);
                        RigAssets.load(manager);
                    }
                });
    }

    private static void registerKeyMappings() {
        KeyBindingHelper.registerKeyBinding(CALL_KEY);
        KeyBindingHelper.registerKeyBinding(RADIAL_KEY);
        KeyBindingHelper.registerKeyBinding(MANAGE_KEY);
        KeyBindingHelper.registerKeyBinding(GEAR_KEY);
        KeyBindingHelper.registerKeyBinding(GEAR_DOWN_KEY);
        KeyBindingHelper.registerKeyBinding(REAR_KEY);
        KeyBindingHelper.registerKeyBinding(FREE_LOOK_KEY);
        KeyBindingHelper.registerKeyBinding(CART_MENU_KEY);
        KeyBindingHelper.registerKeyBinding(CHARGE_KEY);
    }

    private static void registerItemColors() {
        for (Item egg : ModItems.BREED_SPAWN_EGGS) {
            ColorProviderRegistry.ITEM.register((stack, layer) -> -1, egg);
        }
        ColorProviderRegistry.ITEM.register((stack, layer) -> -1, Items.SKELETON_HORSE_SPAWN_EGG,
                Items.ZOMBIE_HORSE_SPAWN_EGG, Items.MULE_SPAWN_EGG, ModItems.BANDIT_SPAWN_EGG);
        ColorProviderRegistry.ITEM.register(dyed(), ModItems.COWBOY_HAT, ModItems.CHAPS, ModItems.COWBOY_BOOTS);
    }

    private static ItemColor dyed() {
        return (stack, layer) -> layer == 0 ? 0xFF000000 | ((DyeableLeatherItem) stack.getItem()).getColor(stack) : -1;
    }

    private static void registerRenderers() {
        EntityRendererRegistry.register(ModEntities.HORSE_CART, HorseCartRenderer::new);
        EntityRendererRegistry.register(ModEntities.BANDIT, BanditRenderer::new);
        EntityRendererRegistry.register(ModEntities.LARGE_SKELETON_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.LARGE_UNDEAD_HORSE, BhModelLayers.PERCHERON_SADDLE, BhModelLayers.PERCHERON_CARPET,
                BhModelLayers.PERCHERON_ARMOR, BhModelLayers.PERCHERON_CHEST, BhTackTextures.PERCHERON));
        EntityRendererRegistry.register(ModEntities.MEDIUM_SKELETON_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.MEDIUM_UNDEAD_HORSE, BhModelLayers.MEDIUM_SADDLE, BhModelLayers.MEDIUM_CARPET,
                BhModelLayers.MEDIUM_ARMOR, BhModelLayers.MEDIUM_CHEST, BhTackTextures.MEDIUM));
        EntityRendererRegistry.register(ModEntities.SMALL_SKELETON_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.SMALL_UNDEAD_HORSE, BhModelLayers.SMALL_SADDLE, BhModelLayers.SMALL_CARPET,
                BhModelLayers.SMALL_ARMOR, BhModelLayers.SMALL_CHEST, BhTackTextures.SMALL));
        EntityRendererRegistry.register(ModEntities.LARGE_ZOMBIE_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.LARGE_UNDEAD_HORSE, BhModelLayers.PERCHERON_SADDLE, BhModelLayers.PERCHERON_CARPET,
                BhModelLayers.PERCHERON_ARMOR, BhModelLayers.PERCHERON_CHEST, BhTackTextures.PERCHERON));
        EntityRendererRegistry.register(ModEntities.MEDIUM_ZOMBIE_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.MEDIUM_UNDEAD_HORSE, BhModelLayers.MEDIUM_SADDLE, BhModelLayers.MEDIUM_CARPET,
                BhModelLayers.MEDIUM_ARMOR, BhModelLayers.MEDIUM_CHEST, BhTackTextures.MEDIUM));
        EntityRendererRegistry.register(ModEntities.SMALL_ZOMBIE_HORSE, context -> new UndeadHorseRenderer(context,
                BhModelLayers.SMALL_UNDEAD_HORSE, BhModelLayers.SMALL_SADDLE, BhModelLayers.SMALL_CARPET,
                BhModelLayers.SMALL_ARMOR, BhModelLayers.SMALL_CHEST, BhTackTextures.SMALL));
        for (var kind : List.of(ModEntities.STRAYS, ModEntities.SCULKS,
                ModEntities.HUSKS, ModEntities.DROWNEDS)) {
            EntityRendererRegistry.register(kind.get(0), context -> new UndeadHorseRenderer(context,
                    BhModelLayers.LARGE_UNDEAD_HORSE, BhModelLayers.PERCHERON_SADDLE, BhModelLayers.PERCHERON_CARPET,
                    BhModelLayers.PERCHERON_ARMOR, BhModelLayers.PERCHERON_CHEST, BhTackTextures.PERCHERON));
            EntityRendererRegistry.register(kind.get(1), context -> new UndeadHorseRenderer(context,
                    BhModelLayers.MEDIUM_UNDEAD_HORSE, BhModelLayers.MEDIUM_SADDLE, BhModelLayers.MEDIUM_CARPET,
                    BhModelLayers.MEDIUM_ARMOR, BhModelLayers.MEDIUM_CHEST, BhTackTextures.MEDIUM));
            EntityRendererRegistry.register(kind.get(2), context -> new UndeadHorseRenderer(context,
                    BhModelLayers.SMALL_UNDEAD_HORSE, BhModelLayers.SMALL_SADDLE, BhModelLayers.SMALL_CARPET,
                    BhModelLayers.SMALL_ARMOR, BhModelLayers.SMALL_CHEST, BhTackTextures.SMALL));
        }
        EntityRendererRegistry.register(ModEntities.ANDALUSIAN_DONKEY, context -> new DonkeyRenderer(context,
                BhModelLayers.ANDALUSIAN_DONKEY, BhModelLayers.ANDALUSIAN_DONKEY_BABY,
                BhModelLayers.ANDALUSIAN_DONKEY_SADDLE, BhModelLayers.ANDALUSIAN_DONKEY_SADDLE_BABY,
                BhModelLayers.ANDALUSIAN_DONKEY_CARPET, BhModelLayers.ANDALUSIAN_DONKEY_CARPET_BABY,
                BhModelLayers.ANDALUSIAN_DONKEY_ARMOR, BhModelLayers.ANDALUSIAN_DONKEY_ARMOR_BABY,
                BhModelLayers.ANDALUSIAN_DONKEY_CHEST, BhModelLayers.ANDALUSIAN_DONKEY_CHEST_BABY,
                BhTackTextures.ANDALUSIAN_DONKEY));
        EntityRendererRegistry.register(ModEntities.ASINARA_DONKEY, context -> new DonkeyRenderer(context, AsinaraDonkeyModel::new,
                BhModelLayers.ASINARA_DONKEY, BhModelLayers.ASINARA_DONKEY_BABY,
                BhModelLayers.ASINARA_DONKEY_SADDLE, BhModelLayers.ASINARA_DONKEY_SADDLE_BABY,
                BhModelLayers.ASINARA_DONKEY_CARPET, BhModelLayers.ASINARA_DONKEY_CARPET_BABY,
                BhModelLayers.ASINARA_DONKEY_ARMOR, BhModelLayers.ASINARA_DONKEY_ARMOR_BABY,
                BhModelLayers.ASINARA_DONKEY_CHEST, BhModelLayers.ASINARA_DONKEY_CHEST_BABY,
                BhTackTextures.ASINARA_DONKEY));
        EntityRendererRegistry.register(ModEntities.MAMMOTH_DONKEY, context -> new DonkeyRenderer(context,
                LargeDonkeyModel::new, BhModelLayers.MAMMOTH_DONKEY, BhModelLayers.MAMMOTH_DONKEY_BABY,
                BhModelLayers.MAMMOTH_DONKEY_SADDLE, BhModelLayers.MAMMOTH_DONKEY_SADDLE_BABY,
                BhModelLayers.MAMMOTH_DONKEY_CARPET, BhModelLayers.MAMMOTH_DONKEY_CARPET_BABY,
                BhModelLayers.MAMMOTH_DONKEY_ARMOR, BhModelLayers.MAMMOTH_DONKEY_ARMOR_BABY,
                BhModelLayers.MAMMOTH_DONKEY_CHEST, BhModelLayers.MAMMOTH_DONKEY_CHEST_BABY,
                BhTackTextures.MAMMOTH_DONKEY));
        EntityRendererRegistry.register(ModEntities.MINIATURE_DONKEY, context -> new DonkeyRenderer(context,
                MiniatureDonkeyModel::new, BhModelLayers.MINIATURE_DONKEY, BhModelLayers.MINIATURE_DONKEY_BABY,
                BhModelLayers.MINIATURE_DONKEY_SADDLE, BhModelLayers.MINIATURE_DONKEY_SADDLE_BABY,
                BhModelLayers.MINIATURE_DONKEY_CARPET, BhModelLayers.MINIATURE_DONKEY_CARPET_BABY,
                BhModelLayers.MINIATURE_DONKEY_ARMOR, BhModelLayers.MINIATURE_DONKEY_ARMOR_BABY,
                BhModelLayers.MINIATURE_DONKEY_CHEST, BhModelLayers.MINIATURE_DONKEY_CHEST_BABY,
                BhTackTextures.MINIATURE_DONKEY));
        EntityRendererRegistry.register(ModEntities.PEGA_DONKEY, context -> new DonkeyRenderer(context,
                LargeDonkeyModel::new, BhModelLayers.PEGA_DONKEY, BhModelLayers.PEGA_DONKEY_BABY,
                BhModelLayers.PEGA_DONKEY_SADDLE, BhModelLayers.PEGA_DONKEY_SADDLE_BABY,
                BhModelLayers.PEGA_DONKEY_CARPET, BhModelLayers.PEGA_DONKEY_CARPET_BABY,
                BhModelLayers.PEGA_DONKEY_ARMOR, BhModelLayers.PEGA_DONKEY_ARMOR_BABY,
                BhModelLayers.PEGA_DONKEY_CHEST, BhModelLayers.PEGA_DONKEY_CHEST_BABY,
                BhTackTextures.PEGA_DONKEY));
        EntityRendererRegistry.register(ModEntities.POITOU_DONKEY, context -> new DonkeyRenderer(context,
                LargeDonkeyModel::new, BhModelLayers.POITOU_DONKEY, BhModelLayers.POITOU_DONKEY_BABY,
                BhModelLayers.POITOU_DONKEY_SADDLE, BhModelLayers.POITOU_DONKEY_SADDLE_BABY,
                BhModelLayers.POITOU_DONKEY_CARPET, BhModelLayers.POITOU_DONKEY_CARPET_BABY,
                BhModelLayers.POITOU_DONKEY_ARMOR, BhModelLayers.POITOU_DONKEY_ARMOR_BABY,
                BhModelLayers.POITOU_DONKEY_CHEST, BhModelLayers.POITOU_DONKEY_CHEST_BABY,
                BhTackTextures.POITOU_DONKEY));
        EntityRendererRegistry.register(ModEntities.ZAMORANO_DONKEY, context -> new DonkeyRenderer(context,
                BhModelLayers.ZAMORANO_DONKEY, BhModelLayers.ZAMORANO_DONKEY_BABY,
                BhModelLayers.ZAMORANO_DONKEY_SADDLE, BhModelLayers.ZAMORANO_DONKEY_SADDLE_BABY,
                BhModelLayers.ZAMORANO_DONKEY_CARPET, BhModelLayers.ZAMORANO_DONKEY_CARPET_BABY,
                BhModelLayers.ZAMORANO_DONKEY_ARMOR, BhModelLayers.ZAMORANO_DONKEY_ARMOR_BABY,
                BhModelLayers.ZAMORANO_DONKEY_CHEST, BhModelLayers.ZAMORANO_DONKEY_CHEST_BABY,
                BhTackTextures.ZAMORANO_DONKEY));

        for (int i = 0; i < ModEntities.MULES.size(); i++) {
            int size = i;
            EntityRendererRegistry.register(ModEntities.MULES.get(i), ctx -> new MuleRenderer(ctx, size));
        }
        EntityRendererRegistry.register(ModEntities.HORSE_CART, HorseCartRenderer::new);
        EntityRendererRegistry.register(ModEntities.ICELANDIC_HORSE, context ->
                new IcelandicHorseRenderer(context,
                        BhModelLayers.ICELANDIC_HORSE, BhModelLayers.ICELANDIC_HORSE_BABY));
        EntityRendererRegistry.register(ModEntities.FRIESIAN_HORSE, context ->
                new FriesianHorseRenderer(context,
                        BhModelLayers.FRIESIAN_HORSE, BhModelLayers.FRIESIAN_HORSE_BABY));
        EntityRendererRegistry.register(ModEntities.HAFLINGER_HORSE, HaflingerHorseRenderer::new);
        EntityRendererRegistry.register(ModEntities.PRZEWALSKI_HORSE, PrzewalskiHorseRenderer::new);
        EntityRendererRegistry.register(ModEntities.TARPAN_HORSE, TarpanHorseRenderer::new);
        EntityRendererRegistry.register(ModEntities.GIGANTEUS_HORSE, context ->
                new GiganteusHorseRenderer(context,
                        BhModelLayers.GIGANTEUS_HORSE, BhModelLayers.GIGANTEUS_HORSE_BABY));

        EntityRendererRegistry.register(ModEntities.APPALOOSA_HORSE, context ->
                new MediumHorseRenderer<>(context, BhModelLayers.APPALOOSA_HORSE));
        EntityRendererRegistry.register(ModEntities.THOROUGHBRED_HORSE, MediumHorseRenderer::new);
        EntityRendererRegistry.register(ModEntities.AMERICAN_PAINT_HORSE, MediumHorseRenderer::new);
        EntityRendererRegistry.register(ModEntities.ANDALUSIAN_HORSE, MediumHorseRenderer::new);
        EntityRendererRegistry.register(ModEntities.MUSTANG_HORSE, MediumHorseRenderer::new);
        EntityRendererRegistry.register(ModEntities.QUARTER_HORSE, MediumHorseRenderer::new);
        EntityRendererRegistry.register(ModEntities.ARABIAN_HORSE, SmallHorseRenderer::new);
        EntityRendererRegistry.register(ModEntities.MORGAN_HORSE, SmallHorseRenderer::new);

        EntityRendererRegistry.register(ModEntities.PERCHERON_HORSE, context ->
                new PercheronHorseRenderer(context,
                        BhModelLayers.PERCHERON_HORSE, BhModelLayers.PERCHERON_HORSE_BABY));
        EntityRendererRegistry.register(ModEntities.SHIRE_HORSE, context ->
                new ShireHorseRenderer(context,
                        BhModelLayers.SHIRE_HORSE, BhModelLayers.SHIRE_HORSE_BABY));
        EntityRendererRegistry.register(ModEntities.BELGIAN_HORSE, context ->
                new BelgianHorseRenderer(context,
                        BhModelLayers.BELGIAN_HORSE, BhModelLayers.BELGIAN_HORSE_BABY));
        EntityRendererRegistry.register(ModEntities.CLYDESDALE_HORSE, context ->
                new ClydesdaleHorseRenderer(context,
                        BhModelLayers.CLYDESDALE_HORSE, BhModelLayers.CLYDESDALE_HORSE_BABY));
    }

    public static void bh_tryOpenRadial(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.screen != null) {
            return;
        }
        AbstractHorse horse = bh_lookedAtHorse(player);
        if (horse == null || !horse.isTamed()) {
            return;
        }
        UUID owner = ((IHorseData) horse).bh_getOwner();
        if (owner != null && !owner.equals(player.getUUID()) && !ClientTrustCache.isTrustedBy(owner)) {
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

    private static void onClientTick(Minecraft client) {
        HorseStabilizerSoundController.tick(client);
        if (client.player == null || client.level == null) {
            return;
        }

        boolean callClicked = false;
        while (CALL_KEY.consumeClick()) {
            callClicked = true;
        }
        boolean callDown = IcysBetterHorsesClient.CALL_KEY.isDown();
        if ((callClicked || callDown) && !callKeyWasDown) {
            if (anyHorseRoused(client)) {
                BhNetworking.sendToServer(new HorseRecallPayload());
            } else if (BhHorseKind.managed(client.player.getVehicle())
                    && client.player.getVehicle() instanceof AbstractHorse mount) {
                client.setScreen(new HorseInfoScreen(mount));
            } else {
                BhNetworking.sendToServer(new CallHorsePayload());
            }
        }
        callKeyWasDown = callDown;

        while (IcysBetterHorsesClient.RADIAL_KEY.consumeClick()) {
            IcysBetterHorsesClient.bh_tryOpenRadial(client);
        }

        while (IcysBetterHorsesClient.MANAGE_KEY.consumeClick()) {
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

        while (IcysBetterHorsesClient.GEAR_KEY.consumeClick()) {
            shiftGear(client, 1);
        }

        while (IcysBetterHorsesClient.GEAR_DOWN_KEY.consumeClick()) {
            shiftGear(client, -1);
        }

        while (IcysBetterHorsesClient.REAR_KEY.consumeClick()) {
            tryRear(client);
        }

        while (IcysBetterHorsesClient.CART_MENU_KEY.consumeClick()) {
            tryOpenCart(client);
        }

        while (IcysBetterHorsesClient.CHARGE_KEY.consumeClick()) {
            toggleCharge(client);
        }
    }

    private static void toggleCharge(Minecraft client) {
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
            BhNetworking.sendToServer(new BhChargePayload(BhConfig.ownFeature(BhFeature.HORSE_CHARGE)));
        }
    }

    private static void shiftGear(Minecraft client, int by) {
        LocalPlayer player = client.player;
        if (player == null || client.screen != null) {
            return;
        }
        if (!BhHorseKind.managed(player.getVehicle())
                || !(player.getVehicle() instanceof AbstractHorse horse)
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

    private static void tryRear(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.screen != null) {
            return;
        }
        AbstractHorse horse = BhHorseKind.managed(player.getVehicle())
                && player.getVehicle() instanceof AbstractHorse mount
                ? mount
                : lookedAtHorse(player);
        if (horse == null) {
            return;
        }
        BhNetworking.sendToServer(new BhRearPayload(horse.getId()));
    }

    private static void tryOpenCart(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.screen != null) {
            return;
        }
        Entity vehicle = player.getVehicle();
        Entity target = vehicle instanceof HorseCartEntity
                || vehicle instanceof AbstractHorse horse && IHorseData.of(horse).bh_hasCartGear()
                ? vehicle
                : lookedAtCartTarget(player);
        if (target == null) {
            return;
        }
        BhNetworking.sendToServer(new CartMenuPayload(target.getId()));
    }

    private static @Nullable AbstractHorse lookedAtHorse(LocalPlayer player) {
        Entity hit = lookedAt(player, entity -> BhHorseKind.managed(entity) && entity.isPickable());
        return hit instanceof AbstractHorse horse ? horse : null;
    }

    private static @Nullable Entity lookedAtCartTarget(LocalPlayer player) {
        return lookedAt(player, entity ->
                (entity instanceof HorseCartEntity || BhHorseKind.managed(entity)) && entity.isPickable());
    }

    private static @Nullable Entity lookedAt(LocalPlayer player, java.util.function.Predicate<Entity> filter) {
        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = eye.add(look.scale(REACH));
        AABB searchBox = player.getBoundingBox().expandTowards(look.scale(REACH)).inflate(1.0D);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                player, eye, end, searchBox, filter, REACH * REACH);
        return hit == null ? null : hit.getEntity();
    }

    private static boolean anyHorseRoused(Minecraft client) {
        UUID self = client.player.getUUID();
        AABB box = client.player.getBoundingBox().inflate(ROUSE_SCAN);
        for (AbstractHorse horse : client.level.getEntitiesOfClass(AbstractHorse.class, box)) {
            IHorseData data = IHorseData.of(horse);
            if (data.bh_getCombatState() != 0 && self.equals(data.bh_getOwner())) {
                return true;
            }
        }
        return false;
    }

    public static void onDisconnect() {
        BhConfig.dropServer();
        if (tookServerBreeds) {
            BhBreedData.resetToBuiltIn();
            Tuning.reset();
            tookServerBreeds = false;
        }
        BhClientCaches.resetAll();
    }
}
