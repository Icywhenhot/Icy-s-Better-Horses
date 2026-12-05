package icy.betterhorses.net.client;

import icy.betterhorses.net.BhHorseKind;
import icy.betterhorses.net.BhJumpHeight;
import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.ModItems;
import icy.betterhorses.net.registry.BreedType;
import icy.betterhorses.net.registry.GenderType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

import java.util.Locale;

public final class BhHudLayers {

    private static final int STATS_TOP = 12;
    private static final int STATS_PADDING = 6;
    private static final int STATS_TEXT_COLOR = 0xFFF5F1E8;
    private static final int STATS_TITLE_COLOR = 0xFFF2C15B;
    private static final int STATS_BACKGROUND = 0xA0101010;
    private static final int STATS_ACCENT = 0xD06E5324;

    private BhHudLayers() {
    }

    public static void register(RegisterGuiLayersEvent event) {
        event.registerAboveAll(id("horse_stats"), BhHudLayers::horseStats);
        event.registerAboveAll(id("ability_badges"), BhHudLayers::abilityBadges);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, path);
    }

    private static void horseStats(GuiGraphicsExtractor gfx, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.gui.screen() != null) {
            return;
        }
        if (!minecraft.player.getMainHandItem().is(ModItems.UPGRADED_SADDLE)
                && !minecraft.player.getOffhandItem().is(ModItems.UPGRADED_SADDLE)) {
            return;
        }
        if (!BhHorseKind.managed(minecraft.crosshairPickEntity)
                || !(minecraft.crosshairPickEntity instanceof AbstractHorse horse)) {
            return;
        }

        String speedValue = String.format(Locale.ROOT, "%.1f",
                horse.getAttributeValue(Attributes.MOVEMENT_SPEED) * 43.2D);
        String jumpValue = String.format(Locale.ROOT, "%.1f",
                BhJumpHeight.blocks(horse.getAttributeValue(Attributes.JUMP_STRENGTH)));

        IHorseData data = IHorseData.of(horse);
        ResourceKey<BreedType> breedKey = data.bh_getBreedKey();
        Component breedName = breedKey != null
                ? BreedType.displayName(breedKey, data.bh_isMixedBreed())
                : data.bh_getBreed().displayName(data.bh_isMixedBreed());
        Component title = Component.translatable("hud.icys-better-horses.horse_stats");
        Component genderLine = Component.translatable("hud.icys-better-horses.gender", GenderType.displayName(data.bh_getGender(), data.bh_isGelded()));
        Component breedLine = Component.translatable("hud.icys-better-horses.breed", breedName);
        Component speedLine = Component.translatable("hud.icys-better-horses.speed", speedValue);
        Component jumpLine = Component.translatable("hud.icys-better-horses.jump", jumpValue);

        Component[] lines = {genderLine, breedLine, speedLine, jumpLine};
        int lineHeight = minecraft.font.lineHeight + 2;
        int contentWidth = minecraft.font.width(title);
        for (Component line : lines) {
            contentWidth = Math.max(contentWidth, minecraft.font.width(line));
        }
        int boxWidth = contentWidth + STATS_PADDING * 2;
        int boxHeight = STATS_PADDING * 2 + lineHeight * (lines.length + 1);
        int scaledWidth = minecraft.getWindow().getGuiScaledWidth();
        int left = (scaledWidth - boxWidth) / 2;
        int top = JadeTooltipBox.clearTop(left, STATS_TOP, boxWidth, boxHeight);

        gfx.fill(left, top, left + boxWidth, top + boxHeight, STATS_BACKGROUND);
        gfx.fill(left, top, left + boxWidth, top + 2, STATS_ACCENT);

        int textX = left + STATS_PADDING;
        int textY = top + STATS_PADDING;
        gfx.text(minecraft.font, title, textX, textY, STATS_TITLE_COLOR, false);
        for (int i = 0; i < lines.length; i++) {
            gfx.text(minecraft.font, lines[i], textX, textY + lineHeight * (i + 1), STATS_TEXT_COLOR, false);
        }
    }

    private static void abilityBadges(GuiGraphicsExtractor gfx, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.gui.screen() != null) {
            return;
        }
        if (!BhHorseKind.managed(minecraft.player.getVehicle())
                || !(minecraft.player.getVehicle() instanceof AbstractHorse horse)) {
            return;
        }
        int scaledWidth = minecraft.getWindow().getGuiScaledWidth();
        int scaledHeight = minecraft.getWindow().getGuiScaledHeight();
        BhAbilityBadges.render(gfx, minecraft.font, scaledWidth, scaledHeight, horse);
    }
}
