package com.clutchkit.client;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Blok ile ilgili kucuk yardimcilar. */
public final class BlockUtil {
	private static final Direction[] SUPPORT_ORDER = {
		Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP
	};

	private BlockUtil() {
	}

	/** Bu konumda carpilabilir (kati) bir blok var mi? */
	public static boolean solid(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return !state.getCollisionShape(level, pos).isEmpty();
	}

	/** Bu konuma blok koyulabilir mi (hava veya su/lav)? */
	public static boolean replaceable(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.isAir() || !state.getFluidState().isEmpty();
	}

	/**
	 * pos konumuna blok koymak icin tiklanacak komsu blogu bulur.
	 * Once alt tarafa, sonra yanlara (duvar), en son uste bakar.
	 * Uygun komsu yoksa null doner.
	 */
	public static BlockHitResult supportClick(Level level, BlockPos pos) {
		for (Direction d : SUPPORT_ORDER) {
			BlockPos support = pos.relative(d);
			BlockState state = level.getBlockState(support);

			if (state.isAir() || state.hasBlockEntity() || state.getCollisionShape(level, support).isEmpty()) {
				continue;
			}

			Direction face = d.getOpposite();
			Vec3 location = Vec3.atCenterOf(support).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
			return new BlockHitResult(location, face, support, false);
		}

		return null;
	}
}
