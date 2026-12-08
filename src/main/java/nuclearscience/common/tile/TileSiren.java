package nuclearscience.common.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import nuclearscience.registers.NuclearScienceSounds;
import nuclearscience.registers.NuclearScienceTiles;
import voltaic.api.sound.SoundAPI;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.type.ComponentTickable;

public class TileSiren extends GenericTile {

    public TileSiren(BlockPos worldPos, BlockState blockState) {
	super(NuclearScienceTiles.TILE_SIREN.get(), worldPos, blockState);
	addComponent(new ComponentTickable(this).tickClient(this::tickClient));
    }

    public void tickClient(Level level, ComponentTickable tick) {
	if (tick.getTicks() % 30 == 0) {
	    if (isPoweredByRedstone()) {
		int volume = 2;
		for (Direction dir : Direction.values()) {
		    /*
		     * 1.21.4: Direction.getNormal() was renamed to getUnitVec3i(); same underlying
		     * field.
		     */
		    if (level.getBlockEntity(worldPosition.offset(dir.getUnitVec3i())) instanceof TileSiren) {
			volume += 2;
		    }
		}
		SoundAPI.playSound(NuclearScienceSounds.SOUND_SIREN.get(), SoundSource.BLOCKS, volume, 1,
			worldPosition);
	    }
	}
    }

    @Override
    public InteractionResult useWithoutItem(Level level, Player player, BlockHitResult hit) {
	return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useWithItem(Level level, ItemStack used, Player player, InteractionHand hand,
	    BlockHitResult hit) {
	return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

}
