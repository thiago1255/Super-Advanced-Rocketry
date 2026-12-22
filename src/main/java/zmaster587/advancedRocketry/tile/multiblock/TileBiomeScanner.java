package zmaster587.advancedRocketry.tile.multiblock;

import com.mojang.realmsclient.gui.ChatFormatting;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeManager.BiomeEntry;
import zmaster587.advancedRocketry.AdvancedRocketry;
import zmaster587.advancedRocketry.api.ARConfiguration;
import zmaster587.advancedRocketry.api.AdvancedRocketryBlocks;
import zmaster587.advancedRocketry.api.stations.ISpaceObject;
import zmaster587.advancedRocketry.dimension.DimensionManager;
import zmaster587.advancedRocketry.dimension.DimensionProperties;
import zmaster587.advancedRocketry.stations.SpaceObjectManager;
import zmaster587.libVulpes.LibVulpes;
import zmaster587.libVulpes.api.LibVulpesBlocks;
import zmaster587.libVulpes.block.BlockMeta;
import zmaster587.libVulpes.inventory.modules.ModuleBase;
import zmaster587.libVulpes.inventory.modules.ModuleContainerPan;
import zmaster587.libVulpes.inventory.modules.ModuleImage;
import zmaster587.libVulpes.inventory.modules.ModuleText;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class TileBiomeScanner extends TileAnySideConsumer {

	private static final Object A = Blocks.AIR, 
		C = 'c',
		L = "blockAluminum", 
		M = LibVulpesBlocks.motors,
		N = null,
		P = 'P',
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
			{ N, P, C, P, N },
			{ N, N, N, N, N },
			{ N, N, N, N, N }}

	};

	private static final double VIEW_COS = Math.cos(Math.toRadians(36));
	private NBTTagCompound scans = new NBTTagCompound();
	private static int registrySize;
	private int tier = 1;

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
	public boolean shouldHideBlock(World world, BlockPos pos, IBlockState tile) {
		if(this.pos.equals(pos)) return true;
		for(BlockMeta block : getMapping('P'))
			if(block.getBlock() == tile.getBlock()) return true;
		return false;
	}

	@Override
	protected void replaceStandardBlock(BlockPos newPos, IBlockState state, TileEntity tile) {
		super.replaceStandardBlock(newPos, state, tile);
		int index = Arrays.asList(LibVulpesBlocks.motors).indexOf(state.getBlock());
		if(index >= 0) tier = index + 1;
	}

	private List<Biome> biomes(DimensionProperties properties) {
		List<Biome> list = new ArrayList<>();
		if(properties.isGasGiant() || properties.isStar()) return list;
		if(properties.getId() != 0) {
			for(BiomeEntry entry : properties.getBiomes())
			list.add(entry.biome);
			return list;
		}
		for(Biome biome : Biome.REGISTRY)
			if(biome != null) list.add(biome);
		return list;
	}

	private int discovered(DimensionProperties properties) { return scans.getInteger(String.valueOf(properties.getId())); }

	private int total(DimensionProperties properties) {
		if(properties.isGasGiant() || properties.isStar()) return 0;
		if(properties.getId() != 0) return properties.getBiomes().size();
		if(registrySize == 0)
			for(Biome biome : Biome.REGISTRY)
				if(biome != null) registrySize++;
		return registrySize;
	}

	public boolean allDiscovered() {
		ISpaceObject station = SpaceObjectManager.getSpaceManager().getSpaceStationFromBlockCoords(pos);
		if(station == null || station.getOrbitingPlanetId() == SpaceObjectManager.WARPDIMID) return false;
		DimensionProperties properties = DimensionManager.getInstance().getDimensionProperties(station.getOrbitingPlanetId());
		if(properties == null) return false;
		int total = total(properties);
		return total > 0 && discovered(properties) >= total;
	}

	private boolean pointsAtPlanet(ISpaceObject station) {
		double up = Math.toRadians(station.getRotation(EnumFacing.UP) * 360), east = Math.toRadians(station.getRotation(EnumFacing.EAST) * 360), side = Math.sin(east);
		EnumFacing dir = getViewDirection();
		return -side * Math.sin(up) * dir.getFrontOffsetX() - Math.cos(east) * dir.getFrontOffsetY() - side * Math.cos(up) * dir.getFrontOffsetZ() >= VIEW_COS;
	}

	@Override
	public void update() {
		super.update();
		if(world.isRemote || !isComplete() || world.provider.getDimension() != ARConfiguration.getCurrentConfig().spaceDimId) return;
		int max = batteries.getMaxEnergyStored();
		if(max <= 0 || batteries.getUniversalEnergyStored() < max) return;
		ISpaceObject station = SpaceObjectManager.getSpaceManager().getSpaceStationFromBlockCoords(pos);
		if(station == null || station.getOrbitingPlanetId() == SpaceObjectManager.WARPDIMID) return;
		DimensionProperties properties = DimensionManager.getInstance().getDimensionProperties(station.getOrbitingPlanetId());
		if(properties == null) return;
		int total = total(properties), found = discovered(properties);
		if(found >= total || !pointsAtPlanet(station) || !clearView()) return;
		batteries.extractEnergy(max, false);
		scans.setInteger(String.valueOf(properties.getId()), Math.min(total, found + tier));
		markDirty();
		world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
	}

	@Override
	protected void writeNetworkData(NBTTagCompound nbt) {
		super.writeNetworkData(nbt);
		nbt.setTag("scans", scans);
		nbt.setByte("tier", (byte) tier);
	}

	@Override
	protected void readNetworkData(NBTTagCompound nbt) {
		super.readNetworkData(nbt);
		scans = nbt.getCompoundTag("scans");
		tier = Math.max(1, nbt.getByte("tier"));
	}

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
					List<Biome> biomes = biomes(properties);
					int found = Math.min(discovered(properties), biomes.size());
					for(int i = 0; i < found; i++)
						list2.add(new ModuleText(32, 16 + 12 * i, AdvancedRocketry.proxy.getNameFromBiome(biomes.get(i)), 0x202020));
					list.add(new ModuleText(32, 132, LibVulpes.proxy.getLocalizedString("msg.biomescanner.missing") + " " + (biomes.isEmpty() ? 0 : 100 - found * 100 / biomes.size()) + "%", 0x202020));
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
