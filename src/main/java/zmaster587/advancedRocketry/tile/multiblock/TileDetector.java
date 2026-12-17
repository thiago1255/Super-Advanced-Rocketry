package zmaster587.advancedRocketry.tile.multiblock;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import zmaster587.advancedRocketry.api.ARConfiguration;
import zmaster587.advancedRocketry.api.DataStorage.DataType;
import zmaster587.advancedRocketry.api.stations.ISpaceObject;
import zmaster587.advancedRocketry.stations.SpaceObjectManager;
import zmaster587.advancedRocketry.tile.hatch.TileDataBus;
import zmaster587.libVulpes.tile.multiblock.TileMultiPowerConsumer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class TileDetector extends TileMultiPowerConsumer {

	private static final Map<Class<?>, Object[][][][]> STRUCTURES = new ConcurrentHashMap<>();

	private TileDataBus bus;
	private boolean active;
	private int variant; // 0 above, 1 below, 2 behind

	protected abstract int getInterval();
	protected abstract int getDataAmount();
	protected abstract DataType getDataType();
	protected abstract int getPowerPerTick();
	protected abstract Block getViewBlock();
	protected abstract Object[][][] getBaseStructure();

	//for the render
	public boolean isActive() { return active; }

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

	protected int getViewStart() { return 2; }

	@Override
	public Object[][][] getStructure() {
		return STRUCTURES.computeIfAbsent(getClass(), c -> {
			Object[][][] base = getBaseStructure(), down = flipY(base);
			return new Object[][][][]{base, down, flipY(swapYZ(down))};
		})[variant];
	}

	protected boolean inStation() {
		return
			world.provider.getDimension() == ARConfiguration.getCurrentConfig().spaceDimId
			&&
			SpaceObjectManager.getSpaceManager().getSpaceStationFromBlockCoords(pos) != null;
	}

	private static final double VIEW_COS = Math.cos(Math.toRadians(36));

	protected boolean stationCondition() {
		ISpaceObject station = SpaceObjectManager.getSpaceManager().getSpaceStationFromBlockCoords(pos);
		if(station == null) return false;
		int vy = getViewDirection().getFrontOffsetY();
		if(station.getDeltaRotation(vy == 0 ? EnumFacing.UP : EnumFacing.EAST) == 0) return false;
		double e = Math.toRadians(station.getRotation(EnumFacing.EAST) * 360);
		return (1 - Math.abs(vy)) * Math.abs(Math.sin(e)) - vy * Math.cos(e) < VIEW_COS;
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

	protected boolean doProduce() {
		return inStation() && stationCondition() && clearView();
	}

	protected void produceData() {
		boolean now = doProduce();
		if(now != active) setActive(now);
		if(!now || bus == null) return;
		if(bus.getDataObject().addData(getDataAmount(), getDataType(), true) > 0) bus.markDirty();
	}

	private void setActive(boolean value) {
		active = value;
		markDirty();
		world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
	}

	@Override
	protected void processComplete() {
		currentTime = 0;
		if(world.isRemote) return;
		produceData();
	}

	@Override
	public boolean isRunning() {
		return enabled && super.isRunning();
	}

	private boolean detectVariant(IBlockState state) {
		int last = variant, guess = -1;
		for(variant = 0; variant < 3; variant++) {
			if(world.getBlockState(pos.offset(getViewDirection())).getBlock() != getViewBlock()) continue;
			if(super.completeStructure(state)) return true;
			if(guess < 0) guess = variant;
		}
		variant = guess < 0 ? last : guess;
		return super.completeStructure(state);
	}

	@Override
	protected boolean completeStructure(IBlockState state) {
		powerPerTick = getPowerPerTick();
		boolean complete = detectVariant(state);
		completionTime = Math.max(1, getInterval());
		currentTime = 0;
		return complete;
	}

	@Override
	protected void integrateTile(TileEntity tile) {
		super.integrateTile(tile);
		if(tile instanceof TileDataBus) bus = (TileDataBus)tile;
	}

	@Override
	public void resetCache() {
		super.resetCache();
		bus = null;
	}

	@Override
	protected void writeNetworkData(NBTTagCompound nbt) {
		super.writeNetworkData(nbt);
		nbt.setBoolean("active", active);
		nbt.setByte("variant", (byte) variant);
	}

	@Override
	protected void readNetworkData(NBTTagCompound nbt) {
		super.readNetworkData(nbt);
		active = nbt.getBoolean("active");
		variant = nbt.getByte("variant");
	}

	@Override
	public void update() {
		if(!world.isRemote && active && (!isRunning() || !hasEnergy(requiredPowerPerTick()))) setActive(false);
		super.update();
	}
}
