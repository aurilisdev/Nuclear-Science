package nuclearscience.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
// MC 26.1: CameraRenderState moved to the level renderer state subpackage.
import net.minecraft.client.renderer.state.level.CameraRenderState;
import nuclearscience.client.render.RecordedBuffers;
import nuclearscience.common.entity.EntityParticle;
import voltaic.prefab.utilities.RenderingUtils;

/**
 * 1.21.4: EntityRenderer gained a second type parameter for the (frozen) entity
 * render state and getTextureLocation(...) was removed. The base state already
 * carries ageInTicks = tickCount + partialTick, which is exactly what the
 * pulsing scale below used to compute itself, so no custom state class is
 * needed here.
 */
public class RenderParticle extends EntityRenderer<EntityParticle, EntityRenderState> {

    private static final float MAX_SCALE = 0.02F;
    private static final float MIN_SCALE = 0.01F;
    private static final float DELTA_SCALE = MAX_SCALE - MIN_SCALE;

    public RenderParticle(EntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public EntityRenderState createRenderState() {
	return new EntityRenderState();
    }

    /**
     * 1.21.4: Entity.noCulling was removed in favour of this renderer-side hook.
     */
    @Override
    protected boolean affectedByCulling(@SuppressWarnings("null")     EntityParticle entityIn) {
	return false;
    }

    // MC 1.21.11 replaced EntityRenderer#render with submit(...); the collector
    // carries the render
    // state, so the multi buffer source comes from Minecraft's render buffers (as
    // other 1.21.11 entity
    // renderers do) and super.submit keeps vanilla's leash and name-tag handling
    @Override
    public void submit(@SuppressWarnings("null")     EntityRenderState state, PoseStack matrixStackIn, SubmitNodeCollector collector,
	    CameraRenderState camera) {
	super.submit(state, matrixStackIn, collector, camera);
	matrixStackIn.pushPose();
	float perc = (500 - System.currentTimeMillis() % 1000) / 500.0F;
	float scale;
	if (perc < 0) {
	    perc *= -1.0F;
	    // perc = 1.0F - perc;
	    scale = MAX_SCALE - DELTA_SCALE * perc;
	} else {
	    perc = 1.0F - perc;
	    scale = MIN_SCALE + DELTA_SCALE * perc;
	}
	matrixStackIn.scale(scale, scale, scale);
	// MC 26.2: entity renderers no longer receive a MultiBufferSource; the star is
	// recorded through
	// RecordedBuffers (pre-transformed values, same as Voltaic's recording
	// mechanism) and replayed
	// through this renderer's own submit collector while the scaling pose is still
	// on the stack.
	RecordedBuffers buffers = new RecordedBuffers();
	RenderingUtils.renderStar(matrixStackIn, buffers, state.ageInTicks, 60, 1, 1, 1, 0.3f, true);
	buffers.submit(collector, matrixStackIn);
	matrixStackIn.popPose();
    }

}
