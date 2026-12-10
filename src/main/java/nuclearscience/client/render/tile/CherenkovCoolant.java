package nuclearscience.client.render.tile;

import javax.annotation.Nullable;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import nuclearscience.NuclearScience;

public final class CherenkovCoolant {
    public static final float RADIUS = 4.5F;
    private static final int SLICES = 32;

    /*
     * 1.21.5: ShaderProgram and RegisterShadersEvent are gone. A shader is now
     * referenced by name from a RenderPipeline, and the settings that used to sit
     * in RenderStateShard - blend function, culling and the write mask - moved into
     * the pipeline builder. BlendFunction.LIGHTNING is the SRC_ALPHA/ONE pair
     * LIGHTNING_TRANSPARENCY set up, culling is off as NO_CULL was, and depth
     * writing stays off because COLOR_WRITE wrote colour only. GameTime must be
     * declared here: GlProgram fills it from RenderSystem on every draw, but only
     * for uniforms the pipeline declares. The shader files stay where they are;
     * ShaderManager compiles every .vsh/.fsh under assets/<namespace>/shaders and
     * looks a pipeline's shaders up by that id, so
     * nuclearscience:core/cherenkov_coolant still resolves to the same files.
     */
    private static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_SNIPPET)
	    .withLocation(NuclearScience.rl("pipeline/cherenkov_coolant"))
	    .withVertexShader(NuclearScience.rl("core/cherenkov_coolant"))
	    .withFragmentShader(NuclearScience.rl("core/cherenkov_coolant")).withUniform("GameTime", UniformType.FLOAT)
	    .withBlend(BlendFunction.LIGHTNING).withCull(false).withDepthWrite(false)
	    .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS).build();

    // The pipeline is only compiled once it has been registered, so the RenderType
    // is built in that
    // handler rather than in a static initialiser.
    private static @Nullable RenderType glow;

    public static void register(RegisterRenderPipelinesEvent event) {
	event.registerPipeline(PIPELINE);
	glow = RenderType.create("nuclearscience_cherenkov_coolant", 32 * 4 * 32, PIPELINE,
		RenderType.CompositeState.builder().createCompositeState(false));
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
