package icy.betterhorses.net.mixin;

import icy.betterhorses.net.BhStampHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(Player.class)
public abstract class PlayerStampsMixin implements BhStampHolder {

    @Unique private List<String> bh_stamps = List.of();

    @Override
    public List<String> bh_stamps() {
        return this.bh_stamps;
    }

    @Override
    public void bh_setStamps(List<String> stamps) {
        this.bh_stamps = List.copyOf(stamps);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void bh_saveStamps(CompoundTag tag, CallbackInfo ci) {
        if (this.bh_stamps.isEmpty()) {
            return;
        }
        ListTag list = new ListTag();
        for (String stamp : this.bh_stamps) {
            list.add(StringTag.valueOf(stamp));
        }
        tag.put("BH_Stamps", list);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void bh_readStamps(CompoundTag tag, CallbackInfo ci) {
        ListTag list = tag.getList("BH_Stamps", Tag.TAG_STRING);
        List<String> read = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            read.add(list.getString(i));
        }
        this.bh_stamps = List.copyOf(read);
    }
}
