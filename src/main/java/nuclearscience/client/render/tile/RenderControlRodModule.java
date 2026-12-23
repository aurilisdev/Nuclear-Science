package nuclearscience.client.render.tile;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import nuclearscience.client.NuclearScienceClientRegister;
import nuclearscience.client.render.NSWorldText;
import nuclearscience.common.tile.reactor.TileControlRod;
import nuclearscience.common.tile.reactor.logisticsnetwork.TileControlRodModule;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.Color;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderControlRodModule extends AbstractTileRenderer<TileControlRodModule> {

    private static final double MAX_DELTA = 13.0 / 16.0;

    public RenderControlRodModule(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileControlRodModule tile, float partialTicks, PoseStack stack, GeometryBufferSource bufferIn,
	    int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	stack.pushPose();

	stack.translate(0.5, 0.5, 0.5);

	Direction facing = tile.getFacing();

	int sign = 1;

	if (facing == Direction.WEST || facing == Direction.EAST) {
	    sign = -1;
	}

	stack.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, facing.toYRot() - sign * 90, 0)));

	double insertion = tile.insertion.getValue() / (double) TileControlRod.MAX_EXTENSION;

	stack.translate(0, 0, -MAX_DELTA * insertion);

	RenderingUtils.renderModel(
		minecraft().getModelManager()
			.getStandaloneModel(NuclearScienceClientRegister.MODEL_CONTROLRODMODULE_ROD),
		ChunkSectionLayer.SOLID, stack, bufferIn, combinedLightIn, combinedOverlayIn);

	stack.popPose();

	if (!tile.linked.getValue())
	    return;

	Font font = Minecraft.getInstance().font;

	stack.pushPose();

	stack.translate(0.5, 0.5, 0.5);

	rotateMatrix(stack, facing);

	stack.translate(0, 0.175, 0.1775);

	Component transfer = ChatFormatter.getChatDisplayShort(
		(double) tile.insertion.getValue() / (double) TileControlRod.MAX_EXTENSION * 100.0,
		DisplayUnits.PERCENTAGE);

	float scale = 0.0215F / (font.width(transfer) / 16.0F);

	stack.scale(-scale, -scale, -scale);

	Matrix4f matrix4f = stack.last().pose();

	float textX = -font.width(transfer) / 2.0f;

	// MC 26.2: Font#drawInBatch is gone; see NSWorldText for the prepareText
	// pipeline.
	NSWorldText.drawInBatch(font, transfer, textX, 0, Color.WHITE.color(), matrix4f, bufferIn, combinedLightIn);

	stack.popPose();
    }

    private static void rotateMatrix(PoseStack stack, Direction dir) {
	switch (dir) {
	case EAST -> stack.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, -90, 0)));// stack.mulPose(new
											      // Quaternion(0, -90, 0,
	// true));
	case SOUTH -> stack.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, 180, 0)));// stack.mulPose(new
											       // Quaternion(0, 180, 0,
	// true));
	case WEST -> stack.mulPose(new Matrix4f().set(MathUtils.rotQuaternionDeg(0, 90, 0)));// stack.mulPose(new
											     // Quaternion(0, 90, 0,
	// true));
	default -> {
	}
	}
    }
}
