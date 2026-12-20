package icy.betterhorses.net.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

final class CoachItems {

    private CoachItems() {
    }

    static ListTag save(Container items) {
        ListTag list = new ListTag();
        for (int slot = 0; slot < items.getContainerSize(); slot++) {
            ItemStack stack = items.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            CompoundTag entry = new CompoundTag();
            entry.putInt("Slot", slot);
            entry.put("Item", stack.save(new CompoundTag()));
            list.add(entry);
        }
        return list;
    }

    static void load(ListTag list, Container items) {
        items.clearContent();
        for (Tag raw : list) {
            if (!(raw instanceof CompoundTag entry)) {
                continue;
            }
            int slot = entry.contains("Slot") ? entry.getInt("Slot") : -1;
            if (slot < 0 || slot >= items.getContainerSize()) {
                continue;
            }
            items.setItem(slot, ItemStack.of(entry.getCompound("Item")));
        }
    }
}
