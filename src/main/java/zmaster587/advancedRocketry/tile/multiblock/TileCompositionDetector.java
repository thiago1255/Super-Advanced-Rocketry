package zmaster587.advancedRocketry.tile.multiblock;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import zmaster587.advancedRocketry.api.AdvancedRocketryBlocks;
import zmaster587.advancedRocketry.api.DataStorage.DataType;
import zmaster587.libVulpes.api.LibVulpesBlocks;
import zmaster587.libVulpes.block.BlockMeta;

public class TileCompositionDetector extends TileDetector {
	private static final Object A = Blocks.AIR,
		B = new BlockMeta(Blocks.STAINED_GLASS, 15),
		C = 'c',
		D = 'D',
		G = "blockGold",
		I = "blockSilver",
		N = null,
		P = 'P',
		S = AdvancedRocketryBlocks.blockStructureTower;
	private static final Object[][][] structure = new Object[][][]{

		{	{ A, A, A, A, A },
			{ A, A, A, A, A },
			{ A, A, I, A, A },
			{ A, A, A, A, A },
			{ A, A, A, A, A }}

		,{	{ A, A, A, A, A },
			{ A, A, A, A, A },
			{ A, A, B, A, A },
			{ A, A, A, A, A },
			{ A, A, A, A, A }}

		,{	{ A, A, A, A, A },
			{ A, A, A, A, A },
			{ A, A, B, A, A },
			{ A, A, A, A, A },
			{ A, A, A, A, A }}

		,{	{ A, S, G, S, A },
			{ S, G, G, G, S },
			{ G, G, B, G, G },
			{ S, G, G, G, S },
			{ A, S, G, S, A }}

		,{	{ N, N, N, N, N },
			{ N, N, N, N, N },
			{ N, P, C, D, N },
			{ N, N, N, N, N },
			{ N, N, N, N, N }}

	};


	@Override
	protected Object[][][] getBaseStructure() { return structure; }

	@Override
	protected Block getViewBlock() { return Blocks.STAINED_GLASS; }

	@Override
	protected int getViewStart() { return 5; }

	@Override
	protected int getInterval() { return 100; }

	@Override
	protected int getDataAmount() { return 10; }

	@Override
	protected int getPowerPerTick() { return 20; }

	@Override
	protected DataType getDataType() { return DataType.COMPOSITION; }

	@Override
	public String getMachineName() { return AdvancedRocketryBlocks.blockCompositionDetector.getLocalizedName(); }
}
