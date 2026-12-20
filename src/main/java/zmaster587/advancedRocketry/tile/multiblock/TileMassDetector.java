package zmaster587.advancedRocketry.tile.multiblock;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import zmaster587.advancedRocketry.api.AdvancedRocketryBlocks;
import zmaster587.advancedRocketry.api.DataStorage.DataType;
import zmaster587.libVulpes.api.LibVulpesBlocks;

public class TileMassDetector extends TileDetector {
	private static final Object A = Blocks.AIR,
		C = 'c',
		D = 'D',
		O = Blocks.OBSIDIAN,
		P = 'P',
		S = LibVulpesBlocks.blockStructureBlock,
		T = AdvancedRocketryBlocks.blockStructureTower;
	private static final Object[][][] structure = new Object[][][]{

		{	{ A, A, A },
			{ A, M, A },
			{ A, A, A }}

		,{	{ A, M, A },
			{ M, O, M },
			{ A, M, A }}

		,{	{ S, A, S },
			{ A, M, A },
			{ S, A, S }}

		,{	{ M, M, M },
			{ P, C, D },
			{ M, M, M }}

	};

	@Override
	protected boolean stationCondition() {
		ISpaceObject station = SpaceObjectManager.getSpaceManager().getSpaceStationFromBlockCoords(pos);
		if(station == null) return false;
		if(station.getDeltaRotation(EnumFacing.EAST) != 0 || station.getDeltaRotation(EnumFacing.UP) != 0 || station.getDeltaRotation(EnumFacing.NORTH) != 0) return false;
		return station.getProperties().getGravitationalMultiplier() <= (ARConfiguration.getCurrentConfig().allowZeroGSpacestations ? 0 : .1f);
	}

	@Override
	protected Object[][][] getBaseStructure() { return structure; }

	@Override
	protected Block getViewBlock() { return M; }

	@Override
	protected int getViewStart() { return 4; }

	@Override
	protected int getInterval() { return 100; }

	@Override
	protected int getDataAmount() { return 10; }

	@Override
	protected int getPowerPerTick() { return 20; }

	@Override
	protected DataType getDataType() { return DataType.MASS; }

	@Override
	public String getMachineName() { return AdvancedRocketryBlocks.blockMassDetector.getLocalizedName(); }
}
