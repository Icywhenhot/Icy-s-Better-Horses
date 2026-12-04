package icy.betterhorses.net.client;

import icy.betterhorses.net.BhStamps;
import icy.betterhorses.net.entity.BhBreedHorse;
import icy.betterhorses.net.registry.BreedCoatSet;
import icy.lib.IcyBooks;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Map;

public final class BhHandbookPreview implements IcyBooks.Preview {
    private static final float WALK = 0.35F;
    private static final float TROT = 0.68F;
    private static final float GALLOP = 1.0F;

    @Override
    public void tick(Entity entity, Map<String, String> state) {
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        float speed = switch (state.getOrDefault("gait", "")) {
            case "trot" -> TROT;
            case "gallop" -> GALLOP;
            default -> WALK;
        };
        living.walkAnimation.update(speed, 0.4F, living.isBaby() ? 3.0F : 1.0F);
    }

    @Override
    public void style(Entity entity, Map<String, String> state) {
        if (!(entity instanceof BhBreedHorse horse)) {
            return;
        }
        BreedCoatSet coats = horse.bhCoatSet();
        int count = Math.max(1, coats.count());
        int coat = Math.floorMod(number(state.get("coat")), count);
        state.put("coat", Integer.toString(coat));
        if (horse.bhCoat() != coat) {
            horse.bhSetCoat(coat);
        }
        state.put("coatname", coats.displayName(coat).getString());
        state.put("coatcount", (coat + 1) + " / " + count);
    }

    public static void stamps(Map<String, String> state) {
        state.keySet().removeIf(k -> k.startsWith("stamp."));
        Player player = Minecraft.getInstance().player;
        List<String> have = player == null || !player.hasData(BhStamps.STAMPS) ? null : player.getData(BhStamps.STAMPS);
        if (have == null) {
            return;
        }
        for (String stamp : have) {
            int cut = stamp.lastIndexOf('/');
            if (cut > 0) {
                state.put("stamp." + stamp.substring(0, cut) + "." + stamp.substring(cut + 1), "yes");
            }
        }
    }

    private static int number(String raw) {
        if (raw == null || raw.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
