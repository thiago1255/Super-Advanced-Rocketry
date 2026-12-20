package zmaster587.advancedRocketry.tile.multiblock;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import zmaster587.libVulpes.tile.multiblock.TileMultiPowerConsumer;

import javax.annotation.Nonnull;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class TileAnySideConsumer extends TileMultiPowerConsumer {
	private static final Map<Class<?>, Object[][][][]> STRUCTURES = new ConcurrentHashMap<>();

	private int variant; // 0 above, 1 below, 2 behind
	private AxisAlignedBB box;

	protected abstract Object[][][] getBaseStructure();
	protected abstract boolean isViewBlock(Block block);

	protected int getViewStart() { return 2; }
	public int getVariant() { return variant; }

	private static Object[][][] flipY(Object[][][] s) {
		Object[][][] r = new Object[s.length][][];
		for(int y = 0; y < s.length; y++)
			r[y] = s[s.length - 1 - y];
		return r;
	}

	private static Object[][][] swapYZ(Object[][][] s) {
		Object[][][] r = new Object[s[0].length][s.length][];
		for(int y = 0; y < s.length; y++)
			for(int z = 0; z < s[0].length; z++)
				r[z][y] = s[y][z];
		return r;
	}

	protected EnumFacing getViewDirection() {
		if(variant == 0) return EnumFacing.UP;
		if(variant == 1) return EnumFacing.DOWN;
		return getFrontDirection(world.getBlockState(pos)).getOpposite();
	}

	@Override
	public Object[][][] getStructure() {
		return STRUCTURES.computeIfAbsent(getClass(), c -> {
			Object[][][] base = getBaseStructure(), down = flipY(base);
			return new Object[][][][]{base, down, flipY(swapYZ(down))};
		})[variant];
	}

	protected boolean clearView() {
		EnumFacing dir = getViewDirection();
		BlockPos.MutableBlockPos check = new BlockPos.MutableBlockPos(pos.offset(dir, getViewStart()));
		for(int i = getViewStart(); i < 256; i++, check.move(dir)) {
			if(check.getY() <= 0 || check.getY() >= 256 || !world.isBlockLoaded(check)) return true;
			if(!world.isAirBlock(check)) return false;
		}
		return true;
	}

	@Override
	protected boolean completeStructure(IBlockState state) {
		int last = variant, guess = -1;
		for(variant = 0; variant < 3; variant++) {
			if(!isViewBlock(world.getBlockState(pos.offset(getViewDirection())).getBlock())) continue;
			if(super.completeStructure(state)) return true;
			if(guess < 0) guess = variant;
		}
		variant = guess < 0 ? last : guess;
		return super.completeStructure(state);
	}

	@Override
	protected void writeNetworkData(NBTTagCompound nbt) {
		super.writeNetworkData(nbt);
		nbt.setByte("variant", (byte) variant);
	}

	@Override
	protected void readNetworkData(NBTTagCompound nbt) {
		super.readNetworkData(nbt);
		variant = nbt.getByte("variant");
	}

	@Override
	@Nonnull
	public AxisAlignedBB getRenderBoundingBox() {
		if(box == null) box = new AxisAlignedBB(pos.add(-5, -5, -5), pos.add(6, 6, 6));
		return box;
	}
}
