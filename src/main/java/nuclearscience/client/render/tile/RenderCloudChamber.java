package nuclearscience.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.phys.Vec3;
import nuclearscience.common.tile.TileCloudChamber;
import voltaic.Voltaic;
import voltaic.client.render.AbstractTileRenderer;

public class RenderCloudChamber extends AbstractTileRenderer<TileCloudChamber> {

    private static final double MAX_COUNT = 20.0;

    public RenderCloudChamber(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileCloudChamber tile, float partialTicks, PoseStack stack, MultiBufferSource bufferIn,
	    int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	ClientLevel level = level();
	if (level == null || !tile.active.getValue())
	    return;

	double countPerc = Math.min(1.0, tile.sources.getValue().size() / MAX_COUNT);

	if (level.getRandom().nextFloat() > countPerc * 0.2)
	    return;

	BlockPos pos = tile.getBlockPos();

	double x = Voltaic.RANDOM.nextDouble(0.75) + 0.125;
	double y = Voltaic.RANDOM.nextDouble(0.75) + 0.125;
	double z = Voltaic.RANDOM.nextDouble(0.75) + 0.125;

	/*
	 * 1.21.4: DustParticleOptions now carries an RGB24 int instead of a Vector3f
	 * (see ARGB), so the previous white Vector3f(1, 1, 1) becomes the equivalent
	 * opaque white literal.
	 */
	minecraft().particleEngine.createParticle(new DustParticleOptions(0xFFFFFF, 0.5F), pos.getX() + x,
		pos.getY() + y, pos.getZ() + z, 0, 0, 0);

    }
}
