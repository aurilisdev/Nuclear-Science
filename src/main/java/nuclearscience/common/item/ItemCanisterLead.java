package nuclearscience.common.item;

import java.util.ArrayList;
import java.util.List;

import electrodynamics.common.item.gear.tools.ItemCanister;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import nuclearscience.registers.NuclearScienceItems;
import voltaic.api.radiation.RadiationSystem;
import voltaic.api.radiation.SimpleRadiationSource;
import voltaic.api.radiation.util.RadioactiveObject;
import voltaic.common.reloadlistener.RadioactiveFluidRegister;
import voltaic.prefab.utilities.ItemUtils;

public class ItemCanisterLead extends ItemCanister {

    public static final int RAD_RANGE = 10;

    public static List<Identifier> TAG_NAMES = new ArrayList<>();

    public ItemCanisterLead(Properties oroperties, Holder<CreativeModeTab> creativeTab) {
	super(oroperties, creativeTab);
	// The regular canister now emits radiation if it has radioactive fluids in it
	INVENTORY_TICK_CONSUMERS.add((stack, world, entity, slot) -> {

	    if (ItemUtils.testItems(stack.getItem(), NuclearScienceItems.ITEM_CANISTERLEAD.get()))
		return;

	    // MC 1.21.9+: the item fluid capability is a ResourceHandler<FluidResource>
	    // reached through
	    // ItemAccess.forStack; ItemStack#getCapability no longer infers it, and
	    // forStack throws on an
	    // empty stack, so guard with the ternary (the existing null check tolerates
	    // empty as before)
	    ResourceHandler<FluidResource> cap = stack.isEmpty() ? null
		    : ItemAccess.forStack(stack).getCapability(Capabilities.Fluid.ITEM);

	    if (cap == null)
		return;

	    FluidStack fluidStack = cap.getResource(0).toStack((int) cap.getAmountAsLong(0));

	    if (fluidStack.isEmpty())
		return;

	    RadioactiveObject radiation = RadioactiveFluidRegister.getValue(fluidStack.getFluid());

	    if (radiation.amount() <= 0)
		return;

	    double radiationMultiplier = (double) fluidStack.getAmount()
		    / (double) cap.getCapacityAsLong(0, FluidResource.EMPTY);

	    RadiationSystem.addRadiationSource(world,
		    new SimpleRadiationSource(radiation.amount() * radiationMultiplier, radiation.strength(), RAD_RANGE,
			    true, 0, entity.getOnPos(), false, false));

	});
    }

    @Override
    public void addCreativeModeItems(CreativeModeTab group, List<ItemStack> items) {
	items.add(new ItemStack(this));
    }
}
