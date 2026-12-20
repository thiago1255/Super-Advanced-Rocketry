package zmaster587.advancedRocketry.tile.multiblock;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import zmaster587.advancedRocketry.api.AdvancedRocketryBlocks;
import zmaster587.advancedRocketry.api.DataStorage.DataType;
import zmaster587.libVulpes.api.LibVulpesBlocks;


public class TileOpticalSensor extends TileDetector {
	private static final Object[][][] structure = new Object[][][]{
		{	{AdvancedRocketryBlocks.blockLens, Blocks.DAYLIGHT_DETECTOR, AdvancedRocketryBlocks.blockLens},
			{Blocks.DAYLIGHT_DETECTOR, 		AdvancedRocketryBlocks.blockLens,	Blocks.DAYLIGHT_DETECTOR},
			{AdvancedRocketryBlocks.blockLens, Blocks.DAYLIGHT_DETECTOR, AdvancedRocketryBlocks.blockLens}}
		,{	{LibVulpesBlocks.blockStructureBlock, LibVulpesBlocks.blockStructureBlock, LibVulpesBlocks.blockStructureBlock},
			{'P',													'c',												'D'},
			{LibVulpesBlocks.blockStructureBlock, LibVulpesBlocks.blockStructureBlock, LibVulpesBlocks.blockStructureBlock}}
	};

	@Override
	protected Object[][][] getBaseStructure() { return structure; }

	@Override
	protected Block getViewBlock() { return AdvancedRocketryBlocks.blockLens; }

	@Override
	protected int getInterval() { return 100; }

	@Override
	protected int getDataAmount() { return 10; }

	@Override
	protected int getPowerPerTick() { return 20; }

	@Override
	protected DataType getDataType() { return DataType.DISTANCE; }

	@Override
	public String getMachineName() { return AdvancedRocketryBlocks.blockOpticalSensor.getLocalizedName(); }
}
