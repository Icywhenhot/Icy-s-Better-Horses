package icy.betterhorses.net.client.render;

import icy.betterhorses.net.IcysBetterHorses;
import icy.betterhorses.net.ModItems;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public final class BhTackTextures {

    public static final BhTackTextures BELGIAN = new BhTackTextures("belgian");
    public static final BhTackTextures FRIESIAN = new BhTackTextures("friesian");
    public static final BhTackTextures HAFLINGER = new BhTackTextures("haflinger");
    public static final BhTackTextures ICELANDIC = new BhTackTextures("icelandic");
    public static final BhTackTextures MEDIUM = new BhTackTextures("medium");
    public static final BhTackTextures PERCHERON = new BhTackTextures("percheron");
    public static final BhTackTextures SHIRE = new BhTackTextures("shire");
    public static final BhTackTextures SMALL = new BhTackTextures("small");
    public static final BhTackTextures ANDALUSIAN_DONKEY = new BhTackTextures("andalusian_donkey");
    public static final BhTackTextures ASINARA_DONKEY = new BhTackTextures("asinara_donkey");
    public static final BhTackTextures MAMMOTH_DONKEY = new BhTackTextures("mammoth_donkey");
    public static final BhTackTextures MINIATURE_DONKEY = new BhTackTextures("miniature_donkey");
    public static final BhTackTextures PEGA_DONKEY = new BhTackTextures("pega_donkey");
    public static final BhTackTextures POITOU_DONKEY = new BhTackTextures("poitou_donkey");
    public static final BhTackTextures ZAMORANO_DONKEY = new BhTackTextures("zamorano_donkey");
    public static final BhTackTextures MULE = new BhTackTextures("mule");
    public static final BhTackTextures SMALL_MULE = new BhTackTextures("small_mule");
    public static final BhTackTextures LARGE_MULE = new BhTackTextures("large_mule");
    public static final BhTackTextures GIGANTEUS = new BhTackTextures("giganteus");
    public static final BhTackTextures PRZEWALSKI = new BhTackTextures("przewalski");
    public static final BhTackTextures TARPAN = new BhTackTextures("tarpan");

    private static final BhTackTextures[] ALL = {BELGIAN, FRIESIAN, HAFLINGER, ICELANDIC, MEDIUM, PERCHERON, SHIRE, SMALL,
            ANDALUSIAN_DONKEY, ASINARA_DONKEY, MAMMOTH_DONKEY, MINIATURE_DONKEY,
            PEGA_DONKEY, POITOU_DONKEY, ZAMORANO_DONKEY, MULE, SMALL_MULE, LARGE_MULE, GIGANTEUS, PRZEWALSKI, TARPAN};

    private final String base;
    private final Map<Item, Identifier> armors = new HashMap<>();
    private final Map<DyeColor, Identifier> carpets = new EnumMap<>(DyeColor.class);
    private final Identifier saddle;
    private final Identifier saddleUpgraded;
    private final Identifier chest;
    private final Identifier enderChest;

    private final Identifier armorLeather;
    private final Identifier armorCopper;
    private final Identifier armorIron;
    private final Identifier armorGold;
    private final Identifier armorDiamond;
    private final Identifier armorNetherite;
    private final Identifier armorGeneric;

    private BhTackTextures(String breed) {
        this.base = "textures/entity/horse/" + breed + "/";
        this.saddle = tex(base, "saddle");
        this.saddleUpgraded = tex(base, "saddle_upgraded");
        this.chest = tex(base, "chest");
        this.enderChest = tex(base, "ender_chest");
        this.armorLeather = tex(base, "armor_leather");
        this.armorCopper = tex(base, "armor_copper");
        this.armorIron = tex(base, "armor_iron");
        this.armorGold = tex(base, "armor_gold");
        this.armorDiamond = tex(base, "armor_diamond");
        this.armorNetherite = tex(base, "armor_netherite");
        this.armorGeneric = tex(base, "armor_generic");
        for (DyeColor color : DyeColor.values()) {
            this.carpets.put(color, tex(base, "carpet/" + color.getName()));
        }
    }

    public static void register() {
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                new SimpleSynchronousResourceReloadListener() {
                    @Override
                    public Identifier getFabricId() {
                        return Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, "tack_textures");
                    }

                    @Override
                    public void onResourceManagerReload(ResourceManager manager) {
                        for (BhTackTextures t : ALL) {
                            t.armors.clear();
                        }
                    }
                });
    }

    private static Identifier tex(String base, String name) {
        return Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID, base + name + ".png");
    }

    public Identifier chest(boolean ender) {
        return ender ? enderChest : chest;
    }

    public Identifier saddle(ItemStack stack) {
        return stack.is(ModItems.UPGRADED_SADDLE) ? saddleUpgraded : saddle;
    }

    public Identifier carpet(DyeColor color) {
        return carpets.get(color);
    }

    public Identifier armor(ItemStack stack) {
        return armors.computeIfAbsent(stack.getItem(), this::lookup);
    }

    private Identifier lookup(Item item) {
        Identifier key = BuiltInRegistries.ITEM.getKey(item);
        Identifier named = named(key.getNamespace(), key.getPath());
        if (named != null) {
            return named;
        }
        if (key.getPath().startsWith("waxed_")) {
            named = named(key.getNamespace(), key.getPath().substring("waxed_".length()));
            if (named != null) {
                return named;
            }
        }
        if (item == Items.LEATHER_HORSE_ARMOR) {
            return armorLeather;
        }
        if (item == Items.COPPER_HORSE_ARMOR) {
            return armorCopper;
        }
        if (item == Items.IRON_HORSE_ARMOR) {
            return armorIron;
        }
        if (item == Items.GOLDEN_HORSE_ARMOR) {
            return armorGold;
        }
        if (item == Items.DIAMOND_HORSE_ARMOR) {
            return armorDiamond;
        }
        if (item == Items.NETHERITE_HORSE_ARMOR || key.getPath().equals("netherite_horse_armor")) {
            return armorNetherite;
        }
        return armorGeneric;
    }

    private Identifier named(String namespace, String path) {
        Identifier texture = Identifier.fromNamespaceAndPath(IcysBetterHorses.MOD_ID,
                base + "armor/" + namespace + "/" + path + ".png");
        return Minecraft.getInstance().getResourceManager().getResource(texture).isPresent() ? texture : null;
    }
}
