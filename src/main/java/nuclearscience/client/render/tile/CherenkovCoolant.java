package nuclearscience.client.render.tile;

import java.io.IOException;

import javax.annotation.Nullable;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraftforge.client.event.RegisterShadersEvent;
import nuclearscience.NuclearScience;
import nuclearscience.common.tile.reactor.fission.TileFissionReactorCore;

public final class CherenkovCoolant extends RenderType {
    private static final int SLICES = 32;
    private static @Nullable ShaderInstance shader;
    private static final RenderType GLOW = RenderType.create("nuclearscience_cherenkov_coolant",
	    DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, SLICES * 4 * DefaultVertexFormat.POSITION_COLOR.getVertexSize(), false, false,
	    CompositeState.builder().setShaderState(new ShaderStateShard(() -> shader))
		    .setTransparencyState(LIGHTNING_TRANSPARENCY)
		    .setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE)
		    .createCompositeState(false));

    private CherenkovCoolant(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize,
	    boolean affectsCrumbling, boolean sortOnUpload, Runnable setupState, Runnable clearState) {
	super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
    }

    public static void register(RegisterShadersEvent event) throws IOException {
	event.registerShader(new ShaderInstance(event.getResourceProvider(), NuclearScience.rl("cherenkov_coolant"),
		DefaultVertexFormat.POSITION_COLOR), loaded -> shader = loaded);
    }

    public static void render(PoseStack matrix, MultiBufferSource buffers, int alpha) {
	if (shader == null) {
	    return;
	}

	matrix.pushPose();
	matrix.translate(0.5, 0.5, 0.5);
	matrix.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
	PoseStack.Pose pose = matrix.last();
	VertexConsumer out = buffers.getBuffer(GLOW);
	// Integrate one smooth radial density field. Depth testing clips each sample
	// against opaque scenery.
	for (int i = 0; i < SLICES; i++) {
	    float z = (2 * i + 1F) / SLICES - 1;
	    float r = (float) Math.sqrt(1 - z * z);
	    vertex(out, pose, -r, -r, z, alpha);
	    vertex(out, pose, r, -r, z, alpha);
	    vertex(out, pose, r, r, z, alpha);
	    vertex(out, pose, -r, r, z, alpha);
	}
	matrix.popPose();
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, int alpha) {
	// Pass normalized sphere coordinates and per-sample intensity without
	// per-reactor uniforms.
	float radius = TileFissionReactorCore.CHERENKOV_RADIUS;
	out.vertex(pose.pose(), x * radius, y * radius, z * radius)
		.color(Math.round((x + 1) * 127.5F), Math.round((y + 1) * 127.5F), Math.round((z + 1) * 127.5F),
			Math.round(2F * alpha / SLICES)).endVertex();
    }
}
