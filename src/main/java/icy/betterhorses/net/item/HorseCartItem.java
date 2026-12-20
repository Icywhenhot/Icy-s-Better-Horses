package icy.betterhorses.net.item;

import icy.betterhorses.net.entity.CartType;
import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

public class HorseCartItem extends Item {

    private static final String SETUP = "Cart";

    public HorseCartItem(Properties properties) {
        super(properties);
    }

    private static CompoundTag setup(ItemStack stack) {
        CompoundTag tag = stack.getTagElement(SETUP);
        return tag == null ? new CompoundTag() : tag;
    }

    private static void write(ItemStack stack, Consumer<CompoundTag> change) {
        change.accept(stack.getOrCreateTagElement(SETUP));
    }

    public static @Nullable CartType storedType(ItemStack stack) {
        CompoundTag tag = stack.getTagElement(SETUP);
        return tag == null || !tag.contains("Type", Tag.TAG_STRING) ? null : CartType.byId(tag.getString("Type"));
    }

    public static void setType(ItemStack stack, CartType type) {
        stack.getOrCreateTagElement(SETUP).putString("Type", type.id());
    }

    public static boolean partHidden(ItemStack stack, String part) {
        CompoundTag tag = stack.getTagElement(SETUP);
        return tag != null && tag.getCompound("Hidden").getBoolean(part);
    }

    public static void setPartHidden(ItemStack stack, String part, boolean hidden) {
        CompoundTag setup = stack.getOrCreateTagElement(SETUP);
        CompoundTag parts = setup.getCompound("Hidden");
        if (hidden) {
            parts.putBoolean(part, true);
        } else {
            parts.remove(part);
        }
        setup.put("Hidden", parts);
    }

    public static ItemStack fitting(ItemStack stack, CartType.Attachment slot) {
        String id = setup(stack).getCompound("Fit").getString(slot.name());
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.tryParse(id)).map(ItemStack::new).orElse(ItemStack.EMPTY);
    }

    public static void setFitting(ItemStack stack, CartType.Attachment slot, ItemStack fitted) {
        write(stack, tag -> {
            CompoundTag fit = tag.getCompound("Fit");
            if (fitted.isEmpty()) {
                fit.remove(slot.name());
            } else {
                fit.putString(slot.name(), BuiltInRegistries.ITEM.getKey(fitted.getItem()).toString());
            }
            tag.put("Fit", fit);
        });
    }

    public static CompoundTag furnace(ItemStack stack) {
        return setup(stack).getCompound("Furnace");
    }

    public static void setFurnace(ItemStack stack, CompoundTag furnace) {
        write(stack, tag -> {
            if (furnace.isEmpty()) {
                tag.remove("Furnace");
            } else {
                tag.put("Furnace", furnace);
            }
        });
    }

    public static ListTag chest(ItemStack stack, boolean left) {
        return setup(stack).getList(left ? "ChestLeft" : "ChestRight", Tag.TAG_COMPOUND);
    }

    public static void setChest(ItemStack stack, boolean left, ListTag items) {
        write(stack, tag -> tag.put(left ? "ChestLeft" : "ChestRight", items));
    }

    public static Optional<UUID> partner(ItemStack stack) {
        CompoundTag tag = setup(stack);
        return tag.hasUUID("Partner") ? Optional.of(tag.getUUID("Partner")) : Optional.empty();
    }

    public static void setPartner(ItemStack stack, @Nullable UUID partner) {
        write(stack, tag -> {
            if (partner == null) {
                tag.remove("Partner");
            } else {
                tag.putUUID("Partner", partner);
            }
        });
    }

    public static int pickup(ItemStack stack) {
        CompoundTag tag = stack.getTagElement(SETUP);
        return tag == null || !tag.contains("Pickup", Tag.TAG_INT) ? HorseCartEntity.PICKUP_DEFAULT : tag.getInt("Pickup");
    }

    public static void setPickup(ItemStack stack, int mask) {
        stack.getOrCreateTagElement(SETUP).putInt("Pickup", mask);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        CartType type = storedType(stack);
        if (type != null) {
            lines.add(type.displayName().withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() != Direction.UP) {
            return InteractionResult.PASS;
        }

        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (!(context.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.SUCCESS;
        }

        BlockPos above = context.getClickedPos().above();
        Vec3 pos = new Vec3(above.getX() + 0.5D, above.getY(), above.getZ() + 0.5D);
        HorseCartEntity cart = HorseCartEntity.place(level, pos, player.getYRot() + 180.0F, context.getItemInHand());
        if (cart == null) {
            return InteractionResult.PASS;
        }

        if (!player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}
