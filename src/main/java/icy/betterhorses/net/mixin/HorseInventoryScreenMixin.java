package icy.betterhorses.net.mixin;

import icy.betterhorses.net.HorseInventoryLayoutAccess;
import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.BhJumpHeight;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.ModItems;
import icy.betterhorses.net.client.BhAnim;
import icy.betterhorses.net.client.BhScreenDraw;
import icy.betterhorses.net.client.BhSlotFlash;
import icy.betterhorses.net.inventory.GearSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractMountInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractMountInventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.entity.animal.equine.Horse;

@Mixin(value = AbstractMountInventoryScreen.class, priority = 1100)
public abstract class HorseInventoryScreenMixin extends AbstractContainerScreen<AbstractMountInventoryMenu> {

    @Shadow protected LivingEntity mount;
    @Shadow @Final protected int inventoryColumns;

    @Unique private static final Identifier BH_SLOT_SPRITE =
            Identifier.withDefaultNamespace("container/slot");
    @Unique private static final Identifier BH_HORSE_TEXTURE =
            Identifier.withDefaultNamespace("textures/gui/container/horse.png");

    @Unique private static final Identifier BH_SCREEN_PLAIN = bh_screen("horse_plain");
    @Unique private static final Identifier BH_SCREEN_GEAR = bh_screen("horse_gear");

    @Unique private static final int BH_VANILLA_IMAGE_HEIGHT = 166;
    @Unique private static final int BH_TOP_SECTION_HEIGHT = 77;
    @Unique private static final int BH_ROW_HEIGHT = 18;
    @Unique private static final int BH_CHEST_GAP = 7;
    @Unique private static final int BH_PLAIN_STRIP_V = 71;
    @Unique private static final int BH_DEFAULT_INVENTORY_LABEL_Y = BH_VANILLA_IMAGE_HEIGHT - 94;
    @Unique private static final int BH_GEAR_PANEL_X = 79;
    @Unique private static final int BH_GEAR_PANEL_Y = 17;
    @Unique private static final int BH_CHEST_PANEL_X = 7;
    @Unique private static final int BH_CHEST_PANEL_Y = 78;
    @Unique private static final int BH_CHEST_PANEL_WIDTH = 9 * 18;
    @Unique private static final int BH_SIDE_BORDER_WIDTH = 7;
    @Unique private static final int BH_HINT_TINT = 0xA06B5A46;
    @Unique private static final int BH_MIDDLE_FILL = 0xFFC6C6C6;
    @Unique private static final int BH_MIDDLE_HIGHLIGHT = 0xFFF7F7F7;
    @Unique private static final int BH_MIDDLE_SHADOW = 0xFF8B8B8B;
    @Unique private static final int BH_STATS_TEXT_X = 81;
    @Unique private static final int BH_STATS_TEXT_Y = 38;
    @Unique private static final int BH_STATS_LINE_SPACING = 10;
    @Unique private static final int BH_STATS_ROOM = 87;
    @Unique private static final int BH_TEXT_COLOR = 0xFF404040;
    @Unique private static final float BH_LOCK_FLASH_ALPHA = 0.65F;
    @Unique private static final int BH_BANNER_HINT_TINT = 0xA0B7AB99;
    @Unique private static final int BH_BANNER_LOCKED_TINT = 0xD08B8B8B;
    @Unique private static final Identifier BH_BOND_BRONZE =
            Identifier.fromNamespaceAndPath("icys-better-horses", "textures/gui/bond/bronze.png");
    @Unique private static final Identifier BH_BOND_SILVER =
            Identifier.fromNamespaceAndPath("icys-better-horses", "textures/gui/bond/silver.png");
    @Unique private static final Identifier BH_BOND_GOLD =
            Identifier.fromNamespaceAndPath("icys-better-horses", "textures/gui/bond/gold.png");
    @Unique private static final int BH_STAR_SIZE = 16;
    @Unique private static final int BH_STAR_GAP = 2;
    @Unique private static final int BH_STAR_HOVER_REACH = 40;
    @Unique private static final float BH_STAR_GROW = 0.1F;
    @Unique private static final float BH_STAR_TAU = 0.07F;

    @Unique private @Nullable EffectsInInventory bh_effects;
    @Unique private float bh_starHover;
    @Unique private long bh_starLastMs = -1L;
    @Unique private int bh_slotLayout;

    protected HorseInventoryScreenMixin(AbstractMountInventoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void bh_configureInitialLayout(
            AbstractMountInventoryMenu menu,
            Inventory inventory,
            Component title,
            int inventoryColumns,
            LivingEntity mount,
            CallbackInfo ci) {
        if (!(menu instanceof HorseInventoryLayoutAccess layoutAccess) || !(mount instanceof AbstractHorse)) {
            return;
        }
        ((AbstractContainerScreenAccessor) (Object) this).bh_setImageHeight(
                layoutAccess.bh_hasChestStorageLayout()
                        ? BH_VANILLA_IMAGE_HEIGHT + layoutAccess.bh_getChestRows() * BH_ROW_HEIGHT + BH_CHEST_GAP
                        : BH_VANILLA_IMAGE_HEIGHT);
        this.inventoryLabelY = layoutAccess.bh_hasUpgradedSaddleLayout()
                ? this.imageHeight + 1000
                : BH_DEFAULT_INVENTORY_LABEL_Y;
    }

    @Unique
    private static Identifier bh_screen(String name) {
        return Identifier.fromNamespaceAndPath("icys-better-horses", "textures/gui/inventory/" + name + ".png");
    }

    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void bh_renderChestLayout(GuiGraphicsExtractor gfx, CallbackInfo ci) {
        AbstractHorse horse = this.bh_getHorseOrNull();
        if (horse == null) {
            return;
        }

        this.bh_applyLayoutState();
        int rows = this.bh_chestRows();
        boolean chest = this.bh_hasChestStorageLayout();
        boolean art = BhConfig.customInventoryScreens() && (!chest || rows >= 1 && rows <= 6);
        if (!art && !chest) {
            return;
        }

        int x = this.leftPos;
        int y = this.topPos;
        if (art) {
            this.inventoryLabelY = this.imageHeight + 1000;
            boolean upgraded = this.bh_hasUpgradedSaddleInMenu();
            Identifier screen = chest ? bh_screen("horse_chest_" + rows) : upgraded ? BH_SCREEN_GEAR : BH_SCREEN_PLAIN;
            gfx.blit(GuiPipeline.TEXTURED, screen, x, y, 0.0F, 0.0F,
                    this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
            if (!upgraded) {
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < this.inventoryColumns; col++) {
                        gfx.blit(GuiPipeline.TEXTURED, BH_SCREEN_GEAR,
                                x + BH_GEAR_PANEL_X + col * 18, y + BH_GEAR_PANEL_Y + row * 18,
                                BH_GEAR_PANEL_X, BH_GEAR_PANEL_Y, 18, 18, this.imageWidth, BH_VANILLA_IMAGE_HEIGHT);
                    }
                }
            }
            this.bh_drawGearPanel(gfx, false);
            this.bh_drawBannerSlot(gfx, false);
            this.bh_drawMount(gfx, horse, x, y);
            ci.cancel();
            return;
        }
        int chestHeight = this.bh_chestRows() * BH_ROW_HEIGHT;
        bh_blitGui(gfx, BH_HORSE_TEXTURE, x, y, 0, 0, this.imageWidth, BH_TOP_SECTION_HEIGHT);
        this.bh_drawMiddlePanel(gfx, x, y + BH_TOP_SECTION_HEIGHT, this.imageWidth, chestHeight);
        bh_blitGui(gfx, BH_HORSE_TEXTURE, x, y + BH_TOP_SECTION_HEIGHT + chestHeight,
                0, BH_PLAIN_STRIP_V, this.imageWidth, BH_CHEST_GAP);
        bh_blitGui(gfx, BH_HORSE_TEXTURE,
                x, y + BH_TOP_SECTION_HEIGHT + chestHeight + BH_CHEST_GAP,
                0, BH_TOP_SECTION_HEIGHT, this.imageWidth, BH_VANILLA_IMAGE_HEIGHT - BH_TOP_SECTION_HEIGHT);

        if (horse.canUseSlot(EquipmentSlot.SADDLE)) {
            gfx.blitSprite(GuiPipeline.TEXTURED, BH_SLOT_SPRITE, x + 7, y + 17, 18, 18);
        }

        if (horse.canUseSlot(EquipmentSlot.BODY)) {
            gfx.blitSprite(GuiPipeline.TEXTURED, BH_SLOT_SPRITE, x + 7, y + 35, 18, 18);
        }

        this.bh_drawGearPanel(gfx, true);
        this.bh_drawChestPanel(gfx);
        this.bh_drawBannerSlot(gfx, true);
        this.bh_drawMount(gfx, horse, x, y);
        ci.cancel();
    }

    @Unique
    private void bh_drawMount(GuiGraphicsExtractor gfx, AbstractHorse horse, int x, int y) {
        EntityPortraitWidget.extractEntityInInventoryFollowsMouse(
                gfx,
                x + 26,
                y + 18,
                x + 78,
                y + 70,
                17.0F,
                0.25F,
                horse);
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void bh_renderGearOnlyOverlay(GuiGraphicsExtractor gfx, CallbackInfo ci) {
        if (this.bh_getHorseOrNull() == null) {
            return;
        }
        this.bh_drawBannerSlot(gfx, true);
        if (!this.bh_hasUpgradedSaddleInMenu() || this.bh_hasChestStorageLayout()) {
            return;
        }

        this.bh_drawGearPanel(gfx, true);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gfx) {
        this.bh_effects().extractRenderState(gfx);
        super.extractRenderState(gfx);
        this.bh_drawTextOverlay(gfx);
    }

    @Unique
    private int bh_currentSlotLayout() {
        int hash = this.leftPos * 31 + this.topPos;
        for (Slot slot : this.menu.slots) {
            if (slot.isActive()) {
                hash = ((hash * 31 + slot.index) * 31 + slot.x) * 31 + slot.y;
            }
        }
        return hash;
    }

    @Override
    protected void updateSlotWidgets() {
        if (this.bh_getHorseOrNull() == null) {
            super.updateSlotWidgets();
            return;
        }
        this.bh_slotLayout = this.bh_currentSlotLayout();
        List<SlotWidget> widgets = new ArrayList<>();
        for (Slot slot : this.menu.slots) {
            if (slot.isActive()) {
                widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos,
                        SlotWidget.defaultTooltip(this.minecraft)));
            }
        }
        this.setSlotWidgets(widgets);
    }

    @Override
    public boolean showsActiveEffects() {
        return this.bh_effects().canSeeEffects();
    }

    @Unique
    private EffectsInInventory bh_effects() {
        if (this.bh_effects == null) {
            this.bh_effects = new EffectsInInventory(this);
        }
        return this.bh_effects;
    }

    @Unique
    private void bh_drawTextOverlay(GuiGraphicsExtractor gfx) {
        AbstractHorse horse = this.bh_getHorseOrNull();
        if (horse == null || !this.bh_hasUpgradedSaddleInMenu()) {
            return;
        }
        this.bh_drawStatsLines(gfx, horse);
        this.bh_drawBondStar(gfx, horse, gfx.mouseX(), gfx.mouseY());
    }

    @Unique
    private void bh_applyLayoutState() {
        HorseInventoryLayoutAccess layoutAccess = this.bh_getLayoutAccessOrNull();
        if (layoutAccess == null || this.bh_getHorseOrNull() == null) {
            return;
        }
        layoutAccess.bh_refreshLayout();

        boolean chestLayout = layoutAccess.bh_hasChestStorageLayout();
        boolean upgradedSaddleLayout = layoutAccess.bh_hasUpgradedSaddleLayout();
        int desiredImageHeight = chestLayout
                ? BH_VANILLA_IMAGE_HEIGHT + this.bh_chestRows() * BH_ROW_HEIGHT + BH_CHEST_GAP
                : BH_VANILLA_IMAGE_HEIGHT;

        if (this.imageHeight != desiredImageHeight) {
            ((AbstractContainerScreenAccessor) (Object) this).bh_setImageHeight(desiredImageHeight);
            this.topPos = (this.height - this.imageHeight) / 2;
            this.leftPos = (this.width - this.imageWidth) / 2;
            this.init(this.width, this.height);
        }

        this.inventoryLabelY = upgradedSaddleLayout ? this.imageHeight + 1000 : BH_DEFAULT_INVENTORY_LABEL_Y;
        if (this.bh_slotLayout != this.bh_currentSlotLayout()) {
            this.updateSlotWidgets();
        }
    }

    @Unique
    private void bh_drawBondStar(GuiGraphicsExtractor gfx, AbstractHorse horse, int mouseX, int mouseY) {
        int bond = IHorseData.of(horse).bh_getBond();
        Identifier star = bond >= 100 ? BH_BOND_GOLD : bond >= 40 ? BH_BOND_SILVER : BH_BOND_BRONZE;
        int textColor = bond >= 100 ? 0xFFFFD75A : bond >= 40 ? 0xFFC9D6EE : 0xFFE08A45;
        String text = String.valueOf(bond);
        int textWidth = this.font.width(text);

        int right = this.leftPos - BH_STAR_GAP;
        int starX = right - BH_STAR_SIZE;
        int starY = this.topPos + 4;

        boolean near = mouseX >= right - BH_STAR_SIZE - BH_STAR_HOVER_REACH
                && mouseX <= right + 12
                && mouseY >= starY - 10
                && mouseY <= starY + BH_STAR_SIZE + 3;

        long now = System.currentTimeMillis();
        float dt = this.bh_starLastMs < 0L ? 0.016F : Math.min((now - this.bh_starLastMs) / 1000.0F, 0.05F);
        this.bh_starLastMs = now;
        float step = 1.0F - (float) Math.exp(-dt / BH_STAR_TAU);
        this.bh_starHover += ((near ? 1.0F : 0.0F) - this.bh_starHover) * step;
        float p = BhAnim.easeOutCubic(this.bh_starHover);

        float slide = (textWidth + 4) * p;
        float scale = 1.0F + BH_STAR_GROW * p;
        float cx = starX + BH_STAR_SIZE / 2.0F - slide;
        float cy = starY + BH_STAR_SIZE / 2.0F;

        gfx.pose().pushMatrix();
        gfx.pose().translate(cx, cy);
        gfx.pose().scale(scale, scale);
        gfx.pose().translate(-BH_STAR_SIZE / 2.0F, -BH_STAR_SIZE / 2.0F);
        gfx.blit(GuiPipeline.TEXTURED, star, 0, 0, 0.0F, 0.0F,
                BH_STAR_SIZE, BH_STAR_SIZE, BH_STAR_SIZE, BH_STAR_SIZE);
        gfx.pose().popMatrix();

        float textAlpha = BhAnim.clamp01((this.bh_starHover - 0.35F) / 0.65F);
        if (textAlpha > 0.05F) {
            gfx.text(this.font, text,
                    right - textWidth,
                    starY + (BH_STAR_SIZE - this.font.lineHeight) / 2 + 1,
                    BhAnim.fade(textColor, textAlpha),
                    true);
        }
    }

    @Unique
    private void bh_drawStatsLines(GuiGraphicsExtractor gfx, AbstractHorse horse) {
        double speedBps = horse.getAttributeValue(Attributes.MOVEMENT_SPEED) * 43.2D;
        double jumpBlk = BhJumpHeight.blocks(horse.getAttributeValue(Attributes.JUMP_STRENGTH));
        Component speedText = Component.translatable("screen.icys-better-horses.inventory.speed",
                String.format(Locale.ROOT, "%.1f", speedBps));
        Component jumpText = Component.translatable("screen.icys-better-horses.inventory.jump",
                String.format(Locale.ROOT, "%.1f", jumpBlk));

        bh_drawFitted(gfx, speedText, this.leftPos + BH_STATS_TEXT_X, this.topPos + BH_STATS_TEXT_Y);
        bh_drawFitted(gfx, jumpText, this.leftPos + BH_STATS_TEXT_X,
                this.topPos + BH_STATS_TEXT_Y + BH_STATS_LINE_SPACING);
    }

    @Unique
    private void bh_drawFitted(GuiGraphicsExtractor gfx, Component text, int x, int y) {
        int w = this.font.width(text);
        if (w <= BH_STATS_ROOM) {
            gfx.text(this.font, text, x, y, BH_TEXT_COLOR, false);
            return;
        }
        float s = BH_STATS_ROOM / (float) w;
        gfx.pose().pushMatrix();
        gfx.pose().translate(x, y + (1.0F - s) * this.font.lineHeight / 2.0F);
        gfx.pose().scale(s, s);
        gfx.text(this.font, text, 0, 0, BH_TEXT_COLOR, false);
        gfx.pose().popMatrix();
    }

    @Unique
    private void bh_drawGearPanel(GuiGraphicsExtractor gfx, boolean slots) {
        int x = this.leftPos + BH_GEAR_PANEL_X;
        int y = this.topPos + BH_GEAR_PANEL_Y;
        for (int i = 0; slots && i < GearSlot.COUNT; i++) {
            int slotIndex = this.bh_getGearSlotIndex(i);
            if (slotIndex >= 0 && this.menu.getSlot(slotIndex).isActive()) {
                gfx.blitSprite(GuiPipeline.TEXTURED, BH_SLOT_SPRITE, x + i * 18, y, 18, 18);
            }
        }
        if (!this.bh_hasUpgradedSaddleInMenu()) {
            return;
        }
        this.bh_drawGearHint(gfx, x, y, GearSlot.CHEST, Items.CHEST);
        this.bh_drawGearHint(gfx, x, y, GearSlot.HOOVES, ModItems.HORSE_HOOVES);
        this.bh_drawGearHint(gfx, x, y, GearSlot.MEDKIT, ModItems.HORSE_MEDKIT);
        boolean takesStabilizer = BhConfig.stabilizerEnabled() && this.bh_mountTakesStabilizer();
        boolean takesCart = !(this.mount instanceof IHorseData data) || data.bh_mayPullCart();
        if (takesStabilizer || takesCart) {
            Item stabilizerSlotHint = takesStabilizer
                    && (!takesCart || (System.currentTimeMillis() / 1000L) % 2L == 0L)
                    ? ModItems.HORSE_STABILIZER
                    : ModItems.HORSE_CART;
            this.bh_drawGearHint(gfx, x, y, GearSlot.STABILIZER, stabilizerSlotHint);
        }
        this.bh_drawGearHint(gfx, x, y, GearSlot.CARPET, Items.CARPET.pick(DyeColor.WHITE));
        this.bh_drawLockedSlotFlash(gfx);
    }

    @Unique
    private void bh_drawBannerSlot(GuiGraphicsExtractor gfx, boolean slotBackground) {
        HorseInventoryLayoutAccess layoutAccess = this.bh_getLayoutAccessOrNull();
        int index = layoutAccess == null ? -1 : layoutAccess.bh_getBannerSlotIndex();
        if (index < 0) {
            return;
        }
        Slot slot = this.menu.getSlot(index);
        int x = this.leftPos + slot.x;
        int y = this.topPos + slot.y;
        if (slotBackground) {
            gfx.blitSprite(GuiPipeline.TEXTURED, BH_SLOT_SPRITE, x - 1, y - 1, 18, 18);
        }
        if (slot.hasItem()) {
            return;
        }
        gfx.item(new ItemStack(Items.BANNER.pick(DyeColor.WHITE)), x, y);
        gfx.fill(x, y, x + 16, y + 16,
                layoutAccess.bh_isBannerSlotLocked() ? BH_BANNER_LOCKED_TINT : BH_BANNER_HINT_TINT);
        if (BhSlotFlash.flashingSlot() == index && !this.bh_hasUpgradedSaddleInMenu()) {
            this.bh_drawLockedSlotFlash(gfx);
        }
    }

    @Unique
    private void bh_drawLockedSlotFlash(GuiGraphicsExtractor gfx) {
        float intensity = BhSlotFlash.intensity();
        int flashed = BhSlotFlash.flashingSlot();
        if (intensity <= 0.0F || flashed < 0 || flashed >= this.menu.slots.size()) {
            return;
        }

        Slot slot = this.menu.slots.get(flashed);
        if (!slot.isActive()) return;
        int slotX = this.leftPos + slot.x;
        int slotY = this.topPos + slot.y;
        gfx.fill(slotX, slotY, slotX + 16, slotY + 16,
                BhAnim.fade(BhScreenDraw.BTN_ERROR, intensity * BH_LOCK_FLASH_ALPHA));
    }

    @Unique
    private int bh_chestRows() {
        return this.getMenu() instanceof HorseInventoryLayoutAccess access ? access.bh_getChestRows() : 3;
    }

    @Unique
    private void bh_drawChestPanel(GuiGraphicsExtractor gfx) {
        if (!this.bh_hasUpgradedSaddleInMenu() || !this.bh_hasChestGearInMenu()) {
            return;
        }
        int x = this.leftPos + BH_CHEST_PANEL_X;
        int y = this.topPos + BH_CHEST_PANEL_Y;
        for (int row = 0; row < this.bh_chestRows(); row++) {
            for (int col = 0; col < 9; col++) {
                gfx.blitSprite(GuiPipeline.TEXTURED, BH_SLOT_SPRITE, x + col * 18, y + row * 18, 18, 18);
            }
        }
    }

    @Unique
    private void bh_drawMiddlePanel(GuiGraphicsExtractor gfx, int x, int y, int width, int height) {
        int innerLeft = x + BH_SIDE_BORDER_WIDTH;
        int innerRight = x + width - BH_SIDE_BORDER_WIDTH;

        for (int drawn = 0; drawn < height; drawn += BH_ROW_HEIGHT) {
            int slice = Math.min(BH_ROW_HEIGHT, height - drawn);
            bh_blitGui(gfx, BH_HORSE_TEXTURE, x, y + drawn,
                    0, BH_TOP_SECTION_HEIGHT, BH_SIDE_BORDER_WIDTH, slice);
            bh_blitGui(gfx, BH_HORSE_TEXTURE, innerRight, y + drawn,
                    this.imageWidth - BH_SIDE_BORDER_WIDTH, BH_TOP_SECTION_HEIGHT,
                    BH_SIDE_BORDER_WIDTH, slice);
        }

        gfx.fill(innerLeft, y, innerRight, y + height, BH_MIDDLE_FILL);
        gfx.fill(innerLeft, y, innerRight, y + 1, BH_MIDDLE_HIGHLIGHT);
        gfx.fill(innerLeft, y + height - 1, innerRight, y + height, BH_MIDDLE_SHADOW);
    }

    @Unique
    private void bh_drawGearHint(GuiGraphicsExtractor gfx, int x, int y, GearSlot slot, Item item) {
        int slotIndex = this.bh_getGearSlotIndex(slot.ordinal());
        if (slotIndex < 0 || !this.menu.getSlot(slotIndex).isActive() || this.menu.getSlot(slotIndex).hasItem()) {
            return;
        }

        int iconX = x + slot.ordinal() * 18 + 1;
        int iconY = y + 1;
        gfx.item(new ItemStack(item), iconX, iconY);
        gfx.fill(iconX, iconY, iconX + 16, iconY + 16, 0xA0B7AB99);
    }

    @Unique
    private static void bh_blitGui(GuiGraphicsExtractor gfx, Identifier texture,
                                   int x, int y, int u, int v, int width, int height) {
        gfx.blit(GuiPipeline.TEXTURED, texture, x, y, (float) u, (float) v, width, height, 256, 256);
    }

    @Unique
    private boolean bh_hasUpgradedSaddleInMenu() {
        return this.menu.getSlot(0).getItem().is(ModItems.UPGRADED_SADDLE);
    }

    @Unique
    private boolean bh_mountTakesStabilizer() {
        return this.mount instanceof Horse;
    }

    @Unique
    private boolean bh_hasChestGearInMenu() {
        int chestSlotIndex = this.bh_getGearSlotIndex(GearSlot.CHEST.ordinal());
        if (chestSlotIndex < 0) {
            return false;
        }

        ItemStack chestStack = this.menu.getSlot(chestSlotIndex).getItem();
        return GearSlot.isChest(chestStack);
    }

    @Unique
    private int bh_getGearSlotIndex(int slotOffset) {
        HorseInventoryLayoutAccess layoutAccess = this.bh_getLayoutAccessOrNull();
        if (layoutAccess == null) {
            return -1;
        }

        int gearStartIndex = layoutAccess.bh_getGearStartIndex();
        if (gearStartIndex < 0 || gearStartIndex + slotOffset >= this.menu.slots.size()) {
            return -1;
        }
        return gearStartIndex + slotOffset;
    }

    @Unique
    private boolean bh_hasChestStorageLayout() {
        HorseInventoryLayoutAccess layoutAccess = this.bh_getLayoutAccessOrNull();
        return layoutAccess != null && layoutAccess.bh_hasChestStorageLayout();
    }

    @Unique
    private @Nullable HorseInventoryLayoutAccess bh_getLayoutAccessOrNull() {
        return this.menu instanceof HorseInventoryLayoutAccess layoutAccess ? layoutAccess : null;
    }

    @Unique
    private @Nullable AbstractHorse bh_getHorseOrNull() {
        return this.mount instanceof AbstractHorse horse ? horse : null;
    }
}
