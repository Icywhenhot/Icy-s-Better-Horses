package icy.betterhorses.net.entity;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

final class CoachItems {

    private CoachItems() {
    }

    static ListTag save(Container items, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (int slot = 0; slot < items.getContainerSize(); slot++) {
            ItemStack stack = items.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            int index = slot;
            ItemStack.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack)
                    .ifSuccess(encoded -> {
                        CompoundTag entry = new CompoundTag();
                        entry.putInt("Slot", index);
                        entry.put("Item", encoded);
                        list.add(entry);
                    });
        }
        return list;
    }

    static void load(ListTag list, Container items, HolderLookup.Provider registries) {
        items.clearContent();
        for (Tag raw : list) {
            if (!(raw instanceof CompoundTag entry)) {
                continue;
            }
            int slot = entry.contains("Slot") ? entry.getInt("Slot") : -1;
            Tag item = entry.get("Item");
            if (slot < 0 || slot >= items.getContainerSize() || item == null) {
                continue;
            }
            ItemStack.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), item)
                    .ifSuccess(stack -> items.setItem(slot, stack));
        }
    }
}
