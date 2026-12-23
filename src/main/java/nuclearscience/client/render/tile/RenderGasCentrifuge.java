package nuclearscience.client.render.tile;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.world.phys.Vec3;
import nuclearscience.client.NuclearScienceClientRegister;
import nuclearscience.common.tile.TileGasCentrifuge;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderGasCentrifuge extends AbstractTileRenderer<TileGasCentrifuge> {

    public RenderGasCentrifuge(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileGasCentrifuge tile, float partialTicks, PoseStack poseStack, GeometryBufferSource bufferIn,
	    int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	SimpleModelWrapper ibakedmodel = minecraft().getModelManager()
		.getStandaloneModel(NuclearScienceClientRegister.MODEL_GASCENTRIFUGECENTER);
	poseStack.translate(0.5, 0.5, 0.5);
	double daytime = System.currentTimeMillis() / 5.0 * (tile.spinSpeed.getValue() / 20.0);
	poseStack.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, (float) (daytime * 20 % 360), 0)));
	// poseStack.mulPose(new Matrix4f().set(new Quaternion(0, (float) (daytime * 20
	// % 360), 0, true)));
	RenderingUtils.renderModel(ibakedmodel, ChunkSectionLayer.SOLID, poseStack, bufferIn, combinedLightIn,
		combinedOverlayIn);
    }

}
