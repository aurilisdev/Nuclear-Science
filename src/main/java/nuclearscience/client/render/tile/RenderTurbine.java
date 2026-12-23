package nuclearscience.client.render.tile;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import nuclearscience.client.NuclearScienceClientRegister;
import nuclearscience.common.block.BlockTurbine;
import nuclearscience.common.tile.TileTurbine;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderTurbine extends AbstractTileRenderer<TileTurbine> {

    public RenderTurbine(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileTurbine tileEntityIn, float partialTicks, PoseStack matrixStackIn,
	    GeometryBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	boolean isCore = tileEntityIn.isCore.getValue();
	SimpleModelWrapper ibakedmodel = minecraft().getModelManager()
		.getStandaloneModel(NuclearScienceClientRegister.MODEL_TURBINEROTORLAYER);
	double daytime = System.currentTimeMillis() / 5.0 * (tileEntityIn.spinSpeed.getValue() / 20.0);
	if (!isCore && tileEntityIn.getBlockState().getValue(BlockTurbine.RENDER)) {
	    matrixStackIn.pushPose();
	    matrixStackIn.translate(8 / 16.0, 4.75 / 16.0, 8 / 16.0);
	    matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, (float) (daytime * 20 % 360), 0)));
	    // matrixStackIn.mulPose(new Quaternion(0, (float) (daytime * 20 % 360), 0,
	    // true));
	    RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		    combinedOverlayIn);
	    matrixStackIn.popPose();
	    matrixStackIn.pushPose();
	    matrixStackIn.translate(8 / 16.0, 7.75 / 16.0, 8 / 16.0);
	    matrixStackIn.mulPose(
		    new Matrix4f().set(MathUtils.rotQuaternionDeg(0, (float) (daytime * 20 % 360 + 22.5f), 0)));
	    // matrixStackIn.mulPose(new Quaternion(0, (float) (daytime * 20 % 360 + 22.5f),
	    // 0, true));
	    RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		    combinedOverlayIn);
	    matrixStackIn.popPose();
	    matrixStackIn.pushPose();
	    matrixStackIn.translate(8 / 16.0, 10.75 / 16.0, 8 / 16.0);
	    matrixStackIn.mulPose(
		    new Matrix4f().set(MathUtils.rotQuaternionDeg(0, (float) (daytime * 20 % 360 + 45.0f), 0)));
	    // matrixStackIn.mulPose(new Quaternion(0, (float) (daytime * 20 % 360 + 45.0f),
	    // 0, true));
	    RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		    combinedOverlayIn);
	    matrixStackIn.popPose();
	} else if (isCore) {
	    float size = 3;
	    matrixStackIn.pushPose();
	    matrixStackIn.translate(8 / 16.0, 4.75 / 16.0, 8 / 16.0);
	    matrixStackIn.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, (float) (daytime * 20 % 360), 0)));
	    // matrixStackIn.mulPose(new Quaternion(0, (float) (daytime * 20 % 360), 0,
	    // true));
	    matrixStackIn.scale(size, 1, size);
	    RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		    combinedOverlayIn);
	    matrixStackIn.popPose();
	    matrixStackIn.pushPose();
	    matrixStackIn.translate(8 / 16.0, 7.75 / 16.0, 8 / 16.0);
	    matrixStackIn.mulPose(
		    new Matrix4f().set(MathUtils.rotQuaternionDeg(0, (float) (daytime * 20 % 360 + 22.5f), 0)));
	    // matrixStackIn.mulPose(new Quaternion(0, (float) (daytime * 20 % 360 + 22.5f),
	    // 0, true));
	    matrixStackIn.scale(size, 1, size);
	    RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		    combinedOverlayIn);
	    matrixStackIn.popPose();
	    matrixStackIn.pushPose();
	    matrixStackIn.translate(8 / 16.0, 10.75 / 16.0, 8 / 16.0);
	    matrixStackIn.mulPose(
		    new Matrix4f().set(MathUtils.rotQuaternionDeg(0, (float) (daytime * 20 % 360 + 45.0f), 0)));
	    // matrixStackIn.mulPose(new Quaternion(0, (float) (daytime * 20 % 360 + 45.0f),
	    // 0, true));
	    matrixStackIn.scale(size, 1, size);
	    RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		    combinedOverlayIn);
	    matrixStackIn.popPose();
	    matrixStackIn.pushPose();
	    matrixStackIn.translate(0.5, 0.5, 0.5);
	    matrixStackIn.scale(size, 1, size);
	    ibakedmodel = Minecraft.getInstance().getModelManager()
		    .getStandaloneModel(NuclearScienceClientRegister.MODEL_TURBINECASING);
	    RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, matrixStackIn, bufferIn, combinedLightIn,
		    combinedOverlayIn);
	    matrixStackIn.popPose();
	}
    }

    @Override
    public AABB getRenderBoundingBox(@SuppressWarnings("null")     TileTurbine blockEntity) {
	return blockEntity.isCore.getValue() ? super.getRenderBoundingBox(blockEntity).inflate(1, 0, 1)
		: super.getRenderBoundingBox(blockEntity);
    }
}
