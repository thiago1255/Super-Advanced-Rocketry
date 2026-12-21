package zmaster587.advancedRocketry.client.render.multiblocks;

import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import zmaster587.advancedRocketry.backwardCompat.ModelFormatException;
import zmaster587.advancedRocketry.backwardCompat.Vertex;
import zmaster587.advancedRocketry.backwardCompat.WavefrontObject;
import zmaster587.advancedRocketry.tile.multiblock.TileAnySideConsumer;
import zmaster587.libVulpes.block.RotatableBlock;

import java.nio.FloatBuffer;

public class RenderMultiModel<T extends TileAnySideConsumer> extends TileEntitySpecialRenderer<T> {

	private static final FloatBuffer MATRIX = GLAllocation.createDirectFloatBuffer(16);

	private final String[] models;
	private final ResourceLocation texture;
	private final float anchor;
	private int[] lists;

	public RenderMultiModel(float anchor, String texture, String... models) {
		this.anchor = anchor;
		this.texture = new ResourceLocation("advancedrocketry:textures/models/" + texture + ".png");
		this.models = models;
	}

	protected void transform(int part) {}

	protected EnumFacing front(T tile) {
		return RotatableBlock.getFront(tile.getWorld().getBlockState(tile.getPos()));
	}

	protected EnumFacing front(T tile, int part) { return front(tile); }

	protected void drawList(int list) {
		GlStateManager.pushMatrix();
		GlStateManager.multMatrix(MATRIX);
		GL11.glCallList(list);
		GlStateManager.popMatrix();
	}

	protected void draw(int part, int list, T tile, double x, double y, double z) {
		bindTexture(texture);
		drawList(list);
	}

	private int compile(int part) {
		try {
			WavefrontObject model = new WavefrontObject(new ResourceLocation("advancedrocketry:models/" + models[part] + ".obj"));
			float max = 0;
			for(Vertex v : model.vertices)
				max = Math.max(max, Math.max(Math.abs(v.x), Math.max(Math.abs(v.y), Math.abs(v.z))));
			int list = GLAllocation.generateDisplayLists(1);
			GL11.glNewList(list, GL11.GL_COMPILE);
			GL11.glPushMatrix();
			transform(part);
			if(max > 8) GL11.glScalef(1f / 16f, 1f / 16f, 1f / 16f);
			model.renderAll();
			GL11.glPopMatrix();
			GL11.glEndList();
			return list;
		} catch (ModelFormatException e) {
			e.printStackTrace();
			return 0;
		}
	}

	private void fillMatrix(int variant, int fx, int fz, double x, double y, double z) {
		float xx = -fz, xz = fx, yx = 0, yy = variant == 1 ? -1 : 1, yz = 0, zx = -fx, zy = 0, zz = -fz;
		if(variant == 2) {
			xx = fz; xz = -fx;
			yx = -fx; yy = 0; yz = -fz;
			zx = 0; zy = 1; zz = 0;
		}
		MATRIX.clear();
		MATRIX.put(xx).put(0).put(xz).put(0).put(yx).put(yy).put(yz).put(0).put(zx).put(zy).put(zz).put(0).put((float)(x + .5 + anchor * yx)).put((float)(y + .5 + anchor * yy)).put((float)(z + .5 + anchor * yz)).put(1).flip();
	}

	@Override
	public void render(T tile, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
		if(!tile.canRender()) return;

		if(lists == null) {
			lists = new int[models.length];
			for(int i = 0; i < lists.length; i++)
				lists[i] = compile(i);
		}

		GlStateManager.enableRescaleNormal();
		if(tile.getVariant() == 1) GL11.glFrontFace(GL11.GL_CW);

		for(int i = 0; i < lists.length; i++) {
			if(lists[i] == 0) continue;
			EnumFacing front = front(tile, i);
			fillMatrix(tile.getVariant(), front.getFrontOffsetX(), front.getFrontOffsetZ(), x, y, z);
			draw(i, lists[i], tile, x, y, z);
		}

		if(tile.getVariant() == 1) GL11.glFrontFace(GL11.GL_CCW);
		GlStateManager.disableRescaleNormal();
	}
}
