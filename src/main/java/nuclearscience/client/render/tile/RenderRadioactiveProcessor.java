package nuclearscience.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import voltaic.api.fluid.PropertyFluidTank;
import nuclearscience.common.tile.TileRadioactiveProcessor;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentFluidHandlerMulti;
import voltaic.prefab.utilities.RenderingUtils;

public class RenderRadioactiveProcessor extends AbstractTileRenderer<TileRadioactiveProcessor> {

    private static final float DELTA_Y = 4.0F / 16.0F;

    public RenderRadioactiveProcessor(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileRadioactiveProcessor tile, float partialTicks, PoseStack matrix, MultiBufferSource buffer,
	    int combinedLight, int overlay, Vec3 cameraPos) {

	matrix.pushPose();

	Direction facing = tile.getFacing();
	ComponentFluidHandlerMulti multi = tile.requireComponent(IComponentType.FluidHandler);
	/*
	 * 1.21.4: Sheets.translucentCullBlockSheet() and
	 * RenderType.entityTranslucentCull were removed; entity translucent on the
	 * block atlas is the surviving equivalent (same choice as Electrodynamics).
	 */
	VertexConsumer builder = buffer.getBuffer(RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));

	PropertyFluidTank input = multi.getInputTanks()[0];

	if (input.isEmpty()) {
	    matrix.popPose();
	    return;
	}

	AABB box = null;
	float maxY = DELTA_Y * ((float) input.getFluidAmount() / (float) TileRadioactiveProcessor.MAX_TANK_CAPACITY)
		+ 7.0F / 16.0F;

	switch (facing) {
	case NORTH:
	    box = new AABB(4 / 16.0, 7 / 16.0, 0.5 / 16.0, 12 / 16.0, maxY, 1 / 16.0);

	    RenderingUtils.renderFluidBox(matrix, minecraft(), builder, box, input.getFluid(), combinedLight, overlay,
		    RenderingUtils.ALL_FACES);

	    break;
	case SOUTH:
	    box = new AABB(4 / 16.0, 7 / 16.0, 15.5 / 16.0, 12 / 16.0, maxY, 15 / 16.0);

	    RenderingUtils.renderFluidBox(matrix, minecraft(), builder, box, input.getFluid(), combinedLight, overlay,
		    RenderingUtils.ALL_FACES);
	    break;
	case EAST:
	    box = new AABB(15.5 / 16.0, 7 / 16.0, 4 / 16.0, 15 / 16.0, maxY, 12 / 16.0);

	    RenderingUtils.renderFluidBox(matrix, minecraft(), builder, box, input.getFluid(), combinedLight, overlay,
		    RenderingUtils.ALL_FACES);
	    break;
	case WEST:
	    box = new AABB(0.5 / 16.0, 7 / 16.0, 4 / 16.0, 1 / 16.0, maxY, 12 / 16.0);

	    RenderingUtils.renderFluidBox(matrix, minecraft(), builder, box, input.getFluid(), combinedLight, overlay,
		    RenderingUtils.ALL_FACES);

	    break;
	default:
	    break;
	}
	matrix.popPose();
    }

}
