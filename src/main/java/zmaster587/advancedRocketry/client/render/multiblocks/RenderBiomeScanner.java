package zmaster587.advancedRocketry.client.render.multiblocks;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import zmaster587.advancedRocketry.tile.multiblock.TileBiomeScanner;

public class RenderBiomeScanner extends RenderMultiModel<TileBiomeScanner> {

	private static final ResourceLocation BASE = new ResourceLocation("advancedrocketry:textures/models/detectors.png");

	public RenderBiomeScanner() { super(.5f, "biomescanner", "biomescanner", "bsbase"); }

	@Override
	protected void transform(int part) {
		if(part == 1) {
			GL11.glTranslatef(0, -1, 0);
			return;
		}
		GL11.glRotatef(180, 1, 0, 0);
		GL11.glTranslatef(-.5f, 0, .5f);
	}

	@Override
	protected EnumFacing front(TileBiomeScanner tile, int part) {
		return part == 1 || tile.getVariant() == 2 ? front(tile) : EnumFacing.NORTH;
	}

	@Override
	protected void draw(int part, int list, TileBiomeScanner tile, double x, double y, double z) {
		if(part == 0) {
			super.draw(part, list, tile, x, y, z);
			return;
		}
		bindTexture(BASE);
		drawList(list);
	}
}
