package nuclearscience.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import voltaic.api.fluid.PropertyFluidTank;
import nuclearscience.common.tile.TileNuclearBoiler;
import voltaic.api.gas.GasStack;
import voltaic.api.gas.GasTank;
import voltaic.client.VoltaicClientRegister;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentFluidHandlerMulti;
import voltaic.prefab.tile.components.type.ComponentGasHandlerMulti;
import voltaic.prefab.utilities.RenderingUtils;
import voltaic.prefab.utilities.math.Color;

public class RenderNuclearBoiler extends AbstractTileRenderer<TileNuclearBoiler> {

    private static final float DELTA_Y = 3.6F / 16.0F;

    public RenderNuclearBoiler(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileNuclearBoiler tile, float partialTicks, PoseStack matrix, MultiBufferSource buffer,
	    int light, int overlay, Vec3 cameraPos) {

	matrix.pushPose();

	Direction facing = tile.getFacing();
	/*
	 * 1.21.4: Sheets.translucentCullBlockSheet() and
	 * RenderType.entityTranslucentCull were removed; entity translucent on the
	 * block atlas is the surviving equivalent (same choice as Electrodynamics).
	 */
	VertexConsumer builder = buffer.getBuffer(RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));

	PropertyFluidTank input = tile.<ComponentFluidHandlerMulti>requireComponent(IComponentType.FluidHandler)
		.getInputTanks()[0];

	if (!input.isEmpty()) {

	    drawFluidInput(matrix, builder, input.getFluid(), facing,
		    (float) input.getFluidAmount() / (float) TileNuclearBoiler.MAX_FLUID_TANK_CAPACITY, light, overlay);

	}

	matrix.popPose();

	matrix.pushPose();

	GasTank output = tile.<ComponentGasHandlerMulti>requireComponent(IComponentType.GasHandler).getOutputTanks()[0];

	if (!output.isEmpty()) {

	    drawGasOutput(matrix, builder, output.getGas(), facing,
		    (float) output.getGasAmount() / (float) TileNuclearBoiler.MAX_GAS_TANK_CAPACITY, light, overlay);

	}

	matrix.popPose();

    }

    private void drawFluidInput(PoseStack stack, VertexConsumer builder, FluidStack fluid, Direction facing,
	    float height, int light, int overlay) {

	AABB box = null;

	float maxY = DELTA_Y * height + 8.2F / 16.0F;

	if (facing == Direction.NORTH) {

	    box = new AABB(8.7 / 16.0, 8.2 / 16, 6.2 / 16.0, 11.3 / 16.0, maxY, 9.8 / 16.0);

	} else if (facing == Direction.EAST) {

	    box = new AABB(6.2 / 16.0, 8.2 / 16, 8.7 / 16.0, 9.8 / 16.0, maxY, 11.3 / 16.0);

	} else if (facing == Direction.SOUTH) {

	    box = new AABB(4.7 / 16.0, 8.2 / 16, 6.2 / 16.0, 7.3 / 16.0, maxY, 9.8 / 16.0);

	} else {

	    box = new AABB(6.2 / 16.0, 8.2 / 16, 4.7 / 16.0, 9.8 / 16.0, maxY, 7.3 / 16.0);

	}

	RenderingUtils.renderFluidBox(stack, minecraft(), builder, box, fluid, light, overlay,
		RenderingUtils.ALL_FACES);
    }

    private static void drawGasOutput(PoseStack stack, VertexConsumer builder, GasStack fluid, Direction facing,
	    float height, int light, int overlay) {

	AABB box = null;

	float maxY = DELTA_Y * height + 8.2F / 16.0F;

	if (facing == Direction.NORTH) {

	    box = new AABB(4.7 / 16.0, 8.2 / 16, 6.2 / 16.0, 7.3 / 16.0, maxY, 9.8 / 16.0);

	} else if (facing == Direction.EAST) {

	    box = new AABB(6.2 / 16.0, 8.2 / 16, 4.7 / 16.0, 9.8 / 16.0, maxY, 7.3 / 16.0);

	} else if (facing == Direction.SOUTH) {

	    box = new AABB(8.7 / 16.0, 8.2 / 16, 6.2 / 16.0, 11.3 / 16.0, maxY, 9.8 / 16.0);
	} else {

	    box = new AABB(6.2 / 16.0, 8.2 / 16, 8.7 / 16.0, 9.8 / 16.0, maxY, 11.3 / 16.0);

	}

	TextureAtlasSprite sprite = VoltaicClientRegister.getSprite(VoltaicClientRegister.TEXTURE_GAS);

	float[] colors = new Color(sprite.getPixelRGBA(0, 10, 10)).colorFloatArr();

	RenderingUtils.renderFilledBox(stack, builder, box, colors[0], colors[1], colors[2], colors[3], sprite.getU0(),
		sprite.getV0(), sprite.getU1(), sprite.getV1(), light, overlay, RenderingUtils.ALL_FACES);
    }

    @Override
    public AABB getRenderBoundingBox(TileNuclearBoiler blockEntity) {
	return super.getRenderBoundingBox(blockEntity).inflate(1);
    }
}
