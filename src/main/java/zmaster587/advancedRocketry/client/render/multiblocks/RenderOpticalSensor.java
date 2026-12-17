package zmaster587.advancedRocketry.client.render.multiblocks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import zmaster587.advancedRocketry.backwardCompat.ModelFormatException;
import zmaster587.advancedRocketry.backwardCompat.Vertex;
import zmaster587.advancedRocketry.backwardCompat.WavefrontObject;
import zmaster587.advancedRocketry.tile.multiblock.TileOpticalSensor;
import zmaster587.libVulpes.block.RotatableBlock;

import java.nio.FloatBuffer;
import java.util.Random;

public class RenderOpticalSensor extends TileEntitySpecialRenderer<TileOpticalSensor> {

	private static final ResourceLocation TEXTURE = new ResourceLocation("advancedrocketry:textures/models/detectors.png");
	private static final ResourceLocation END_SKY = new ResourceLocation("textures/environment/end_sky.png");
	private static final ResourceLocation END_PORTAL = new ResourceLocation("textures/entity/end_portal.png");
	private static final GlStateManager.TexGen[] AXES = {GlStateManager.TexGen.S, GlStateManager.TexGen.T, GlStateManager.TexGen.R};
	private static final FloatBuffer[] PLANES = {plane(1, 0, 0), plane(0, 1, 0), plane(0, 0, 1)};
	private static final FloatBuffer MODELVIEW = GLAllocation.createDirectFloatBuffer(16), PROJECTION = GLAllocation.createDirectFloatBuffer(16);
	private static final Random RANDOM = new Random();

	private final FloatBuffer matrix = GLAllocation.createDirectFloatBuffer(16);
	private final WavefrontObject sensor = load("opticalsensor"), lens = load("opticallens");
	private final float scale = scale(sensor);
	private int sensorList, lensList;

	private static FloatBuffer plane(float x, float y, float z) {
		FloatBuffer buffer = GLAllocation.createDirectFloatBuffer(4);
		buffer.put(x).put(y).put(z).put(0).flip();
		return buffer;
	}

	private static WavefrontObject load(String name) {
		try {
			return new WavefrontObject(new ResourceLocation("advancedrocketry:models/" + name + ".obj"));
		} catch (ModelFormatException e) {
			e.printStackTrace();
			return null;
		}
	}

	private static float scale(WavefrontObject model) {
		if(model == null) return 1f;
		float max = 0;
		for(Vertex v : model.vertices)
			max = Math.max(max, Math.max(Math.abs(v.x), Math.max(Math.abs(v.y), Math.abs(v.z))));
		return max > 8 ? 1f / 16f : 1f;
	}

	private static int compile(WavefrontObject model) {
		int list = GLAllocation.generateDisplayLists(1);
		GL11.glNewList(list, GL11.GL_COMPILE);
		model.renderAll();
		GL11.glEndList();
		return list;
	}

	private void fillMatrix(int variant, int fx, int fz, double x, double y, double z, float s) {
		float yx = 0, yy = 1, yz = 0, zx = -fx, zy = 0, zz = -fz;
		double ox = x + .5 - fx, oy = y, oz = z + .5 - fz;
		if(variant == 1) {
			yy = -1;
			oy = y + 1;
		} else if(variant == 2) {
			yx = -fx; yy = 0; yz = -fz;
			zx = 0; zy = 1; zz = 0;
			ox = x + .5 + .5 * fx; oy = y + 1.5; oz = z + .5 + .5 * fz;
		}
		matrix.clear();
		matrix.put(-fz * s).put(0).put(fx * s).put(0).put(yx * s).put(yy * s).put(yz * s).put(0).put(zx * s).put(zy * s).put(zz * s).put(0).put((float)ox).put((float)oy).put((float)oz).put(1).flip();
	}

	private static int passes(double d) {
		return d > 2304 ? 3 : d > 1024 ? 6 : d > 256 ? 10 : 15;
	}

	@Override
	public void render(TileOpticalSensor tile, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
		if(!tile.canRender() || sensor == null) return;

		EnumFacing front = RotatableBlock.getFront(tile.getWorld().getBlockState(tile.getPos()));
		fillMatrix(tile.getVariant(), front.getFrontOffsetX(), front.getFrontOffsetZ(), x, y, z, scale);
		if(sensorList == 0) {
			sensorList = compile(sensor);
			lensList = lens == null ? 0 : compile(lens);
		}

		GlStateManager.enableRescaleNormal();
		if(tile.getVariant() != 0) GL11.glFrontFace(GL11.GL_CW);

		bindTexture(TEXTURE);
		drawList(sensorList);
		if(lensList != 0) {
			GlStateManager.disableLighting();
			GlStateManager.disableCull();
			if(tile.isActive()) renderPortal(x * x + y * y + z * z);
			else renderBlack();
			GlStateManager.color(1, 1, 1, 1);
			GlStateManager.enableCull();
			GlStateManager.enableLighting();
		}

		if(tile.getVariant() != 0) GL11.glFrontFace(GL11.GL_CCW);
		GlStateManager.disableRescaleNormal();
	}

	private void drawList(int list) {
		GlStateManager.pushMatrix();
		GlStateManager.multMatrix(matrix);
		GL11.glCallList(list);
		GlStateManager.popMatrix();
	}

	private void renderBlack() {
		GlStateManager.disableTexture2D();
		GlStateManager.color(0, 0, 0, 1);
		drawList(lensList);
		GlStateManager.enableTexture2D();
	}

	private void renderPortal(double distanceSq) {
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
			drawList(lensList);

			GlStateManager.matrixMode(5890);
			GlStateManager.popMatrix();
			GlStateManager.matrixMode(5888);
		}
		GlStateManager.disableBlend();
		for(GlStateManager.TexGen axis : AXES) GlStateManager.disableTexGenCoord(axis);
		if(passes > 1) Minecraft.getMinecraft().entityRenderer.setupFogColor(false);
	}
}
