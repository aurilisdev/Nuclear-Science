package nuclearscience.common.tile.reactor.moltensalt;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import nuclearscience.common.inventory.container.ContainerMSRFuelPreProcessor;
import nuclearscience.registers.NuclearScienceRecipies;
import nuclearscience.registers.NuclearScienceTiles;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.tile.components.type.ComponentFluidHandlerMulti;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentProcessor;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.BlockEntityUtils;
import voltaic.registers.VoltaicCapabilities;

public class TileMSRFuelPreProcessor extends GenericTile {
    public static final int MAX_TANK_CAPACITY = 5000;
    public long clientTicks = 0;

    public TileMSRFuelPreProcessor(BlockPos pos, BlockState state) {
	super(NuclearScienceTiles.TILE_MSRFUELPREPROCESSOR.get(), pos, state);
	addComponent(new ComponentTickable(this).tickClient(this::tickClient));
	addComponent(new ComponentElectrodynamic(this, false, true)
		.setInputDirections(BlockEntityUtils.MachineDirection.BACK)
		.voltage(VoltaicCapabilities.DEFAULT_VOLTAGE * 2));
	addComponent(new ComponentFluidHandlerMulti(this)
		.setTanks(1, 1, new int[] { MAX_TANK_CAPACITY }, new int[] { MAX_TANK_CAPACITY })
		.setInputDirections(BlockEntityUtils.MachineDirection.BOTTOM)
		.setRecipeType(NuclearScienceRecipies.MSR_FUEL_PREPROCESSOR_TYPE.get()));
	addComponent(new ComponentInventory(this,
		ComponentInventory.InventoryBuilder.newInv().processors(1, 3, 1, 0).bucketInputs(1).upgrades(3))
		.setSlotsByDirection(BlockEntityUtils.MachineDirection.TOP, 0)
		.setSlotsByDirection(BlockEntityUtils.MachineDirection.RIGHT, 1)
		.setDirectionsBySlot(2, BlockEntityUtils.MachineDirection.FRONT)
		.setDirectionsBySlot(3, BlockEntityUtils.MachineDirection.LEFT)
		.validUpgrades(ContainerMSRFuelPreProcessor.VALID_UPGRADES).valid(machineValidator()));
	addComponent(new ComponentProcessor(this)
		.canProcess((component, level, procNumber) -> component.consumeBucket().canProcessFluidItem2ItemRecipe(
			level, procNumber, NuclearScienceRecipies.MSR_FUEL_PREPROCESSOR_TYPE.get()))
		.process(ComponentProcessor::processFluidItem2ItemRecipe));
	addComponent(new ComponentContainerProvider("msrfuelpreprocessor", this)
		.createMenu((id, player) -> new ContainerMSRFuelPreProcessor(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));

    }

    protected void tickClient(Level level, ComponentTickable tickable) {
	boolean running = this.<ComponentProcessor>requireComponent(IComponentType.Processor).isActive(0);
	if (running) {
	    if (level.getRandom().nextDouble() < 0.15) {
		level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + level.getRandom().nextDouble(),
			worldPosition.getY() + level.getRandom().nextDouble() * 0.4 + 0.5,
			worldPosition.getZ() + level.getRandom().nextDouble(), 0.0D, 0.0D, 0.0D);
	    }
	    clientTicks++;
	}
    }

    @Override
    public int getComparatorSignal(Level level) {
	return this.<ComponentProcessor>requireComponent(IComponentType.Processor).isActive(0) ? 15 : 0;
    }
}
