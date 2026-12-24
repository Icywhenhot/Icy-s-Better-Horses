package icy.betterhorses.net.item;

import icy.betterhorses.net.entity.CartType;
import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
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
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompound(SETUP);
    }

    private static void write(ItemStack stack, Consumer<CompoundTag> change) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            CompoundTag setup = tag.getCompound(SETUP);
            change.accept(setup);
            tag.put(SETUP, setup);
        });
    }

    public static @Nullable CartType storedType(ItemStack stack) {
        CompoundTag tag = setup(stack);
        return !tag.contains("Type", Tag.TAG_STRING) ? null : CartType.byId(tag.getString("Type"));
    }

    public static void setType(ItemStack stack, CartType type) {
        write(stack, tag -> tag.putString("Type", type.id()));
    }

    public static boolean partHidden(ItemStack stack, String part) {
        return setup(stack).getCompound("Hidden").getBoolean(part);
    }

    public static void setPartHidden(ItemStack stack, String part, boolean hidden) {
        write(stack, tag -> {
            CompoundTag parts = tag.getCompound("Hidden");
            if (hidden) {
                parts.putBoolean(part, true);
            } else {
                parts.remove(part);
            }
            tag.put("Hidden", parts);
        });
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

    public static @Nullable UUID bedId(ItemStack stack) {
        CompoundTag tag = setup(stack);
        return tag.hasUUID("BedId") ? tag.getUUID("BedId") : null;
    }

    public static void setBedId(ItemStack stack, @Nullable UUID id) {
        if (id == null && bedId(stack) == null) {
            return;
        }
        write(stack, tag -> {
            if (id == null) {
                tag.remove("BedId");
            } else {
                tag.putUUID("BedId", id);
            }
        });
    }

    public static int pickup(ItemStack stack) {
        CompoundTag tag = setup(stack);
        return !tag.contains("Pickup", Tag.TAG_INT) ? HorseCartEntity.PICKUP_DEFAULT : tag.getInt("Pickup");
    }

    public static void setPickup(ItemStack stack, int mask) {
        write(stack, tag -> tag.putInt("Pickup", mask));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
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

        context.getItemInHand().consume(1, player);
        return InteractionResult.CONSUME;
    }
}
