package nuclearscience.client;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import nuclearscience.NuclearScience;
import nuclearscience.client.render.event.levelstage.HandlerCloudChamber;
import voltaic.client.event.AbstractLevelStageHandler;

@EventBusSubscriber(modid = NuclearScience.ID, value = { Dist.CLIENT })
public class NuclearScienceClientEvents {

    private static final List<AbstractLevelStageHandler> LEVEL_STAGE_RENDER_HANDLERS = new ArrayList<>();

    public static void init() {

	LEVEL_STAGE_RENDER_HANDLERS.add(HandlerCloudChamber.INSTANCE);

    }

    /*
     * 1.21.8: RenderLevelStageEvent became abstract, lost getStage() and Stage, and
     * every render stage is now its own event subclass. Stage gating therefore
     * moved from shouldRender(Stage) into per-subclass subscription:
     * HandlerCloudChamber used to filter on AFTER_TRIPWIRE_BLOCKS, so it is invoked
     * from that subclass only. Same pattern as Electrodynamics' client events. See
     * PORTING_NOTES_1.21.8.md.
     */
    @SubscribeEvent
    // MC 26.1: the AFTER_TRIPWIRE_BLOCKS stage was dropped; AfterTranslucentParticles is
    // the next stage after translucent blocks (same substitution as Electrodynamics).
    public static void handleRenderAfterTripwireBlocks(RenderLevelStageEvent.AfterTranslucentParticles event) {
	// MC 1.21.11 removed the camera, culling frustum, render tick and delta tracker from
	// RenderLevelStageEvent. The camera comes from the game renderer; the culling frustum is
	// rebuilt with vanilla's view-rotation and projection matrices, widened to the options
	// FOV * 1.5 (the max fov-modifier clamp) so it can never be narrower than the render
	// frustum. The render tick passes world game time; no current handler reads the tick or
	// delta tracker. Same pattern as ElectrodynamicsClientEvents.
	PoseStack poseStack = event.getPoseStack();
	if (poseStack == null)
	    return;
	Minecraft minecraft = Minecraft.getInstance();
	Camera camera = minecraft.gameRenderer.getMainCamera();
	// MC 26.1: GameRenderer#getProjectionMatrix is gone, but the render state carries the
	// frame's actual projection matrix, which is exactly what the frustum needs (no
	// options-FOV widening required - same substitution as Electrodynamics).
	Frustum frustum = new Frustum(new Matrix4f().rotation(camera.rotation().conjugate(new Quaternionf())),
			new Matrix4f(event.getLevelRenderState().cameraRenderState.projectionMatrix));
	Vec3 cameraPosition = camera.position();
	frustum.prepare(cameraPosition.x, cameraPosition.y, cameraPosition.z);
	LEVEL_STAGE_RENDER_HANDLERS.forEach(handler -> {
	    if (handler.shouldRender()) {
		// TODO(1.21.8-open-question): RenderLevelStageEvent.getProjectionMatrix() was
		// removed in 1.21.8; only
		// getModelViewMatrix() remains on the event. These handlers draw through the
		// event PoseStack and do not
		// consume this matrix, so the substitution is expected to preserve behaviour,
		// but visual parity is
		// unverified (a fresh world has no cloud chamber to exercise it). See
		// PORTING_NOTES_1.21.8.md.
		// MC 26.1: getModelViewMatrix() returns the immutable Matrix4fc; the handler
		// contract takes a mutable Matrix4f, so copy the snapshot (same as
		// ElectrodynamicsClientEvents#renderLevelStage).
		handler.render(camera, frustum, event.getLevelRenderer(), poseStack,
			new Matrix4f(event.getModelViewMatrix()), minecraft,
			(int) event.getLevelRenderState().gameTime, minecraft.getDeltaTracker());
	    }
	});
    }

    @SubscribeEvent
    public static void wipeRenderHashes(ClientPlayerNetworkEvent.LoggingOut event) {
	Player player = event.getPlayer();
	if (player != null) {
	    LEVEL_STAGE_RENDER_HANDLERS.forEach(AbstractLevelStageHandler::clear);
	}
    }

}
