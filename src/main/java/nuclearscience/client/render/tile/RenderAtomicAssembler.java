package nuclearscience.client.render.tile;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import nuclearscience.common.tile.TileAtomicAssembler;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.utilities.math.MathUtils;

public class RenderAtomicAssembler extends AbstractTileRenderer<TileAtomicAssembler> {

    public RenderAtomicAssembler(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileAtomicAssembler tile, float partialTicks, PoseStack poseStack, GeometryBufferSource bufferIn,
	    int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	ComponentInventory inv = tile.requireComponent(IComponentType.Inventory);
	ItemStack stack = inv.getItem(6);
	if (!stack.isEmpty()) {
	    poseStack.pushPose();
	    poseStack.translate(0.5, 1 / 16.0 + (stack.getItem() instanceof BlockItem ? 0.48 : 0.39), 0.5);
	    poseStack.scale(0.35f, 0.35f, 0.35f);
	    if (!(stack.getItem() instanceof BlockItem)) {
		poseStack.mulPose(new Matrix4f().set(MathUtils.rotVectorQuaternionDeg(90, MathUtils.XN)));
		// matrixStackIn.mulPose(new Matrix4f().set(Vector3f.XN.rotationDegrees(90)));
	    } else {
		poseStack.scale(0.3f, 0.3f, 0.3f);
		poseStack.translate(0, -0.5, 0);
	    }
	    // MC 1.21.9+ deleted ItemRenderer#renderStatic; the inherited
	    // AbstractTileRenderer#renderItem
	    // resolves the stack into an immutable render state and submits it through the
	    // recorded source
	    renderItem(stack, ItemDisplayContext.NONE, combinedLightIn, combinedOverlayIn, poseStack, bufferIn,
		    tile.getLevel(), 0);
	    poseStack.popPose();
	}
    }

}
