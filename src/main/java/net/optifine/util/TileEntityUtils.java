package net.optifine.util;
import net.minecraft.world.level.BlockAndTintGetter;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.core.BlockPos;

import net.minecraft.world.IWorldNameable;

public class TileEntityUtils {
	public static String getTileEntityName(BlockAndTintGetter blockAccess, BlockPos blockPos) {
		TileEntity tileentity = blockAccess.getTileEntity(blockPos);
		return getTileEntityName(tileentity);
	}

	public static String getTileEntityName(TileEntity te) {
		if (!(te instanceof IWorldNameable)) {
			return null;
		} else {
			IWorldNameable iworldnameable = (IWorldNameable) te;
			return !iworldnameable.hasCustomName() ? null : iworldnameable.getName();
		}
	}
}
