package nuclearscience.client.render.event.levelstage;

import java.util.HashSet;
import java.util.Iterator;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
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

    @Override
    public void render(Camera camera, Frustum frustum, LevelRenderer levelRenderer, PoseStack poseStack,
	    Matrix4f matrix4f, Minecraft minecraft, int renderTick, DeltaTracker deltaTracker) {
	MultiBufferSource.BufferSource buffer = minecraft.renderBuffers().bufferSource();
	VertexConsumer builder = buffer.getBuffer(RenderTypes.LINES);
	// MC 1.21.9 renamed Camera#getPosition() to Camera#position().
	Vec3 camPos = camera.position();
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
		poseStack.pushPose();
		poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
		/*
		 * 1.21.4: the static line-box helper moved out of LevelRenderer into
		 * ShapeRenderer.
		 */
		// MC 1.21.9 removed ShapeRenderer.renderLineBox; Block.box reproduces the same
		// edges and the colour/width arguments replace the old float colour.
		ShapeRenderer.renderShape(poseStack, builder,
			Block.box(outline.minX, outline.minY, outline.minZ, outline.maxX, outline.maxY, outline.maxZ),
			0.0, 0.0, 0.0, ARGB.colorFromFloat(1.0F, 1.0F, 1.0F, 1.0F), 1.0F);
		poseStack.popPose();
	    });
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
