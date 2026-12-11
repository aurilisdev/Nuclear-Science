package nuclearscience.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.phys.Vec3;
import nuclearscience.client.NuclearScienceClientRegister;
import nuclearscience.common.tile.reactor.TileControlRod;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.prefab.utilities.RenderingUtils;

public class RenderFissionControlRod extends AbstractTileRenderer<TileControlRod.TileFissionControlRod> {

    private static final double START_Y = 0;
    private static final double MAX_Y = 13.0 / 16.0;

    public RenderFissionControlRod(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileControlRod.TileFissionControlRod tileEntityIn, float partialTicks, PoseStack stack,
	    MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	stack.pushPose();
	stack.translate(0.5, 0.5, 0.5);
	double insertion = tileEntityIn.insertion.getValue() / (double) TileControlRod.MAX_EXTENSION;
	stack.translate(0, START_Y + MAX_Y * insertion, 0);
	RenderingUtils.renderModel(
		minecraft().getModelManager()
			.getStandaloneModel(NuclearScienceClientRegister.MODEL_FISSIONCONTROLROD_ROD),
		ChunkSectionLayer.SOLID, stack, bufferIn, combinedLightIn, combinedOverlayIn);
	stack.popPose();
    }
}
