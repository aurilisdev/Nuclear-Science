package nuclearscience.client.render.event.levelstage;

import java.util.HashSet;
import java.util.Iterator;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import nuclearscience.common.tile.TileCloudChamber;
import voltaic.client.event.AbstractLevelStageHandler;

public class HandlerCloudChamber extends AbstractLevelStageHandler {

    public static final HandlerCloudChamber INSTANCE = new HandlerCloudChamber();

    private final HashSet<TileCloudChamber> locations = new HashSet<>();

    /*
     * 1.21.8: RenderLevelStageEvent.Stage is gone - each render stage is now its
     * own event subclass, so the stage this handler drew at (AFTER_TRIPWIRE_BLOCKS)
     * is expressed by NuclearScienceClientEvents subscribing to
     * RenderLevelStageEvent.AfterTripwireBlocks and invoking only this handler
     * there. See PORTING_NOTES_1.21.8.md.
     */
    @Override
    public boolean shouldRender() {
	return true;
    }

    // MC 26.2: LevelRenderer no longer hands out a raw line buffer at level stages
    // and the old
    // ShapeRenderer.renderLineBox path is gone, so each chamber's source outlines
    // are drawn through
    // the per-frame gizmo pipeline instead (world-space cuboid strokes). Gizmos
    // drop the camera
    // translation because they are already world-space; the white 1 px stroke
    // matches the previous
    // ARGB white box. Per-source frustum culling is kept.
    @Override
    public void render(Camera camera, Frustum frustum, LevelRenderer levelRenderer, PoseStack poseStack,
	    Matrix4f matrix4f, Minecraft minecraft, int renderTick, DeltaTracker deltaTracker) {
	try (var _ = levelRenderer.collectPerFrameRenderThreadGizmos()) {
	    Iterator<TileCloudChamber> it = locations.iterator();
	    while (it.hasNext()) {
		TileCloudChamber chamber = it.next();
		if (chamber == null || chamber.isRemoved()) {
		    it.remove();
		    continue;
		}
		Level level = chamber.getLevel();
		if (level == null || !level.isLoaded(chamber.getBlockPos()) || !chamber.active.getValue()) {
		    it.remove();
		    continue;
		}
		chamber.sources.getValue().forEach(source -> {
		    AABB outline = new AABB(source);
		    if (!frustum.isVisible(outline))
			return;
		    Gizmos.cuboid(outline, GizmoStyle.stroke(0xFFFFFFFF, 1.0F));
		});
	    }
	}
    }

    @Override
    public void clear() {
	locations.clear();
    }

    public static void addSources(TileCloudChamber chamber) {
	INSTANCE.locations.add(chamber);
    }

    public static void removeSources(TileCloudChamber chamber) {
	INSTANCE.locations.remove(chamber);
    }
}
