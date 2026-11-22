package icy.betterhorses.net.item;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.SpawnEggItem;

public class BhSpawnEggItem extends SpawnEggItem {

    public BhSpawnEggItem(EntityType<? extends Mob> type, int background, int highlight, Properties properties) {
        super(type, background, highlight, properties);
    }

    @Override
    public int getColor(int tintIndex) {
        return -1;
    }
}
