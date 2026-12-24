package icy.betterhorses.net.item;

import icy.betterhorses.net.entity.CartType;
import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

public class HorseCartItem extends Item {

    private static final String SETUP = "Cart";

    public HorseCartItem(Properties properties) {
        super(properties);
    }

    private static CompoundTag setup(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompoundOrEmpty(SETUP);
    }

    private static void write(ItemStack stack, Consumer<CompoundTag> change) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            CompoundTag setup = tag.getCompoundOrEmpty(SETUP);
            change.accept(setup);
            tag.put(SETUP, setup);
        });
    }

    public static @Nullable CartType storedType(ItemStack stack) {
        return setup(stack).getString("Type").map(CartType::byId).orElse(null);
    }

    public static void setType(ItemStack stack, CartType type) {
        write(stack, tag -> tag.putString("Type", type.id()));
    }

    public static boolean partHidden(ItemStack stack, String part) {
        return setup(stack).getCompoundOrEmpty("Hidden").getBooleanOr(part, false);
    }

    public static void setPartHidden(ItemStack stack, String part, boolean hidden) {
        write(stack, tag -> {
            CompoundTag parts = tag.getCompoundOrEmpty("Hidden");
            if (hidden) {
                parts.putBoolean(part, true);
            } else {
                parts.remove(part);
            }
            tag.put("Hidden", parts);
        });
    }

    public static ItemStack fitting(ItemStack stack, CartType.Attachment slot) {
        return setup(stack).getCompoundOrEmpty("Fit").getString(slot.name())
                .map(Identifier::tryParse)
                .flatMap(id -> BuiltInRegistries.ITEM.getOptional(id))
                .map(ItemStack::new)
                .orElse(ItemStack.EMPTY);
    }

    public static void setFitting(ItemStack stack, CartType.Attachment slot, ItemStack fitted) {
        write(stack, tag -> {
            CompoundTag fit = tag.getCompoundOrEmpty("Fit");
            if (fitted.isEmpty()) {
                fit.remove(slot.name());
            } else {
                fit.putString(slot.name(), BuiltInRegistries.ITEM.getKey(fitted.getItem()).toString());
            }
            tag.put("Fit", fit);
        });
    }

    public static CompoundTag furnace(ItemStack stack) {
        return setup(stack).getCompoundOrEmpty("Furnace");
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
        return setup(stack).getListOrEmpty(left ? "ChestLeft" : "ChestRight");
    }

    public static void setChest(ItemStack stack, boolean left, ListTag items) {
        write(stack, tag -> tag.put(left ? "ChestLeft" : "ChestRight", items));
    }

    public static Optional<UUID> partner(ItemStack stack) {
        return setup(stack).read("Partner", UUIDUtil.CODEC);
    }

    public static void setPartner(ItemStack stack, @Nullable UUID partner) {
        write(stack, tag -> {
            if (partner == null) {
                tag.remove("Partner");
            } else {
                tag.store("Partner", UUIDUtil.CODEC, partner);
            }
        });
    }

    public static @Nullable UUID bedId(ItemStack stack) {
        return setup(stack).read("BedId", UUIDUtil.CODEC).orElse(null);
    }

    public static void setBedId(ItemStack stack, @Nullable UUID id) {
        if (id == null && bedId(stack) == null) {
            return;
        }
        write(stack, tag -> {
            if (id == null) {
                tag.remove("BedId");
            } else {
                tag.store("BedId", UUIDUtil.CODEC, id);
            }
        });
    }

    public static int pickup(ItemStack stack) {
        return setup(stack).getIntOr("Pickup", HorseCartEntity.PICKUP_DEFAULT);
    }

    public static void setPickup(ItemStack stack, int mask) {
        write(stack, tag -> tag.putInt("Pickup", mask));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> lines, TooltipFlag flag) {
        CartType type = storedType(stack);
        if (type != null) {
            lines.accept(type.displayName().withStyle(ChatFormatting.GRAY));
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

        ItemStack stack = context.getItemInHand();
        stack.consume(1, player);
        return InteractionResult.CONSUME;
    }
}
