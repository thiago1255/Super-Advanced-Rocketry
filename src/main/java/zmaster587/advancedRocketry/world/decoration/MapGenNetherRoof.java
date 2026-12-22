package zmaster587.advancedRocketry.world.decoration;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.world.gen.MapGenBase;
import net.minecraftforge.event.terraingen.InitMapGenEvent;
import net.minecraftforge.event.world.ChunkEvent;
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
		if (isEnabled(world))
			removeRoof(primer);
		caves.generate(world, chunkX, chunkZ, primer);
	}

	//for BOP
	@SubscribeEvent
	public static void onChunkLoad(ChunkEvent.Load event) {
		World world = event.getWorld();
		Chunk chunk = event.getChunk();
		if (world.isRemote || chunk.isTerrainPopulated() || !isEnabled(world)) return;
		ExtendedBlockStorage storage = chunk.getBlockStorageArray()[8];
		if (storage == null) return;
		IBlockState air = Blocks.AIR.getDefaultState();
		for (int x = 0; x < 16; x++)
			for (int z = 0; z < 16; z++)
				if (chunk.getBlockState(x, 127, z).getBlock() == Blocks.AIR && storage.get(x, 1, z).getBlock() == Blocks.AIR)
					storage.set(x, 0, z, air);
	}

	private static boolean isEnabled(World world) {
		return world.provider.getDimension() == DimensionType.NETHER.getId() && ARConfiguration.getCurrentConfig().removeNetherRoofBedrock;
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
