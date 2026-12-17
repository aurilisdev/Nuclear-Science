package nuclearscience.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import voltaic.api.radiation.RadiationSystem;
import voltaic.api.radiation.util.IRadiationRecipient;
import voltaic.registers.VoltaicCapabilities;

public class BlockRadioactiveAir extends AirBlock {

    public BlockRadioactiveAir(Identifier id) {
	// MC 1.21.9 removed Properties#noCollission(); this extends AirBlock and copies
	// Blocks.AIR, so it is already non-colliding.
	super(Properties.ofFullCopy(Blocks.AIR).air().randomTicks()
		.setId(ResourceKey.create(Registries.BLOCK, id)));
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos,
	    boolean movedByPiston) {
	super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
	RadiationSystem.removeRadiationSource(level, pos, true);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
	    InsideBlockEffectApplier applier, boolean blockOverlap) {
	if (level.getLevelData().getGameTime() % 10 == 0 && !level.isClientSide()
		&& entity instanceof LivingEntity living) {
	    IRadiationRecipient cap = living.getCapability(VoltaicCapabilities.CAPABILITY_RADIATIONRECIPIENT);
	    if (cap == null)
		return;

	    cap.recieveRadiation(living, 20, 1);
	}
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
	super.randomTick(state, level, pos, random);
	if (random.nextFloat() < 0.01F) {
	    level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
	}
    }

}