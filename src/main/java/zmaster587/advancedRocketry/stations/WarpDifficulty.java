package zmaster587.advancedRocketry.stations;

import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.monster.EntityEndermite;
import net.minecraft.init.SoundEvents;
import net.minecraft.network.play.server.SPacketSpawnGlobalEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.ForgeEventFactory;
import zmaster587.advancedRocketry.api.AdvancedRocketryBlocks;
import zmaster587.advancedRocketry.api.stations.ISpaceObject;
import zmaster587.libVulpes.util.HashedBlockPosition;

import java.util.List;

public class WarpDifficulty {
	public static void tick(WorldServer world, List<ISpaceObject> warping) {
		for(ISpaceObject station : warping) {
			if(world.rand.nextBoolean())
				strikeLightning(world, station);
			if(!(station instanceof SpaceStationObject)) continue;
			for(HashedBlockPosition core : ((SpaceStationObject)station).getWarpCoreLocations())
				if(world.rand.nextInt(100) == 0)
					spawnEndermite(world, core.getBlockPos());
		}
	}

	//Random column of a random loaded, non empty chunk of the station
	private static void strikeLightning(WorldServer world, ISpaceObject station) {
		Chunk chosen = null;
		int found = 0;
		for(Chunk chunk : world.getChunkProvider().getLoadedChunks())
			if(chunk.getTopFilledSegment() > 0 && SpaceObjectManager.getSpaceManager().getSpaceStationFromBlockCoords(new BlockPos(chunk.x << 4, 0, chunk.z << 4)) == station && world.rand.nextInt(++found) == 0)
				chosen = chunk;
		if(chosen == null) return;
		for(int i = 0; i < 8; i++) {
			BlockPos pos = world.getTopSolidOrLiquidBlock(new BlockPos((chosen.x << 4) + world.rand.nextInt(16), 0, (chosen.z << 4) + world.rand.nextInt(16)));
			if(pos.getY() <= 0) continue;
			EntityLightningBolt bolt = new EntityLightningBolt(world, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, true);
			world.getMinecraftServer().getPlayerList().sendToAllNearExcept(null, bolt.posX, bolt.posY, bolt.posZ, 512, world.provider.getDimension(), new SPacketSpawnGlobalEntity(bolt));
			world.playSound(null, pos, SoundEvents.ENTITY_LIGHTNING_THUNDER, SoundCategory.WEATHER, 8, 0.8F + world.rand.nextFloat() * 0.2F);
			for(Entity entity : world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(pos).grow(2)))
				if(entity.posY + entity.height >= world.getTopSolidOrLiquidBlock(new BlockPos(entity)).getY() && !ForgeEventFactory.onEntityStruckByLightning(entity, bolt))
					entity.onStruckByLightning(bolt);
			return;
		}
	}

	private static void spawnEndermite(WorldServer world, BlockPos core) {
		if(!world.isBlockLoaded(core) || world.getBlockState(core).getBlock() != AdvancedRocketryBlocks.blockWarpCore) return;
		EntityEndermite endermite = new EntityEndermite(world);

		for(int i = 0; i < 8; i++) {
			BlockPos pos = core.add(world.rand.nextInt(9) - 4, world.rand.nextInt(4) - 1, world.rand.nextInt(9) - 4);
			if(!world.isBlockLoaded(pos) || !world.getBlockState(pos.down()).isSideSolid(world, pos.down(), EnumFacing.UP)) continue;
			endermite.setLocationAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, world.rand.nextFloat() * 360, 0);
			if(!world.getCollisionBoxes(endermite, endermite.getEntityBoundingBox()).isEmpty()) continue;
			world.spawnEntity(endermite);
			return;
		}
	}
}
