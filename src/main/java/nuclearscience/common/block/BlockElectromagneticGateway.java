package nuclearscience.common.block;

import net.minecraft.resources.ResourceLocation;
import nuclearscience.common.tile.accelerator.TileElectromagneticGateway;
import voltaic.common.block.voxelshapes.VoxelShapeProvider;
import voltaic.prefab.block.GenericMachineBlock;

public class BlockElectromagneticGateway extends GenericMachineBlock {

    // 1.21.4: GenericMachineBlock consumes the block id itself, so it now has to be
    // handed in.
    public BlockElectromagneticGateway(ResourceLocation id) {
	super(TileElectromagneticGateway::new, VoxelShapeProvider.DEFAULT, id);
    }
}
