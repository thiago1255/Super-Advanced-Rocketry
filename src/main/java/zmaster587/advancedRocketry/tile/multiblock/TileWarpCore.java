package zmaster587.advancedRocketry.tile.multiblock;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import zmaster587.advancedRocketry.api.ARConfiguration;
import zmaster587.advancedRocketry.api.AdvancedRocketryBlocks;
import zmaster587.advancedRocketry.api.stations.ISpaceObject;
import zmaster587.advancedRocketry.stations.SpaceObjectManager;
import zmaster587.advancedRocketry.stations.SpaceStationObject;
import zmaster587.libVulpes.api.LibVulpesBlocks;
import zmaster587.libVulpes.block.BlockMeta;
import zmaster587.libVulpes.inventory.modules.ModuleBase;
import zmaster587.libVulpes.inventory.modules.ModulePower;
import zmaster587.libVulpes.tile.multiblock.TileMultiPowerConsumer;
import zmaster587.libVulpes.util.ZUtils;

import javax.annotation.Nonnull;
import java.util.LinkedList;
import java.util.List;

public class TileWarpCore extends TileMultiPowerConsumer {
	private SpaceStationObject station;

	public static final Object[][][] structure = { 
		{{"blockWarpCoreRim", "blockWarpCoreRim", "blockWarpCoreRim"},
			{"blockWarpCoreRim", 'I', "blockWarpCoreRim"},
			{"blockWarpCoreRim", "blockWarpCoreRim", "blockWarpCoreRim"}},

			{{null, new BlockMeta(LibVulpesBlocks.blockStructureBlock), null},
				{new BlockMeta(LibVulpesBlocks.blockStructureBlock), "blockWarpCoreCore", new BlockMeta(LibVulpesBlocks.blockStructureBlock)},
				{null, new BlockMeta(LibVulpesBlocks.blockStructureBlock), null}},

				{{"blockWarpCoreRim", 'c', "blockWarpCoreRim"},
					{"blockWarpCoreRim", "blockWarpCoreCore", "blockWarpCoreRim"},
					{"blockWarpCoreRim", "blockWarpCoreRim", "blockWarpCoreRim"}},

	};

	public static final Object[][][] structurePowered = withPowerPlug();

	private static Object[][][] withPowerPlug() {
		Object[][][] powered = structure.clone();
		powered[0] = new Object[][] {
			{"blockWarpCoreRim", 'P', "blockWarpCoreRim"},
			{'P', 'I', 'P'},
			{"blockWarpCoreRim", 'P', "blockWarpCoreRim"}};
		return powered;
	}

	private SpaceStationObject getSpaceObject() {
		if(station == null && world.provider.getDimension() == ARConfiguration.getCurrentConfig().spaceDimId) {
			ISpaceObject spaceObject = SpaceObjectManager.getSpaceManager().getSpaceStationFromBlockCoords(pos);
			if(spaceObject instanceof SpaceStationObject)
				station = (SpaceStationObject) spaceObject;
		}
		return station;
	}

	@Override
	public Object[][][] getStructure() {
		return ARConfiguration.getCurrentConfig().warpCoreEnergyUse > 0 ? structurePowered : structure;
	}

	public boolean hasWarpEnergy() {
		return isComplete() && hasEnergy(ARConfiguration.getCurrentConfig().warpCoreEnergyUse);
	}

	public void useWarpEnergy() {
		useEnergy(ARConfiguration.getCurrentConfig().warpCoreEnergyUse);
	}

	@Override
	public List<ModuleBase> getModules(int id, EntityPlayer player) {
		List<ModuleBase> modules = new LinkedList<>();
		modules.add(new ModulePower(18, 20, getBatteries()));
		return modules;
	}

	@Override
	public boolean shouldHideBlock(World world, BlockPos pos, IBlockState tile) {
		return pos.compareTo(this.pos) == 0;
	}
	
	
	@Override
	public void onInventoryUpdated() {
		//Needs completion
		if(itemInPorts.isEmpty() /*&& !worldObj.isRemote*/) {
			attemptCompleteStructure(world.getBlockState(pos));
		}
		
		if(getSpaceObject() == null || (getSpaceObject().getMaxFuelAmount() - getSpaceObject().getFuelAmount()) < ARConfiguration.getCurrentConfig().fuelPointsPerDilithium)
			return;
		for(IInventory inv : itemInPorts) {
			for(int i = 0; i < inv.getSizeInventory(); i++) {
				ItemStack stack = inv.getStackInSlot(i).copy();
				stack.setCount(1);
				int amt = 0;
				if(!stack.isEmpty() && ZUtils.isItemInOreDict(stack, "gemDilithium")) {
					if(!world.isRemote)
						amt = getSpaceObject().addFuel(ARConfiguration.getCurrentConfig().fuelPointsPerDilithium);
					inv.decrStackSize(i, amt/ARConfiguration.getCurrentConfig().fuelPointsPerDilithium);
					inv.markDirty();
					
					//If full
					if(getSpaceObject().getMaxFuelAmount() - getSpaceObject().getFuelAmount() < ARConfiguration.getCurrentConfig().fuelPointsPerDilithium)
						return;
				}
			}
		}
	}

	@Override
	public String getMachineName() {
		return AdvancedRocketryBlocks.blockWarpCore.getLocalizedName();
	}
	
	@Override
	@Nonnull
	public AxisAlignedBB getRenderBoundingBox() {
		
		return new AxisAlignedBB(pos.add(-2,-2,-2),pos.add(2,2,2));
	}

}
