package zmaster587.advancedRocketry.world.decoration;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.MapGenBase;
import net.minecraftforge.event.terraingen.InitMapGenEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import zmaster587.advancedRocketry.api.ARConfiguration;

public class MapGenNetherRoof extends MapGenBase {

	private final MapGenBase caves;

	private MapGenNetherRoof(MapGenBase caves) {
		this.caves = caves;
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onInitMapGen(InitMapGenEvent event) {
		if (event.getType() != InitMapGenEvent.EventType.NETHER_CAVE) return;
		event.setNewGen(new MapGenNetherRoof(event.getNewGen()));
	}

	@Override
	public void generate(World world, int chunkX, int chunkZ, ChunkPrimer primer) {
		if (world.provider.getDimension() == DimensionType.NETHER.getId() && ARConfiguration.getCurrentConfig().removeNetherRoofBedrock)
			removeRoof(primer);
		caves.generate(world, chunkX, chunkZ, primer);
	}

	private static void removeRoof(ChunkPrimer primer) {
		IBlockState air = Blocks.AIR.getDefaultState();
		for (int x = 0; x < 16; x++)
			for (int z = 0; z < 16; z++)
				for (int y = 123; y < 128; y++)
					if (primer.getBlockState(x, y, z).getBlock() == Blocks.BEDROCK)
						primer.setBlockState(x, y, z, air);
	}
}
