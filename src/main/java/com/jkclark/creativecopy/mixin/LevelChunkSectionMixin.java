package com.jkclark.creativecopy.mixin;

import com.jkclark.creativecopy.ChangeTracker;
import com.jkclark.creativecopy.SectionOwner;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Edit mods such as Axiom set blocks on a chunk's sections directly, never going through
 * {@code LevelChunk.setBlockState}, so the sections have to be tracked too.
 */
@Mixin(LevelChunkSection.class)
public abstract class LevelChunkSectionMixin implements SectionOwner {
	@Unique
	private Level creativecopy$level;
	@Unique
	private int creativecopy$chunkX;
	@Unique
	private int creativecopy$sectionY;
	@Unique
	private int creativecopy$chunkZ;

	@Override
	public void creativecopy$setOwner(final Level level, final int chunkX, final int sectionY, final int chunkZ) {
		this.creativecopy$level = level;
		this.creativecopy$chunkX = chunkX;
		this.creativecopy$sectionY = sectionY;
		this.creativecopy$chunkZ = chunkZ;
	}

	@Inject(method = "setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;", at = @At("RETURN"))
	private void creativecopy$trackChange(
		final int x, final int y, final int z, final BlockState newState, final boolean checkThreading, final CallbackInfoReturnable<BlockState> cir
	) {
		if (this.creativecopy$level instanceof ServerLevel level) {
			BlockPos pos = new BlockPos((this.creativecopy$chunkX << 4) + x, (this.creativecopy$sectionY << 4) + y, (this.creativecopy$chunkZ << 4) + z);
			ChangeTracker.onBlockChanged(level, pos, cir.getReturnValue(), newState);
		}
	}
}
