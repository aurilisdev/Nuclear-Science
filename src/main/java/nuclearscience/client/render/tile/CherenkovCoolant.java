package nuclearscience.client.render.tile;

import javax.annotation.Nullable;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.client.renderer.ShaderProgram;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import nuclearscience.NuclearScience;

public final class CherenkovCoolant {
    public static final float RADIUS = 4.5F;
    private static final int SLICES = 32;

    /*
     * 1.21.4: ShaderInstance is gone; a shader is now the ShaderProgram record and
     * is registered by value through RegisterShadersEvent. The config id has to
     * match what ShaderManager derives from the file layout -
     * FileToIdConverter.json("shaders") turns
     * assets/nuclearscience/shaders/core/cherenkov_coolant.json into
     * nuclearscience:core/cherenkov_coolant, which is also how CoreShaders names
     * its own core programs.
     */
    private static final ShaderProgram SHADER = new ShaderProgram(NuclearScience.rl("core/cherenkov_coolant"),
	    DefaultVertexFormat.POSITION_COLOR, ShaderDefines.EMPTY);

    // ShaderStateShard captures the program eagerly, so the RenderType is built
    // when the shader is
    // registered instead of in a static initialiser that would run before it
    // exists.
    private static @Nullable RenderType glow;

    public static void register(RegisterShadersEvent event) {
	event.registerShader(SHADER);
	glow = RenderType.create("nuclearscience_cherenkov_coolant", DefaultVertexFormat.POSITION_COLOR,
		VertexFormat.Mode.QUADS, 32 * 4 * 32,
		RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(SHADER))
			.setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
			.setCullState(RenderStateShard.NO_CULL).setWriteMaskState(RenderStateShard.COLOR_WRITE)
			.createCompositeState(false));
    }

    public static void render(PoseStack matrix, MultiBufferSource buffers, int alpha) {
	RenderType lGlow = glow;
	if (lGlow == null)
	    return;

	matrix.pushPose();
	matrix.translate(0.5, 0.5, 0.5);
	matrix.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
	PoseStack.Pose pose = matrix.last();
	VertexConsumer out = buffers.getBuffer(lGlow);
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
	out.addVertex(pose, x * RADIUS, y * RADIUS, z * RADIUS).setColor(Math.round((x + 1) * 127.5F),
		Math.round((y + 1) * 127.5F), Math.round((z + 1) * 127.5F), Math.round(2F * alpha / SLICES));
    }
}
