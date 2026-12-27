package com.github.starcatcher21.starfarm.mixin;

import com.github.starcatcher21.starfarm.data.CropGrowthData;
import com.github.starcatcher21.starfarm.data.GrowTime;
import com.github.starcatcher21.starfarm.mixinInterfaces.CropInterface;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SweetBerryBushBlock.class)
public class SweetBerryMixin implements CropInterface {

    @Inject(at = @At("HEAD"), method = "useWithoutItem")
    private void starfarm$onUseWithoutItem(BlockState state, net.minecraft.world.level.Level level, BlockPos pos,
                                           Player player, BlockHitResult hitResult,
                                           CallbackInfoReturnable<InteractionResult> cir) {
        if (state.getValue(SweetBerryBushBlock.AGE) > 1 && level instanceof ServerLevel serverLevel) {
            int regrowTime = this.starfarm$regrowTime(state, serverLevel, pos);
            int growTime = this.starfarm$growTime(state, serverLevel, pos);
            if (regrowTime > 0) {
                CropGrowthData data = serverLevel.getDataStorage().computeIfAbsent(CropGrowthData.TYPE);
                int progress = Math.max(0, growTime - regrowTime);
                data.setProgress(pos.asLong(), progress);
            }
        }
    }

    @Inject(at = @At("HEAD"), method = "randomTick", cancellable = true)
    public void starfarm$isRandomlyTicking(final BlockState state, final ServerLevel level,
                                           final BlockPos pos, final RandomSource random,
                                           CallbackInfo ci) {
        ci.cancel();
    }

    @Override
    public void starfarm$daily(BlockState state, ServerLevel level, BlockPos pos) {
        if (level.getRawBrightness(pos, 0) < 9) {
            return;
        }

        int maxAge = SweetBerryBushBlock.MAX_AGE;
        int currentAge = state.getValue(SweetBerryBushBlock.AGE);
        if (currentAge >= maxAge) {
            return;
        }

        int growTime = this.starfarm$growTime(state, level, pos);
        if (growTime <= 0) {
            return;
        }

        CropGrowthData data = level.getDataStorage()
                .computeIfAbsent(CropGrowthData.TYPE);
        long key = pos.asLong();

        Integer stored = data.getProgress(key);
        int progress;
        if (currentAge == 0) {
            progress = stored != null ? stored : 0;
        } else {
            int fromAge = (currentAge * growTime) / Math.max(1, maxAge);
            progress = stored != null ? Math.max(stored, fromAge) : fromAge;
        }

        progress++;
        int newAge = Math.min(maxAge, (progress * maxAge) / growTime);

        if (newAge > currentAge) {
            level.setBlock(pos, state.setValue(SweetBerryBushBlock.AGE, newAge), 2);
        }

        if (progress >= growTime || newAge >= maxAge) {
            data.clearProgress(key);
        } else {
            data.setProgress(key, progress);
        }
    }

    @Override
    public int starfarm$growTime(BlockState state, ServerLevel level, BlockPos pos) {
        for (GrowTime gt : GrowTime.list) {
            if (state.getBlock().equals(gt.PLANT.getBlock())) {
                return gt.GROWTIME;
            }
        }
        return 7;
    }

    @Override
    public int starfarm$regrowTime(BlockState state, ServerLevel level, BlockPos pos) {
        for (GrowTime gt : GrowTime.list) {
            if (state.getBlock().equals(gt.PLANT.getBlock())) {
                return gt.REGROWTIME;
            }
        }
        return 0;
    }
}
