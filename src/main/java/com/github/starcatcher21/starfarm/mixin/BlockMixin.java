package com.github.starcatcher21.starfarm.mixin;

import com.github.starcatcher21.starfarm.data.CropGrowthData;
import com.github.starcatcher21.starfarm.data.GrowTime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

@Mixin(BlockBehaviour.class)
public class BlockMixin {
    @Inject(at = @At("HEAD"), method = "useWithoutItem", cancellable = true)
    private void starfarm$useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (state.getBlock() instanceof CropBlock crop) {
            if (crop.isMaxAge(state)) {
                if (level.isClientSide()) {
                    cir.setReturnValue(InteractionResult.SUCCESS);
                    return;
                }
                if (level instanceof ServerLevel serverLevel) {
                    List<ItemStack> drops = Block.getDrops(state, serverLevel, pos, null, player, player.getMainHandItem());
                    for (ItemStack drop : drops) {
                        if (!player.getInventory().add(drop)) {
                            Block.popResource(serverLevel, pos, drop);
                        }
                    }
                    serverLevel.playSound(null, pos, state.getSoundType().getBreakSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
                    serverLevel.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);

                    GrowTime gt = starfarm$findGrowTime(state, serverLevel);
                    CropGrowthData data = serverLevel.getDataStorage().computeIfAbsent(CropGrowthData.TYPE);
                    long key = pos.asLong();
                    if (gt != null && gt.REGROWTIME > 0) {
                        int progress = Math.max(0, gt.GROWTIME - gt.REGROWTIME);
                        data.setProgress(key, progress);
                        int newAge = Math.min(crop.getMaxAge(), (progress * crop.getMaxAge()) / gt.GROWTIME);
                        serverLevel.setBlock(pos, crop.getStateForAge(newAge), 2);
                    } else {
                        data.clearProgress(key);
                        serverLevel.setBlock(pos, crop.getStateForAge(0), 2);
                    }
                    cir.setReturnValue(InteractionResult.SUCCESS);
                }
            }
        } else if (state.getBlock() instanceof PitcherCropBlock) {
            DoubleBlockHalf half = state.getValue(PitcherCropBlock.HALF);
            BlockPos lowerPos = half == DoubleBlockHalf.UPPER ? pos.below() : pos;
            BlockState lowerState = level.getBlockState(lowerPos);
            if (lowerState.is(state.getBlock()) && lowerState.getValue(PitcherCropBlock.AGE) >= PitcherCropBlock.MAX_AGE) {
                if (level.isClientSide()) {
                    cir.setReturnValue(InteractionResult.SUCCESS);
                    return;
                }
                if (level instanceof ServerLevel serverLevel) {
                    List<ItemStack> drops = Block.getDrops(lowerState, serverLevel, lowerPos, null, player, player.getMainHandItem());
                    for (ItemStack drop : drops) {
                        if (!player.getInventory().add(drop)) {
                            Block.popResource(serverLevel, lowerPos, drop);
                        }
                    }
                    serverLevel.playSound(null, lowerPos, lowerState.getSoundType().getBreakSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
                    serverLevel.gameEvent(player, GameEvent.BLOCK_CHANGE, lowerPos);

                    serverLevel.setBlock(lowerPos.above(), Blocks.AIR.defaultBlockState(), 3);

                    GrowTime gt = starfarm$findGrowTime(lowerState, serverLevel);
                    CropGrowthData data = serverLevel.getDataStorage().computeIfAbsent(CropGrowthData.TYPE);
                    long key = lowerPos.asLong();
                    if (gt != null && gt.REGROWTIME > 0) {
                        int progress = Math.max(0, gt.GROWTIME - gt.REGROWTIME);
                        data.setProgress(key, progress);
                        int newAge = Math.min(PitcherCropBlock.MAX_AGE, (progress * PitcherCropBlock.MAX_AGE) / gt.GROWTIME);
                        serverLevel.setBlock(lowerPos, lowerState.setValue(PitcherCropBlock.AGE, newAge).setValue(PitcherCropBlock.HALF, DoubleBlockHalf.LOWER), 3);
                        if (newAge >= 3) {
                            serverLevel.setBlock(lowerPos.above(), lowerState.setValue(PitcherCropBlock.AGE, newAge).setValue(PitcherCropBlock.HALF, DoubleBlockHalf.UPPER), 3);
                        }
                    } else {
                        data.clearProgress(key);
                        serverLevel.setBlock(lowerPos, lowerState.setValue(PitcherCropBlock.AGE, 0).setValue(PitcherCropBlock.HALF, DoubleBlockHalf.LOWER), 3);
                    }
                    cir.setReturnValue(InteractionResult.SUCCESS);
                }
            }
        }
    }

    @Inject(at = @At("HEAD"), method = "onPlace")
    private void starfarm$onPlace(BlockState state, Level level, BlockPos pos,
                                  BlockState oldState, boolean movedByPiston,
                                  CallbackInfo ci) {
        if (level instanceof ServerLevel serverLevel && state.getBlock() instanceof FarmlandBlock farmlandBlock) {
            serverLevel.scheduleTick(pos, farmlandBlock, 1);
        }
    }

    @Inject(at = @At("HEAD"), method = "affectNeighborsAfterRemoval")
    private void starfarm$affectNeighborsAfterRemoval(BlockState state, ServerLevel serverLevel, BlockPos pos,
                                                     boolean movedByPiston, CallbackInfo ci) {
        BlockState newState = serverLevel.getBlockState(pos);
        if (!state.is(newState.getBlock()) && newState.isAir()) {
            GrowTime gt = starfarm$findGrowTime(state, serverLevel);
            if (gt != null) {
                CropGrowthData data = serverLevel.getDataStorage().computeIfAbsent(CropGrowthData.TYPE);
                data.clearProgress(pos.asLong());
            }
        }
    }

    @Unique
    private static GrowTime starfarm$findGrowTime(BlockState state, ServerLevel level) {
        for (GrowTime gt : GrowTime.list) {
            if (state.getBlock().equals(gt.PLANT.getBlock())) {
                return gt;
            }
            if (gt.PLANT.getBlock() instanceof StemBlock sb) {
                Registry<Block> blocks = level.registryAccess().lookupOrThrow(Registries.BLOCK);
                Optional<Block> fruit = blocks.getOptional(sb.fruit);
                if (fruit.isPresent() && state.is(fruit.get())) {
                    return gt;
                }
            }
        }
        return null;
    }
}
