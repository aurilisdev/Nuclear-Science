package nuclearscience.registers;

import electrodynamics.common.item.gear.tools.ItemCanister;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import nuclearscience.NuclearScience;
import voltaic.api.fluid.RestrictedFluidHandlerItemStack;
import voltaic.prefab.tile.GenericTile;
import voltaic.registers.VoltaicCapabilities;

@EventBusSubscriber(modid = NuclearScience.ID)
public class NuclearScienceCapabilities {

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {

	NuclearScienceTiles.BLOCK_ENTITY_TYPES.getEntries().forEach(entry -> {
	    BlockEntityType<? extends GenericTile> type = (BlockEntityType<? extends GenericTile>) entry.get();
	    if (type == null) {
		throw new IllegalStateException("Missing block entity type: " + entry.getId());
	    }
	    event.registerBlockEntity(VoltaicCapabilities.CAPABILITY_ELECTRODYNAMIC_BLOCK,
		    type, GenericTile::getElectrodynamicCapability);
	    event.registerBlockEntity(Capabilities.Fluid.BLOCK,
		    type, GenericTile::getFluidHandlerCapability);
	    event.registerBlockEntity(VoltaicCapabilities.CAPABILITY_GASHANDLER_BLOCK,
		    type, GenericTile::getGasHandlerCapability);
	    event.registerBlockEntity(Capabilities.Item.BLOCK,
		    type, GenericTile::getItemHandlerCapability);
	});

	event.registerItem(Capabilities.Fluid.ITEM,
		(itemStack, context) -> new RestrictedFluidHandlerItemStack.SwapEmpty(itemStack, itemStack,
			ItemCanister.MAX_FLUID_CAPACITY),
		NuclearScienceItems.ITEM_CANISTERLEAD.get());

    }

}
