package nuclearscience.client.render.tile;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
// MC 26.4: RenderPipeline moved from com.mojang.renderpearl.api.pipeline to
// com.mojang.blaze3d.pipeline; the state types stayed with renderpearl.
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
// MC 26.4: OitPipelineSet is gone; OIT variants are now per-stage pipelines
// registered via RegisterRenderPipelinesEvent#registerOit.
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import nuclearscience.NuclearScience;
import voltaic.client.render.GeometryBufferSource;

public final class CherenkovCoolant {
    public static final float RADIUS = 4.5F;
    private static final int SLICES = 32;

    private static final RenderPipeline.Snippet COOLANT = RenderPipeline.builder()
	    .withBindGroupLayout(BindGroupLayouts.GLOBALS).withBindGroupLayout(BindGroupLayouts.PROJECTION)
	    .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
	    .withVertexShader(NuclearScience.rl("core/cherenkov_coolant"))
	    .withFragmentShader(NuclearScience.rl("core/cherenkov_coolant")).withCull(false)
	    .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR).withPrimitiveTopology(PrimitiveTopology.QUADS)
	    .buildSnippet();
    private static final RenderPipeline PIPELINE = RenderPipeline.builder(COOLANT)
	    .withLocation(NuclearScience.rl("pipeline/cherenkov_coolant"))
	    .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
	    .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false)).build();
    // Like lightning, the glow adds light but does not occlude other transparent
    // surfaces.
    private static final RenderPipeline OIT_PIPELINE = RenderPipeline.builder(COOLANT)
	    .withLocation(NuclearScience.rl("pipeline/cherenkov_coolant_oit")).withShaderDefine("OIT_ADDITIVE").build();

    // The pipeline is only compiled once it has been registered, so the RenderType
    // is built in that
    // handler rather than in a static initialiser.
    private static @Nullable RenderType glow;

    public static void register(RegisterRenderPipelinesEvent event) {
	event.registerStaticPipeline(PIPELINE, RenderPassLayouts.COLOR_DEPTH);
	// MC 26.4: OIT variants are registered through the dynamic pipeline registrar.
	event.registerDynamicPipelines((registrar, context) -> registrar.registerOit(stage -> OIT_PIPELINE));
	glow = RenderType.create("nuclearscience_cherenkov_coolant",
		RenderSetup.builder(stage -> stage == null ? PIPELINE : OIT_PIPELINE).createRenderSetup());
    }

    public static void render(PoseStack matrix, GeometryBufferSource buffers, int alpha) {
	RenderType lGlow = glow;
	if (lGlow == null)
	    return;

	matrix.pushPose();
	matrix.translate(0.5, 0.5, 0.5);
	// MC 1.21.11 removed EntityRenderDispatcher#cameraOrientation; the camera's
	// rotation quaternion from
	// the game renderer is the direct replacement for orienting this billboard
	// toward the viewer.
	// TODO(1.21.11-open-question): confirm billboard facing parity in-game - no
	// live gate-passed billboard
	// reference exists in Voltaic/Electrodynamics, so whether this rotation must be
	// conjugated could not
	// be verified without rendering the coolant volume.
	// MC 26.2: GameRenderer#getMainCamera is now mainCamera.
	matrix.mulPose(new Matrix4f().set(Minecraft.getInstance().gameRenderer.mainCamera().rotation()));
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
