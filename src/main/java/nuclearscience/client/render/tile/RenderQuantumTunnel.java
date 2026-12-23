package nuclearscience.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import nuclearscience.common.tile.TileQuantumTunnel;
import voltaic.client.render.AbstractTileRenderer;
import voltaic.client.render.GeometryBufferSource;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.RenderingUtils;

public class RenderQuantumTunnel extends AbstractTileRenderer<TileQuantumTunnel> {

    public RenderQuantumTunnel(BlockEntityRendererProvider.Context context) {
	super(context);
    }

    @Override
    public void render(TileQuantumTunnel tileEntityIn, float partialTicks, PoseStack matrixStackIn,
	    GeometryBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn, Vec3 cameraPos) {
	LocalPlayer player = Minecraft.getInstance().player;
	Level level = tileEntityIn.getLevel();
	if (player == null || level == null)
	    return;

	matrixStackIn.pushPose();
	matrixStackIn.translate(0.5, 0.5, 0.5);
	float scale = (float) Math.abs(Math.sin(
		(tileEntityIn.<ComponentTickable>requireComponent(IComponentType.Tickable).getTicks() + partialTicks)
			/ 40.0))
		* 0.001f + 0.001f;
	matrixStackIn.scale(scale, scale, scale);
	float distance = (float) Math.sqrt(1 + player.distanceToSqr(tileEntityIn.getBlockPos().getX() + 0.5,
		tileEntityIn.getBlockPos().getY() + 0.5, tileEntityIn.getBlockPos().getZ() + 0.5));
	// MC 26.1 removed LevelData#getDayTime(); the mod-24000 gameTime is the same
	// day time
	// (same substitution as Electrodynamics' solar panels).
	RenderingUtils.renderStar(matrixStackIn, bufferIn, (level.getLevelData().getGameTime() % 24000L) + partialTicks,
		(int) (250 / distance), level.getRandom().nextFloat() * 0.2f + 0.1f, 0, 0, 1f, false);
	RenderingUtils.renderStar(matrixStackIn, bufferIn,
		(level.getLevelData().getGameTime() % 24000L) + 20f + partialTicks, (int) (250 / distance),
		level.getRandom().nextFloat() * 0.1f + 0.3f, 0, 0, 0.6f, false);
	RenderingUtils.renderStar(matrixStackIn, bufferIn,
		(level.getLevelData().getGameTime() % 24000L) + 40f + partialTicks, (int) (250 / distance),
		level.getRandom().nextFloat() * 0.3f + 0.5f, 0, 0, 0.2f, false);
	matrixStackIn.popPose();
    }

}
