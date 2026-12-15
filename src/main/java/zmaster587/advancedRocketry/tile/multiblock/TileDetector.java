package zmaster587.advancedRocketry.tile.multiblock;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import zmaster587.advancedRocketry.api.ARConfiguration;
import zmaster587.advancedRocketry.api.DataStorage.DataType;
import zmaster587.advancedRocketry.stations.SpaceObjectManager;
import zmaster587.advancedRocketry.tile.hatch.TileDataBus;
import zmaster587.libVulpes.tile.multiblock.TileMultiPowerConsumer;

public abstract class TileDetector extends TileMultiPowerConsumer {

	private TileDataBus bus;
	private boolean active;

	protected abstract int getInterval();
	protected abstract int getDataAmount();
	protected abstract DataType getDataType();
	protected abstract EnumFacing getViewDirection();
	protected abstract int getViewStart();

	//for the render
	public boolean isActive() { return active; }

	protected boolean inStation() {
		return
			world.provider.getDimension() == ARConfiguration.getCurrentConfig().spaceDimId
			&&
			SpaceObjectManager.getSpaceManager().getSpaceStationFromBlockCoords(pos) != null;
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
		return inStation() && clearView();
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
		boolean complete = super.completeStructure(state);
		completionTime = getInterval();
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
		super.update();
		if(world.isRemote || !active) return;
		if(!isRunning() || !hasEnergy(requiredPowerPerTick())) setActive(false);
	}
}
