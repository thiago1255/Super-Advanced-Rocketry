package zmaster587.advancedRocketry.client.render.multiblocks;

import net.minecraft.util.EnumFacing;
import org.lwjgl.opengl.GL11;
import zmaster587.advancedRocketry.tile.multiblock.TileBiomeScanner;

public class RenderBiomeScanner extends RenderMultiModel<TileBiomeScanner> {

	public RenderBiomeScanner() { super(.5f, "biomescanner", "biomescanner"); }

	@Override
	protected void transform(int part) {
		GL11.glRotatef(180, 1, 0, 0);
		GL11.glTranslatef(-.5f, 0, .5f);
	}

	@Override
	protected EnumFacing front(TileBiomeScanner tile) {
		return tile.getVariant() == 2 ? super.front(tile) : EnumFacing.NORTH;
	}
}
