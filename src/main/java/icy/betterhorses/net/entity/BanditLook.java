package icy.betterhorses.net.entity;

import icy.betterhorses.net.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.biome.Biome;

import java.util.ArrayList;
import java.util.List;

public enum BanditLook {
    BANDIT(Region.DESERT, "bandit", false, 0x373735),
    BROWN_HAT(Region.DESERT, "bandit_brown_hat", false, 0x402D21),
    BROWN_COAT(Region.DESERT, "bandit_brown_coat", false, 0x373735),
    BROWN(Region.DESERT, "bandit_brown", false, 0x402D21),
    CAPTAIN(Region.DESERT, "captain", true, 0x373735),
    PLAINS(Region.PLAINS, "plains/bandit", false, 0xE2AC71),
    PLAINS_DUN_COAT(Region.PLAINS, "plains/dun_coat", false, 0xE2AC71),
    PLAINS_BROWN_HAT(Region.PLAINS, "plains/brown_hat", false, 0x4F3626),
    PLAINS_BLACK_HAT(Region.PLAINS, "plains/black_hat", false, 0x343431),
    PLAINS_CAPTAIN(Region.PLAINS, "plains/captain", true, 0xE2AC71),
    SAVANNAH(Region.SAVANNAH, "savannah/bandit", false, 0x7E5A45),
    SAVANNAH_TAN_HAT(Region.SAVANNAH, "savannah/tan_hat", false, 0xDDA468),
    SAVANNAH_BLACK_HAT(Region.SAVANNAH, "savannah/black_hat", false, 0x343431),
    SAVANNAH_OCHRE_SHIRT(Region.SAVANNAH, "savannah/ochre_shirt", false, 0x7E5A45),
    SAVANNAH_CREAM_SHIRT(Region.SAVANNAH, "savannah/cream_shirt", false, 0x7E5A45),
    SAVANNAH_CAPTAIN(Region.SAVANNAH, "savannah/captain", true, 0x7E5A45),
    SNOW(Region.SNOW, "snow/bandit", false, -1),
    SNOW_GREY_PARKA(Region.SNOW, "snow/grey_parka", false, -1),
    SNOW_CAPTAIN(Region.SNOW, "snow/captain", true, -1),
    TAIGA(Region.TAIGA, "taiga/bandit", false, 0x8D6652),
    TAIGA_GREEN_COAT(Region.TAIGA, "taiga/green_coat", false, 0x8D6652),
    TAIGA_DARK_COAT(Region.TAIGA, "taiga/dark_coat", false, 0x8D6652),
    TAIGA_CAPTAIN(Region.TAIGA, "taiga/captain", true, 0x8D6652);

    private static final BanditLook[] ALL = values();

    public final Region region;
    public final String texture;
    public final boolean captain;
    private final int hatColor;

    BanditLook(Region region, String texture, boolean captain, int hatColor) {
        this.region = region;
        this.texture = texture;
        this.captain = captain;
        this.hatColor = hatColor;
    }

    public ItemStack hat() {
        if (hatColor < 0) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(captain ? ModItems.CAPTAIN_HAT : ModItems.COWBOY_HAT);
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(hatColor));
        return stack;
    }

    public static BanditLook byId(int id) {
        return ALL[Math.clamp(id, 0, ALL.length - 1)];
    }

    public static BanditLook pick(Holder<Biome> biome, boolean captain, RandomSource random) {
        Region region = Region.of(biome);
        List<BanditLook> pool = new ArrayList<>();
        for (BanditLook look : ALL) {
            if (look.region == region && look.captain == captain) {
                pool.add(look);
            }
        }
        return pool.get(random.nextInt(pool.size()));
    }

    public enum Region {
        DESERT("is_desert"),
        PLAINS(),
        SAVANNAH("is_savanna", "is_badlands"),
        SNOW("is_snowy", "is_icy"),
        TAIGA("is_taiga");

        private static final Region[] ORDER = {SNOW, DESERT, SAVANNAH, TAIGA};

        private final List<TagKey<Biome>> tags = new ArrayList<>();

        Region(String... tags) {
            for (String t : tags) {
                this.tags.add(TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("c", t)));
            }
        }

        public static Region of(Holder<Biome> biome) {
            for (Region r : ORDER) {
                for (TagKey<Biome> tag : r.tags) {
                    if (biome.is(tag)) {
                        return r;
                    }
                }
            }
            return PLAINS;
        }
    }
}
