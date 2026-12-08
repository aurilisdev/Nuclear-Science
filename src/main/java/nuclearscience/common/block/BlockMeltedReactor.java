package nuclearscience.common.block;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import nuclearscience.common.tile.reactor.fission.TileMeltedReactor;
import voltaic.prefab.block.GenericEntityBlockWaterloggable;

public class BlockMeltedReactor extends GenericEntityBlockWaterloggable {

    public BlockMeltedReactor(ResourceLocation id) {
	super(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(250.0f, 999.0f).sound(SoundType.METAL)
		.requiresCorrectToolForDrops().noOcclusion().setId(ResourceKey.create(Registries.BLOCK, id)));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
	return new TileMeltedReactor(pos, state);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
	throw new UnsupportedOperationException("Need to implement CODEC");
    }
}
