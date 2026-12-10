package zmaster587.advancedRocketry.client.render.multiblocks;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import zmaster587.advancedRocketry.backwardCompat.ModelFormatException;
import zmaster587.advancedRocketry.backwardCompat.WavefrontObject;
import zmaster587.advancedRocketry.tile.multiblock.TileBiomeScanner;
import zmaster587.libVulpes.block.RotatableBlock;

public class RenderBiomeScanner extends TileEntitySpecialRenderer {

	WavefrontObject model;

	ResourceLocation texture = new ResourceLocation("advancedrocketry:textures/models/biomescanner.png");

	public RenderBiomeScanner(){
		try {
			model = new WavefrontObject(new ResourceLocation("advancedrocketry:models/biomescanner.obj"));
		} catch (ModelFormatException e) {
			e.printStackTrace();
		}
	}
	
	@Override
	public void render(TileEntity tile, double x, double y, double z,
			float partialTicks, int destroyStage, float a) {
		TileBiomeScanner multiBlockTile = (TileBiomeScanner)tile;

		if(!multiBlockTile.canRender())
			return;

		GL11.glPushMatrix();

		switch(multiBlockTile.getVariant()) {
			case 1:
				GL11.glTranslated(x + .5, y + 1, z + .5);
				GL11.glRotatef(180, 1, 0, 0);
				break;
			case 2:
				EnumFacing front = RotatableBlock.getFront(tile.getWorld().getBlockState(tile.getPos()));
				GL11.glTranslated(x + .5 - .5*front.getFrontOffsetX(), y + .5, z + .5 - .5*front.getFrontOffsetZ());
				GL11.glRotatef(-90f*front.getHorizontalIndex(), 0, 1, 0);
				GL11.glRotatef(90, 1, 0, 0);
				break;
			default:
				GL11.glTranslated(x + .5, y, z + .5);
		}
		GL11.glTranslated(-.5, 0, .5);

		bindTexture(texture);
		
		model.renderAll();
		
		GL11.glPopMatrix();
	}

}
