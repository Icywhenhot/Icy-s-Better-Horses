package icy.betterhorses.net;

import icy.lib.IcyBooks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Map;

public final class BhBookmark {

    private static final ResourceLocation HANDBOOK = ResourceLocation.fromNamespaceAndPath(IcysBetterHorses.RESOURCE_NAMESPACE, "stable_handbook");

    private static @Nullable HorseBreed marked;

    private BhBookmark() {}

    public static boolean click(Player player, Entity target, InteractionHand hand) {
        if (!(target instanceof AbstractHorse horse) || player.isSpectator() || player.isSecondaryUseActive()
                || !player.getItemInHand(hand).is(ModItems.STABLE_HANDBOOK)) {
            return false;
        }
        HorseBreed breed = IHorseData.of(horse).bh_getBreed();
        if (BhStamps.entry(breed) == null) {
            return false;
        }
        if (player.level().isClientSide()) {
            marked = breed;
            IcyBooks.open(HANDBOOK);
        }
        return true;
    }

    public static void turn(Map<String, String> state) {
        if (marked == null) {
            return;
        }
        HorseBreed breed = marked;
        marked = null;
        String entry = BhStamps.entry(breed);
        String type = switch (entry) {
            case "zombie", "husk", "drowned" -> "zombie";
            case "skeleton", "stray", "sculk" -> "skeleton";
            default -> breed.builtInArchetype().name().toLowerCase(Locale.ROOT);
        };
        boolean mule = entry.equals("medium_mule");
        boolean donkey = mule || breed.isDonkey();
        boolean undead = type.equals("zombie") || type.equals("skeleton");
        state.put("tab", donkey ? "donkeys" : undead ? "undead" : "horses");
        state.put("class", donkey ? "" : type);
        state.put("pack", mule ? "mule" : "");
        state.put("breed", entry);
        for (String key : new String[]{"page", "coat", "gait"}) {
            state.put(key, "");
        }
    }
}
