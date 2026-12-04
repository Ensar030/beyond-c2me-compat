package dev.ohnelags.beyondc2me.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The Beyond's RisingBlockEntity#onGround() reads the block above the entity with
 * Level#getBlockState. If that chunk is not loaded, the call loads it synchronously,
 * which deadlocks / stalls together with C2ME's threaded chunk system.
 * Unloaded chunks are treated as air instead, so nothing gets loaded.
 */
@Mixin(targets = "com.thebeyond.common.entity.RisingBlockEntity")
public abstract class RisingBlockEntityMixin {
    @WrapOperation(method = "onGround", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    @SuppressWarnings("deprecation") // vanilla marks hasChunkAt deprecated, but it is the non-loading check we need
    private BlockState compat$noChunkLoad(Level level, BlockPos pos, Operation<BlockState> original) {
        return level.hasChunkAt(pos) ? original.call(level, pos) : Blocks.AIR.defaultBlockState();
    }
}
