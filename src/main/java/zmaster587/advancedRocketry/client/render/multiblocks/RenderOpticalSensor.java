package zmaster587.advancedRocketry.client.render.multiblocks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import zmaster587.advancedRocketry.tile.multiblock.TileOpticalSensor;

import java.nio.FloatBuffer;
import java.util.Random;

public class RenderOpticalSensor extends RenderMultiModel<TileOpticalSensor> {

	private static final ResourceLocation END_SKY = new ResourceLocation("textures/environment/end_sky.png");
	private static final ResourceLocation END_PORTAL = new ResourceLocation("textures/entity/end_portal.png");
	private static final GlStateManager.TexGen[] AXES = {GlStateManager.TexGen.S, GlStateManager.TexGen.T, GlStateManager.TexGen.R};
	private static final FloatBuffer[] PLANES = {plane(1, 0, 0), plane(0, 1, 0), plane(0, 0, 1)};
	private static final FloatBuffer MODELVIEW = GLAllocation.createDirectFloatBuffer(16), PROJECTION = GLAllocation.createDirectFloatBuffer(16);
	private static final Random RANDOM = new Random();

	public RenderOpticalSensor() { super(-.5f, "detectors", "opticalsensor", "opticallens"); }

	private static FloatBuffer plane(float x, float y, float z) {
		FloatBuffer buffer = GLAllocation.createDirectFloatBuffer(4);
		buffer.put(x).put(y).put(z).put(0).flip();
		return buffer;
	}

	private static int passes(double d) {
		return d > 2304 ? 3 : d > 1024 ? 6 : d > 256 ? 10 : 15;
	}

	@Override
	protected void draw(int part, int list, TileOpticalSensor tile, double x, double y, double z) {
		if(part == 0) {
			super.draw(part, list, tile, x, y, z);
			return;
		}
		GlStateManager.disableLighting();
		GlStateManager.disableCull();
		if(tile.isActive()) renderPortal(list, x * x + y * y + z * z);
		else renderBlack(list);
		GlStateManager.color(1, 1, 1, 1);
		GlStateManager.enableCull();
		GlStateManager.enableLighting();
	}


	private void renderBlack(int list) {
		GlStateManager.disableTexture2D();
		GlStateManager.color(0, 0, 0, 1);
		drawList(list);
		GlStateManager.enableTexture2D();
	}

	private void renderPortal(int list, double distanceSq) {
		GlStateManager.getFloat(GL11.GL_MODELVIEW_MATRIX, MODELVIEW);
		GlStateManager.getFloat(GL11.GL_PROJECTION_MATRIX, PROJECTION);
		RANDOM.setSeed(31100L);
		int passes = passes(distanceSq);
		for(int j = 0; j < passes; j++) {
			bindTexture(j == 0 ? END_SKY : END_PORTAL);
			float f1 = j == 0 ? .15f : 2f / (18 - j);
			if(j == 0) {
				GlStateManager.enableBlend();
				GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
			} else if (j == 1) {
				GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
				Minecraft.getMinecraft().entityRenderer.setupFogColor(true);
			}
			for(int i = 0; i < AXES.length; i++) {
				GlStateManager.texGen(AXES[i], 9216);
				GlStateManager.texGen(AXES[i], 9474, PLANES[i]);
				GlStateManager.enableTexGenCoord(AXES[i]);
			}

			GlStateManager.matrixMode(5890);
			GlStateManager.pushMatrix();
			GlStateManager.loadIdentity();
			GlStateManager.translate(.5f, .5f, 0f);
			GlStateManager.scale(.5f, .5f, 1f);
			float f2 = j + 1;
			GlStateManager.translate(17f / f2, (2f + f2 / 1.5f) * ((float) Minecraft.getSystemTime() % 800000f / 800000f), 0f);
			GlStateManager.rotate((f2 * f2 * 4321f + f2 * 9f) * 2f, 0f, 0f, 1f);
			GlStateManager.scale(4.5f - f2 / 4f, 4.5f - f2 / 4f, 1f);
			GlStateManager.multMatrix(PROJECTION);
			GlStateManager.multMatrix(MODELVIEW);
			GlStateManager.matrixMode(5888);

			GlStateManager.color((RANDOM.nextFloat() * .5f + .1f) * f1, (RANDOM.nextFloat() * .5f + .4f) * f1, (RANDOM.nextFloat() * .5f + .5f) * f1, 1f);
			drawList(list);

			GlStateManager.matrixMode(5890);
			GlStateManager.popMatrix();
			GlStateManager.matrixMode(5888);
		}
		GlStateManager.disableBlend();
		for(GlStateManager.TexGen axis : AXES) GlStateManager.disableTexGenCoord(axis);
		if(passes > 1) Minecraft.getMinecraft().entityRenderer.setupFogColor(false);
	}
}
