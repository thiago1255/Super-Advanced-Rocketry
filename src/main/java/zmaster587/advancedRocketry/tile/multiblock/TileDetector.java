package zmaster587.advancedRocketry.tile.multiblock;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import zmaster587.advancedRocketry.api.ARConfiguration;
import zmaster587.advancedRocketry.api.DataStorage.DataType;
import zmaster587.advancedRocketry.api.stations.ISpaceObject;
import zmaster587.advancedRocketry.stations.SpaceObjectManager;
import zmaster587.advancedRocketry.tile.hatch.TileDataBus;

public abstract class TileDetector extends TileAnySideConsumer {
	private TileDataBus bus;
	private boolean active;

	protected abstract int getInterval();
	protected abstract int getDataAmount();
	protected abstract DataType getDataType();
	protected abstract int getPowerPerTick();
	protected abstract Block getViewBlock();

	//for the render
	public boolean isActive() { return active; }

	@Override
	protected boolean isViewBlock(Block block) { return block == getViewBlock(); }

	@Override
	public boolean shouldHideBlock(World world, BlockPos pos, IBlockState state) { return true; }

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

	@Override
	protected boolean completeStructure(IBlockState state) {
		powerPerTick = getPowerPerTick();
		boolean complete = super.completeStructure(state);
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
	}

	@Override
	protected void readNetworkData(NBTTagCompound nbt) {
		super.readNetworkData(nbt);
		active = nbt.getBoolean("active");
	}

	@Override
	public void update() {
		if(!world.isRemote && active && (!isRunning() || !hasEnergy(requiredPowerPerTick()))) setActive(false);
		super.update();
	}
}
