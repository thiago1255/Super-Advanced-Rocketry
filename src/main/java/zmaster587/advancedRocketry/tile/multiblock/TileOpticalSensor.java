package zmaster587.advancedRocketry.tile.multiblock;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import zmaster587.advancedRocketry.api.AdvancedRocketryBlocks;
import zmaster587.advancedRocketry.api.DataStorage.DataType;
import zmaster587.libVulpes.api.LibVulpesBlocks;

import javax.annotation.Nonnull;

public class TileOpticalSensor extends TileDetector {
	private static final Object[][][] structure = new Object[][][]{
		{	{AdvancedRocketryBlocks.blockLens, Blocks.DAYLIGHT_DETECTOR, AdvancedRocketryBlocks.blockLens},
			{Blocks.DAYLIGHT_DETECTOR, 		AdvancedRocketryBlocks.blockLens,	Blocks.DAYLIGHT_DETECTOR},
			{AdvancedRocketryBlocks.blockLens, Blocks.DAYLIGHT_DETECTOR, AdvancedRocketryBlocks.blockLens}}
		,{	{LibVulpesBlocks.blockStructureBlock, LibVulpesBlocks.blockStructureBlock, LibVulpesBlocks.blockStructureBlock},
			{'P',													'c',												'D'},
			{LibVulpesBlocks.blockStructureBlock, LibVulpesBlocks.blockStructureBlock, LibVulpesBlocks.blockStructureBlock}}
	};

	private AxisAlignedBB box;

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
	public boolean shouldHideBlock(World world, BlockPos pos, IBlockState state) { return true; }

	@Override
	@Nonnull
	public AxisAlignedBB getRenderBoundingBox() {
		if(box == null) box = new AxisAlignedBB(pos.add(-4, -4, -4), pos.add(5, 5, 5));
		return box;
	}

	@Override
	public String getMachineName() { return AdvancedRocketryBlocks.blockOpticalSensor.getLocalizedName(); }
}
