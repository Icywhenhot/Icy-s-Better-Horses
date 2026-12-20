package icy.betterhorses.net;

import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

public interface ICoachSleeper {

    void bh_sleepInCoach(HorseCartEntity coach, BlockPos pos);

    @Nullable HorseCartEntity bh_sleepingCoach();
}
