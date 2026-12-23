package nuclearscience.client.render.tile;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import nuclearscience.client.render.NSWorldText;
import nuclearscience.common.tile.reactor.logisticsnetwork.TileMonitorModule;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.utilities.math.Color;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderMonitorModule extends AbstractTileRenderer<TileMonitorModule> {

    public RenderMonitorModule(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileMonitorModule tile, float partialTicks, PoseStack stack, GeometryBufferSource bufferIn,
	    int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {

	if (!tile.linked.getValue())
	    return;

	long time = System.currentTimeMillis() % 1500 - 750;

	if (time < 0)
	    return;

	Font font = Minecraft.getInstance().font;

	Direction facing = tile.getFacing();

	stack.pushPose();

	stack.translate(0.5, 0.5, 0.5);

	rotateMatrix(stack, facing);

	stack.translate(0.1, 0.3, -0.188125);

	Component transfer = Component.literal("_");

	int width = font.width(transfer);

	float scale = 0.0215F / (width / 8.0F);

	stack.scale(-scale, -scale, -scale);

	Matrix4f matrix4f = stack.last().pose();

	float textX = -width / 2.0f;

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
