package icy.betterhorses.net;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BundleItem;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import icy.betterhorses.net.entity.BhBreedDonkey;
import org.jetbrains.annotations.Nullable;

public final class BhHorseStorage {

    private BhHorseStorage() {}

    public static int chestLimit(AbstractHorse horse, ItemStack stack) {
        int limit = stack.getMaxStackSize();
        if (!(horse instanceof BhBreedDonkey) || stack.isEmpty() || limit != 1 && limit != 16
                || !stack.getItem().canFitInsideContainerItems() || stack.getItem() instanceof BundleItem
                || stack.has(DataComponents.CONTAINER) || stack.has(DataComponents.BUNDLE_CONTENTS)
                || stack.has(DataComponents.CONTAINER_LOOT)
                || ItemStorage.ITEM.find(stack, ContainerItemContext.withConstant(stack)) != null) {
            return limit;
        }
        return limit == 16 ? 32 : 8;
    }

    public static void writeContainer(CompoundTag tag, String key, SimpleContainer container,
                                      HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            CompoundTag entry = new CompoundTag();
            entry.putByte("Slot", (byte) i);
            list.add(stack.save(registries, entry));
        }
        tag.put(key, list);
    }

    public static void readContainer(CompoundTag tag, String key, SimpleContainer container,
                                     HolderLookup.Provider registries) {
        container.clearContent();
        ListTag list = tag.getList(key, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            int slot = entry.getByte("Slot") & 255;
            if (slot < 0 || slot >= container.getContainerSize()) {
                continue;
            }
            container.setItem(slot, ItemStack.parse(registries, entry).orElse(ItemStack.EMPTY));
        }
    }

    public static void restoreUpgradedSaddle(@Nullable SimpleContainer inventory, CompoundTag tag,
                                             HolderLookup.Provider registries) {
        if (inventory == null || !inventory.getItem(0).isEmpty()) {
            return;
        }
        ItemStack saddle = tag.contains("SaddleItem", Tag.TAG_COMPOUND)
                ? ItemStack.parse(registries, tag.getCompound("SaddleItem")).orElse(ItemStack.EMPTY)
                : ItemStack.EMPTY;
        if (saddle.is(ModItems.UPGRADED_SADDLE)) {
            inventory.setItem(0, saddle);
        }
    }

    public static @Nullable BlockPos readLegacyBlockPos(CompoundTag tag, String keyPrefix) {
        if (!tag.contains(keyPrefix + "X", Tag.TAG_INT)
                || !tag.contains(keyPrefix + "Y", Tag.TAG_INT)
                || !tag.contains(keyPrefix + "Z", Tag.TAG_INT)) {
            return null;
        }
        return new BlockPos(tag.getInt(keyPrefix + "X"), tag.getInt(keyPrefix + "Y"), tag.getInt(keyPrefix + "Z"));
    }

    public static boolean contains(CompoundTag tag, String key, ItemStack wanted,
                                   HolderLookup.Provider registries) {
        ListTag list = tag.getList(key, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            ItemStack stack = ItemStack.parse(registries, list.getCompound(i)).orElse(ItemStack.EMPTY);
            if (stack.is(wanted.getItem())) return true;
        }
        return false;
    }

    public static void dropContainerContents(AbstractHorse horse, ServerLevel level, SimpleContainer container) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.removeItemNoUpdate(i);
            while (!stack.isEmpty()) {
                horse.spawnAtLocation(stack.split(stack.getMaxStackSize()));
            }
        }
    }
}
