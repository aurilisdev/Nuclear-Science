package nuclearscience.common.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import nuclearscience.common.inventory.container.ContainerChemicalExtractor;
import nuclearscience.common.settings.NuclearConfig;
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
import voltaic.prefab.utilities.RadiationUtils;
import voltaic.registers.VoltaicCapabilities;

public class TileChemicalExtractor extends GenericTile {

    public static final int MAX_TANK_CAPACITY = 5000;

    public TileChemicalExtractor(BlockPos pos, BlockState state) {
	super(NuclearScienceTiles.TILE_CHEMICALEXTRACTOR.get(), pos, state);
	addComponent(new ComponentTickable(this).tickClient(this::tickClient));
	addComponent(new ComponentElectrodynamic(this, false, true)
		.setInputDirections(BlockEntityUtils.MachineDirection.BOTTOM)
		.voltage(VoltaicCapabilities.DEFAULT_VOLTAGE * 2));
	addComponent(new ComponentFluidHandlerMulti(this).setInputTanks(1, MAX_TANK_CAPACITY)
		//
		.setInputDirections(BlockEntityUtils.MachineDirection.TOP, BlockEntityUtils.MachineDirection.FRONT,
			BlockEntityUtils.MachineDirection.RIGHT, BlockEntityUtils.MachineDirection.BACK,
			BlockEntityUtils.MachineDirection.LEFT)
		.setRecipeType(NuclearScienceRecipies.CHEMICAL_EXTRACTOR_TYPE.get()));
	addComponent(new ComponentInventory(this,
		ComponentInventory.InventoryBuilder.newInv().processors(1, 1, 1, 0).bucketInputs(1).upgrades(3))
		//
		.setDirectionsBySlot(0, BlockEntityUtils.MachineDirection.TOP)
		//
		.setDirectionsBySlot(1, BlockEntityUtils.MachineDirection.LEFT, BlockEntityUtils.MachineDirection.RIGHT)
		.validUpgrades(ContainerChemicalExtractor.VALID_UPGRADES).valid(machineValidator()));
	addComponent(new ComponentProcessor(this).canProcess(this::canProcess)
		.process(ComponentProcessor::processFluidItem2ItemRecipe));
	addComponent(new ComponentContainerProvider("chemicalextractor", this)
		.createMenu((id, player) -> new ContainerChemicalExtractor(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));
    }

    private boolean canProcess(ComponentProcessor processor, Level level, int procNumber) {
	processor.consumeBucket();

	RadiationUtils.handleRadioactiveItems(level, this,
		(ComponentInventory) requireComponent(IComponentType.Inventory),
		NuclearConfig.getInstance().CHEMICAL_EXTRACTOR_RADIATION_RADIUS.get(), true, 30, true, false);
	RadiationUtils.handleRadioactiveFluids(level, this,
		(ComponentFluidHandlerMulti) requireComponent(IComponentType.FluidHandler),
		NuclearConfig.getInstance().CHEMICAL_EXTRACTOR_RADIATION_RADIUS.get(), true, 30, true, false);

	return processor.canProcessFluidItem2ItemRecipe(level, procNumber,
		NuclearScienceRecipies.CHEMICAL_EXTRACTOR_TYPE.get());
    }

    private void tickClient(Level level, ComponentTickable tickable) {
	if (this.<ComponentProcessor>requireComponent(IComponentType.Processor).isActive(0)
		&& level.getRandom().nextDouble() < 0.15) {
	    level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + level.getRandom().nextDouble(),
		    worldPosition.getY() + level.getRandom().nextDouble() * 0.8 + 0.5,
		    worldPosition.getZ() + level.getRandom().nextDouble(), 0.0D, 0.0D, 0.0D);
	}
    }

    @Override
    public int getComparatorSignal(Level level) {
	return this.<ComponentProcessor>requireComponent(IComponentType.Processor).isActive(0) ? 15 : 0;
    }
}
