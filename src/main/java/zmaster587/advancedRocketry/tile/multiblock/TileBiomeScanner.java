package zmaster587.advancedRocketry.tile.multiblock;

import com.mojang.realmsclient.gui.ChatFormatting;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeManager.BiomeEntry;
import zmaster587.advancedRocketry.AdvancedRocketry;
import zmaster587.advancedRocketry.api.AdvancedRocketryBlocks;
import zmaster587.advancedRocketry.api.stations.ISpaceObject;
import zmaster587.advancedRocketry.dimension.DimensionManager;
import zmaster587.advancedRocketry.dimension.DimensionProperties;
import zmaster587.advancedRocketry.stations.SpaceObjectManager;
import zmaster587.libVulpes.LibVulpes;
import zmaster587.libVulpes.api.LibVulpesBlocks;
import zmaster587.libVulpes.inventory.modules.ModuleBase;
import zmaster587.libVulpes.inventory.modules.ModuleContainerPan;
import zmaster587.libVulpes.inventory.modules.ModuleImage;
import zmaster587.libVulpes.inventory.modules.ModuleText;

import java.util.LinkedList;
import java.util.List;

public class TileBiomeScanner extends TileAnySideConsumer {

	private static final Object A = Blocks.AIR, 
		C = 'c',
		L = "blockAluminum", 
		M = LibVulpesBlocks.motors,
		N = null,
		R = Blocks.REDSTONE_BLOCK,
		S = LibVulpesBlocks.blockStructureBlock,
		T = AdvancedRocketryBlocks.blockStructureTower;
	private static final Object[][][] structure = new Object[][][]{

		{	{ A, A, A, A, A },
			{ A, A, A, A, A },
			{ A, A, R, A, A },
			{ A, A, A, A, A },
			{ A, A, A, A, A }}

		,{	{ N, L, L, L, N },
			{ L, L, T, L, L },
			{ L, T, S, T, L },
			{ L, L, T, L, L },
			{ N, L, L, L, N }}

		,{	{ N, N, N, N, N },
			{ N, N, N, N, N },
			{ N, N, M, N, N },
			{ N, N, N, N, N },
			{ N, N, N, N, N }}

		,{	{ N, N, N, N, N },
			{ N, N, N, N, N },
			{ N, N, C, N, N },
			{ N, N, N, N, N },
			{ N, N, N, N, N }}

	};

	@Override
	protected Object[][][] getBaseStructure() { return structure; }

	@Override
	protected boolean isViewBlock(Block block) {
		for(Block motor : LibVulpesBlocks.motors)
			if(motor == block) return true;
		return false;
	}

	@Override
	protected int getViewStart() { return 4; }


	@Override
	public List<ModuleBase> getModules(int ID, EntityPlayer player) {
		List<ModuleBase> list = new LinkedList<>();//super.getModules(ID, player);

		if(world.isRemote) {
			list.add(new ModuleImage(24, 14, zmaster587.advancedRocketry.inventory.TextureResources.earthCandyIcon));

			ISpaceObject spaceObject = SpaceObjectManager.getSpaceManager().getSpaceStationFromBlockCoords(pos);
			if(spaceObject != null && clearView() && SpaceObjectManager.WARPDIMID != spaceObject.getOrbitingPlanetId()) {

				DimensionProperties properties = DimensionManager.getInstance().getDimensionProperties(spaceObject.getOrbitingPlanetId());
				List<ModuleBase> list2 = new LinkedList<>();
				if(properties.isGasGiant()) {
					list2.add(new ModuleText(32, 16, LibVulpes.proxy.getLocalizedString("msg.biomescanner.gas"), 0x202020));
				} 
				else if (properties.isStar()) {
					list2.add(new ModuleText(32, 16, LibVulpes.proxy.getLocalizedString("msg.biomescanner.star"), 0x202020));
				} else {


					int i = 0;
					if(properties.getId() == 0) {
						for (Biome biome : Biome.REGISTRY) {
							if (biome != null)
								list2.add(new ModuleText(32, 16 + 12 * (i++), AdvancedRocketry.proxy.getNameFromBiome(biome), 0x202020));
						}
					}
					else {
						for (BiomeEntry biome : properties.getBiomes()) {
							list2.add(new ModuleText(32, 16 + 12 * (i++), AdvancedRocketry.proxy.getNameFromBiome(biome.biome), 0x202020));
						}
					}
				}
				//Relying on a bug, is this safe?
				ModuleContainerPan pan = new ModuleContainerPan(0, 16, list2, new LinkedList<>(), null, 148, 110, 0, -64, 0, 1000);
				list.add(pan);
			}
			else
				list.add(new ModuleText(32, 16, ChatFormatting.OBFUSCATED + "Foxes, that is all", 0x202020));
		}

		return list;
	}

	@Override
	public String getMachineName() {
		return AdvancedRocketryBlocks.blockBiomeScanner.getLocalizedName();
	}
}
