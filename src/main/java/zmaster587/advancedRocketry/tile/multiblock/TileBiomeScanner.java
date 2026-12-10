package zmaster587.advancedRocketry.tile.multiblock;

import com.mojang.realmsclient.gui.ChatFormatting;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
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
import zmaster587.libVulpes.tile.multiblock.TileMultiPowerConsumer;

import javax.annotation.Nonnull;
import java.util.LinkedList;
import java.util.List;

public class TileBiomeScanner extends TileMultiPowerConsumer {

	private static final Object[][][] structure = new Object[][][]{

		{	{null, null, null, null, null}, 
			{null, null, null, null, null},
			{null, null, 'c', null, null},
			{null, null, null, null, null},
			{null, null, null, null, null}},

			{	{null, null, null, null, null}, 
				{null, null, null, null, null},
				{null, null, LibVulpesBlocks.motors, null, null},
				{null, null, null, null, null},
				{null, null, null, null, null}},

				{	{null,"blockAluminum","blockAluminum","blockAluminum",null},
					{"blockAluminum", "blockAluminum", AdvancedRocketryBlocks.blockStructureTower, "blockAluminum", "blockAluminum"},
					{"blockAluminum", AdvancedRocketryBlocks.blockStructureTower, LibVulpesBlocks.blockStructureBlock, AdvancedRocketryBlocks.blockStructureTower, "blockAluminum"},
					{"blockAluminum", "blockAluminum", AdvancedRocketryBlocks.blockStructureTower, "blockAluminum", "blockAluminum"},
					{null,"blockAluminum","blockAluminum","blockAluminum",null}},

					{	{Blocks.AIR, Blocks.AIR, Blocks.AIR, Blocks.AIR, Blocks.AIR}, 
						{Blocks.AIR, Blocks.AIR, Blocks.AIR, Blocks.AIR, Blocks.AIR},
						{Blocks.AIR, Blocks.AIR, Blocks.REDSTONE_BLOCK, Blocks.AIR, Blocks.AIR},
						{Blocks.AIR, Blocks.AIR, Blocks.AIR, Blocks.AIR, Blocks.AIR},
						{Blocks.AIR, Blocks.AIR, Blocks.AIR, Blocks.AIR, Blocks.AIR}}};

	private static final Object[][][] structureUp = flipY(structure), structureBack = swapYZ(structure);

	private int variant; // 0 down, 1 up, 2 horizontal

	private static Object[][][] flipY(Object[][][] s) {
		Object[][][] r = new Object[s.length][][];
		for(int y = 0; y < s.length; y++)
			r[y] = s[s.length - 1 - y];
		return r;
	}

	private static Object[][][] swapYZ(Object[][][] s) {
		Object[][][] r = new Object[s[0].length][s.lenght][];
		for(int y = 0; y < s.lenght; y++)
			for(int z = 0; z < s[0].length; z++)
				r[z][y] = s[y][z];
		return r;
	}

	private boolean isMotor(Block block) {
		for(Block motor : LibVulpesBlocks.motors)
			if(motor == block) return true;
		return false;
	}

	public int getVariant() {
		return variant;
	}

	private EnumFacing dishDirection(IBlockState state) {
		if(variant == 1) return EnumFacing.UP;
		if(variant == 2) return getFrontDirection(state).getOpposite();
		return EnumFacing.DOWN;
	}

	private boolean clearView() {
		EnumFacing dir = dishDirection(world.getBlockState(pos));
		for(int i = 4; i < 256; i++) {
			BlockPos check = pos.offset(dir, i);
			if(check.getY() <= 0 || check.getY() >= 256) return true;
			if(!world.isAirBlock(check)) return false;
		}
		return true;
	}

	@Override
	public Object[][][] getStructure() {
		return variant == 1 ? structureUp : variant == 2 ? structureBack : structure;
	}

	@Override
	protected boolean completeStructure(IBlockState state) {
		int last = variant, tried = 0;
		for(variant = 0; variant < 3; variant++) {
			if(!isMotor(world.getBlockState(pos.offset(dishDirection(state))).getBlock())) continue;
			tried++;
			if(super.completeStructure(state)) return true;
		}
		variant = last;
		return tried == 0 && super.completeStructure(state);
	}

	@Override
	protected void writeNetworkData(NBTTagCompound nbt) {
		super.writeNetworkData(nbt);
		nbt.setByte("variant", (byte) variant);
	}

	@Override
	protected void readNetworkData(NBTTagCompound nbt) {
		super.readNetworkData(nbt);
		variant = nbt.getByte("variant");
	}

	@Override
	public List<ModuleBase> getModules(int ID, EntityPlayer player) {
		List<ModuleBase> list = new LinkedList<>();//super.getModules(ID, player);

		if(world.isRemote) {
			list.add(new ModuleImage(24, 14, zmaster587.advancedRocketry.inventory.TextureResources.earthCandyIcon));

			ISpaceObject spaceObject = SpaceObjectManager.getSpaceManager().getSpaceStationFromBlockCoords(pos);
			if(clearView() && SpaceObjectManager.WARPDIMID != spaceObject.getOrbitingPlanetId()) {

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
	@Nonnull
	public AxisAlignedBB getRenderBoundingBox() {
		return new AxisAlignedBB(pos.add(-5,-5,-5),pos.add(5,5,5));
	}

	@Override
	public String getMachineName() {
		return AdvancedRocketryBlocks.blockBiomeScanner.getLocalizedName();
	}
}
