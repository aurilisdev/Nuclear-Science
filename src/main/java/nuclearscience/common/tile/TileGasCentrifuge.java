package nuclearscience.common.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import nuclearscience.common.inventory.container.ContainerGasCentrifuge;
import nuclearscience.common.settings.NuclearConfig;
import nuclearscience.common.tags.NuclearScienceTags;
import nuclearscience.registers.NuclearScienceItems;
import nuclearscience.registers.NuclearScienceSounds;
import nuclearscience.registers.NuclearScienceTiles;
import voltaic.api.gas.GasAction;
import voltaic.api.gas.GasTank;
import voltaic.prefab.properties.types.PropertyTypes;
import voltaic.prefab.properties.variant.SingleProperty;
import voltaic.prefab.sound.ITickableSound;
import voltaic.prefab.sound.SoundBarrierMethods;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.tile.components.type.ComponentGasHandlerMulti;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentProcessor;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.BlockEntityUtils;
import voltaic.prefab.utilities.RadiationUtils;
import voltaic.registers.VoltaicCapabilities;
import voltaic.registers.VoltaicGases;

public class TileGasCentrifuge extends GenericTile implements ITickableSound {

    public static final int TANKCAPACITY = 5000;
    public static final double REQUIRED = 2500;
    public static final double PERCENT_U235 = 0.172;
    public static final int MAX_TEMPERATURE = 350;
    public static final double WASTE_MULTIPLIER = 0.1;
    public SingleProperty<Integer> spinSpeed = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.INTEGER, "spinSpeed", 0));
    public SingleProperty<Double> stored235 = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.DOUBLE, "stored235", 0.0));
    public SingleProperty<Double> stored238 = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.DOUBLE, "stored238", 0.0));
    public SingleProperty<Double> storedWaste = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.DOUBLE, "storedWaste", 0.0));
    public SingleProperty<Boolean> isRunning = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "isRunning", false));

    private boolean isSoundPlaying = false;

    public TileGasCentrifuge(BlockPos pos, BlockState state) {
	super(NuclearScienceTiles.TILE_GASCENTRIFUGE.get(), pos, state);
	addComponent(new ComponentTickable(this).tickClient(this::tickClient));

	addComponent(
		new ComponentGasHandlerMulti(this).setInputTanks(1, arr(TANKCAPACITY), arr(MAX_TEMPERATURE), arr(1))
			.setInputGasTags(NuclearScienceTags.Gases.URANIUM_HEXAFLUORIDE)
			.setInputDirections(BlockEntityUtils.MachineDirection.BACK));
	addComponent(new ComponentElectrodynamic(this, false, true).voltage(VoltaicCapabilities.DEFAULT_VOLTAGE * 2)
		.setInputDirections(BlockEntityUtils.MachineDirection.BOTTOM)
		.maxJoules(NuclearConfig.getInstance().GASCENTRIFUGE_USAGE_PER_TICK.get() * 10));
	addComponent(new ComponentInventory(this, ComponentInventory.InventoryBuilder.newInv().outputs(3).upgrades(3))
		.setSlotsByDirection(BlockEntityUtils.MachineDirection.TOP, 0, 1, 2)
		.setSlotsByDirection(BlockEntityUtils.MachineDirection.RIGHT, 0, 1, 2)
		.setSlotsByDirection(BlockEntityUtils.MachineDirection.LEFT, 0, 1, 2)
		//
		.setSlotsByDirection(BlockEntityUtils.MachineDirection.FRONT, 0, 1, 2)
		.validUpgrades(ContainerGasCentrifuge.VALID_UPGRADES).valid(machineValidator()));
	addComponent(
		new ComponentProcessor(this).usage(NuclearConfig.getInstance().GASCENTRIFUGE_USAGE_PER_TICK.get(), 0)
			.requiredTicks(NuclearConfig.getInstance().GASCENTRIFUGE_REQUIRED_TICKS_PER_PROCESSING.get(), 0)
			.canProcess(this::canProcess).process(this::process));
	addComponent(new ComponentContainerProvider("gascentrifuge", this)
		.createMenu((id, player) -> new ContainerGasCentrifuge(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));
    }

    public boolean canProcess(ComponentProcessor processor, Level level, int procNumber) {
	ComponentElectrodynamic electro = requireComponent(IComponentType.Electrodynamic);
	ComponentInventory inv = requireComponent(IComponentType.Inventory);
	ComponentGasHandlerMulti gasHandler = requireComponent(IComponentType.GasHandler);

	RadiationUtils.handleRadioactiveGases(level, this, gasHandler,
		NuclearConfig.getInstance().GAS_CENTRIFUGE_RADIATION_RADIUS.get(), true, 30, true, false);
	RadiationUtils.handleRadioactiveItems(level, this, inv,
		NuclearConfig.getInstance().GAS_CENTRIFUGE_RADIATION_RADIUS.get(), true, 30, true, false);

	boolean hasGas = gasHandler.getInputTanks()[0].getGasAmount() >= REQUIRED / 60.0;
	boolean val = electro.getJoulesStored() >= processor.getUsage(0) && hasGas
		&& inv.getItem(0).getCount() < inv.getItem(0).getMaxStackSize()
		&& inv.getItem(1).getCount() < inv.getItem(1).getMaxStackSize()
		&& inv.getItem(2).getCount() < inv.getItem(2).getMaxStackSize();
	if (!val && spinSpeed.getValue() > 0) {
	    spinSpeed.setValue(0);
	}

	isRunning.setValue(val);

	return val;
    }

    public void process(ComponentProcessor processor, Level level, int procNumber) {
	ComponentInventory inv = requireComponent(IComponentType.Inventory);
	ComponentGasHandlerMulti multi = requireComponent(IComponentType.GasHandler);
	spinSpeed.setValue(processor.operatingSpeed.getValue().intValue());
	int processed = (int) (REQUIRED / 60.0);
	GasTank tank = multi.getInputTanks()[0];

	/*
	 * 1.21.4: Registry.getTag(TagKey) is gone;
	 * HolderLookup.RegistryLookup#get(TagKey) supplies the HolderSet directly
	 * instead of an Optional<Tag>.
	 */
	boolean isUraniumHexafluoride = VoltaicGases.GAS_REGISTRY.get(NuclearScienceTags.Gases.URANIUM_HEXAFLUORIDE)
		.map(holders -> holders.contains(tank.getGas().getGasHolder())).orElse(false);

	if (isUraniumHexafluoride && tank.getGasAmount() >= processed) {
	    tank.drain(processed, GasAction.EXECUTE);
	}

	stored235.setValue(stored235.getValue() + processed * PERCENT_U235);
	stored238.setValue(stored238.getValue() + processed * (1 - PERCENT_U235 - WASTE_MULTIPLIER));
	storedWaste.setValue(stored235.getValue() + processed * WASTE_MULTIPLIER);
	if (stored235.getValue() > REQUIRED) {
	    ItemStack stack = inv.getItem(0);
	    if (!stack.isEmpty()) {
		stack.setCount(stack.getCount() + 1);
	    } else {
		inv.setItem(0, new ItemStack(NuclearScienceItems.ITEM_URANIUM235.get()));
	    }
	    stored235.setValue(stored235.getValue() - REQUIRED);
	}
	if (stored238.getValue() > REQUIRED) {
	    ItemStack stack = inv.getItem(1);
	    if (!stack.isEmpty()) {
		stack.setCount(stack.getCount() + 1);
	    } else {
		inv.setItem(1, new ItemStack(NuclearScienceItems.ITEM_URANIUM238.get()));
	    }
	    stored238.setValue(stored238.getValue() - REQUIRED);
	}
	if (storedWaste.getValue() > REQUIRED) {
	    ItemStack stack = inv.getItem(2);
	    if (!stack.isEmpty()) {
		stack.grow(1);
	    } else {
		inv.setItem(2, new ItemStack(NuclearScienceItems.ITEM_FISSILEDUST.get(), 1));
	    }
	    storedWaste.setValue(storedWaste.getValue() - REQUIRED);
	}
    }

    protected void tickClient(Level level, ComponentTickable tickable) {
	if (!isSoundPlaying && shouldPlaySound()) {
	    isSoundPlaying = true;
	    SoundBarrierMethods.playTileSound(NuclearScienceSounds.SOUND_GASCENTRIFUGE.get(), this, true);
	}
    }

    @Override
    public void setNotPlaying() {
	isSoundPlaying = false;
    }

    @Override
    public boolean shouldPlaySound() {
	return spinSpeed.getValue() > 0;
    }

    @Override
    public int getComparatorSignal(Level level) {
	return isRunning.getValue() ? 15 : 0;
    }
}
