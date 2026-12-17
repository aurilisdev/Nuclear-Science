package nuclearscience.common.block;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import nuclearscience.common.tile.reactor.fusion.TilePlasma;
import nuclearscience.registers.NuclearScienceDamageTypes;
import voltaic.prefab.block.GenericEntityBlock;

public class BlockPlasma extends GenericEntityBlock {

    public BlockPlasma(Identifier id) {
	// MC 1.21.9 removed Properties#noCollission(); the copied NETHER_PORTAL properties are
	// already non-colliding, so the block stays pass-through as before.
	super(Properties.ofFullCopy(Blocks.NETHER_PORTAL).randomTicks().strength(-1.0F)
		.sound(SoundType.GLASS).setId(ResourceKey.create(Registries.BLOCK, id)));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
	return new TilePlasma(pos, state);
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter world, BlockPos pos) {
	return 11;
    }

    @Override
    public void entityInside(BlockState state, Level worldIn, BlockPos pos, Entity entityIn,
	    InsideBlockEffectApplier effectApplier, boolean intersects) {
	entityIn.hurt(entityIn.damageSources().source(NuclearScienceDamageTypes.PLASMA), 99999);
    }

    @Override
    public VoxelShape getVisualShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext context) {
	return Shapes.empty();
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentBlockState, Direction side) {
	return adjacentBlockState.is(this) || super.skipRendering(state, adjacentBlockState, side);
    }

    // 1.21.5: Block#onRemove was removed; the state.getBlock() !=
    // newState.getBlock() guard this
    // override existed for is now applied by LevelChunk#setBlockState before it
    // calls
    // affectNeighborsAfterRemoval, and the super implementation is an empty hook,
    // so there is
    // nothing left to override here.

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
	throw new UnsupportedOperationException("Need to implement CODEC");
    }
}
