package nuclearscience.common.tile.reactor.moltensalt;

import java.util.Set;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import nuclearscience.common.block.connect.BlockMoltenSaltPipe;
import nuclearscience.common.block.subtype.SubtypeMoltenSaltPipe;
import nuclearscience.common.network.MoltenSaltNetwork;
import nuclearscience.registers.NuclearScienceTiles;
import voltaic.prefab.tile.types.GenericRefreshingConnectTile;

public class TileMoltenSaltPipe
	extends GenericRefreshingConnectTile<SubtypeMoltenSaltPipe, TileMoltenSaltPipe, MoltenSaltNetwork> {

    private @Nullable SubtypeMoltenSaltPipe pipe = null;

    public TileMoltenSaltPipe(BlockPos pos, BlockState state) {
	super(NuclearScienceTiles.TILE_MOLTENSALTPIPE.get(), pos, state);
    }

    @Override
    public SubtypeMoltenSaltPipe getCableType() {
	SubtypeMoltenSaltPipe pipe = this.pipe;
	if (pipe == null) {
	    pipe = this.pipe = ((BlockMoltenSaltPipe) getBlockState().getBlock()).pipe;
	}
	return pipe;
    }

    @Override
    public double getMaxTransfer() {
	return 0;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
	super.saveAdditional(output);
	output.putInt("ord", getCableType().ordinal());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
	super.loadAdditional(input);
	pipe = SubtypeMoltenSaltPipe.values()[input.getIntOr("ord", 0)];
    }

    @Override
    public MoltenSaltNetwork createNetworkFromConductors(Set<TileMoltenSaltPipe> set) {
	return new MoltenSaltNetwork(set);
    }

    @Override
    public MoltenSaltNetwork createNetworkFromNetworks(Set<MoltenSaltNetwork> set) {
	return new MoltenSaltNetwork(set);
    }

    @Override
    public void destroyViolently() {

    }
}
