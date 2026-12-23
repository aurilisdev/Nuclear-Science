package nuclearscience.client.render.tile;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import nuclearscience.client.render.NSWorldText;
import nuclearscience.common.tile.reactor.fusion.TileFusionReactorCore;
import nuclearscience.prefab.utils.NuclearTextUtils;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.utilities.math.Color;

public class RenderFusionReactorCore extends AbstractTileRenderer<TileFusionReactorCore> {

    public RenderFusionReactorCore(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileFusionReactorCore tileEntityIn, float partialTicks, PoseStack matrixStackIn,
	    GeometryBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	BlockPos pos = tileEntityIn.getBlockPos();
	LocalPlayer player = Minecraft.getInstance().player;
	if (player == null)
	    return;

	if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 32) {
	    renderFloatingText(matrixStackIn, bufferIn,
		    NuclearTextUtils.tooltip("deuteriumlevel", tileEntityIn.deuterium.getValue()), 0.5f, 0.7f + 1, 0.5f,
		    Color.WHITE.color(), combinedLightIn);
	    renderFloatingText(matrixStackIn, bufferIn,
		    NuclearTextUtils.tooltip("tritiumlevel", tileEntityIn.tritium.getValue()), 0.5f, 0.3f + 1, 0.5f,
		    Color.WHITE.color(), combinedLightIn);

	    renderFloatingText(matrixStackIn, bufferIn,
		    NuclearTextUtils.tooltip("deuteriumlevel", tileEntityIn.deuterium.getValue()), 0.5f, 0.7f - 1, 0.5f,
		    Color.WHITE.color(), combinedLightIn);
	    renderFloatingText(matrixStackIn, bufferIn,
		    NuclearTextUtils.tooltip("tritiumlevel", tileEntityIn.tritium.getValue()), 0.5f, 0.3f - 1, 0.5f,
		    Color.WHITE.color(), combinedLightIn);
	}
    }

    public void renderFloatingText(PoseStack matrixStackIn, GeometryBufferSource bufferIn, Component text, float x,
	    float y, float z, int color, int combinedLightIn) {
	Camera camera = minecraft().getEntityRenderDispatcher().camera;
	if (camera == null)
	    return;

	matrixStackIn.pushPose();

	matrixStackIn.translate(x, y, z);

	matrixStackIn.scale(-0.025F, -0.025F, 0.025F);

	// MC 1.21.11 removed Camera#getYRot/getXRot; the camera's rotation quaternion
	// is the direct
	// replacement for this hand-built billboard orientation (rotationYXZ(yaw,
	// -pitch, 0)).
	// TODO(1.21.11-open-question): confirm billboard facing parity in-game -
	// camera.rotation() should be
	// equivalent to the old manual construction, but its exact sign convention
	// could not be verified
	// against a live gate-passed reference.
	matrixStackIn.mulPose(new Matrix4f().set(camera.rotation()));

	Matrix4f matrix4f = matrixStackIn.last().pose();

	int backgroundColor = (int) (minecraft().options.getBackgroundOpacity(0.76F) * 255) << 24;

	Font font = Minecraft.getInstance().font;

	float xOffset = -font.width(text) / 2f;

	// MC 26.2: Font#drawInBatch is gone; see NSWorldText for the prepareText
	// pipeline (the old
	// backgroundColor argument maps onto prepareText's background colour).
	NSWorldText.drawInBatch(font, text, xOffset, 0, color, matrix4f, bufferIn, backgroundColor, combinedLightIn);

	matrixStackIn.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(@SuppressWarnings("null")     TileFusionReactorCore blockEntity) {
	return super.getRenderBoundingBox(blockEntity);// AABB.encapsulatingFullBlocks(blockEntity.getBlockPos().above(),
						       // blockEntity.getBlockPos().below());
    }
}
