package nuclearscience.common.tile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import nuclearscience.api.quantumtunnel.FrequencyConnectionManager;
import nuclearscience.api.quantumtunnel.TunnelFrequency;
import nuclearscience.api.quantumtunnel.TunnelFrequencyBuffer;
import nuclearscience.api.quantumtunnel.TunnelFrequencyManager;
import nuclearscience.common.inventory.container.ContainerQuantumTunnel;
import nuclearscience.prefab.NuclearPropertyTypes;
import nuclearscience.registers.NuclearScienceTiles;
import voltaic.api.electricity.ICapabilityElectrodynamic;
import voltaic.api.gas.GasAction;
import voltaic.api.gas.GasStack;
import voltaic.api.gas.IGasHandler;
import voltaic.prefab.properties.types.PropertyTypes;
import voltaic.prefab.properties.variant.SingleProperty;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.BlockEntityUtils;
// ...existing code...
import voltaic.prefab.utilities.object.TransferPack;
import voltaic.registers.VoltaicCapabilities;

public class TileQuantumTunnel extends GenericTile {

    // DUNSWE

    public static final int DOWN_MASK = 0b00000000000000000000000000001111;
    public static final int UP_MASK = 0b00000000000000000000000011110000;
    public static final int NORTH_MASK = 0b00000000000000000000111100000000;
    public static final int SOUTH_MASK = 0b00000000000000001111000000000000;
    public static final int WEST_MASK = 0b00000000000011110000000000000000;
    public static final int EAST_MASK = 0b00000000111100000000000000000000;

    public SingleProperty<TunnelFrequency> frequency = property(new SingleProperty<>(getPropertyManager(),
	    NuclearPropertyTypes.TUNNEL_FREQUENCY, "frequency", TunnelFrequency.NO_FREQUENCY)).setUpdateServer();
    public SingleProperty<Integer> inputDirections = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.INTEGER, "inputdirections", 0))
	    .onChange((prop, val) -> {
		Level level = this.level;
		if (level == null)
		    return;

		if (level.isClientSide()) {
		    level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 8); //
		} else {
		    refreshCapabilities();
		}
	    }).setUpdateServer();
    public SingleProperty<Integer> outputDirections = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.INTEGER, "outputdirections", 0))
	    .onChange((prop, val) -> {
		Level level = this.level;
		if (level == null)
		    return;

		if (level.isClientSide()) {
		    level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 8); //
		} else {
		    refreshCapabilities();
		}
	    }).setUpdateServer();

    // cached output removed; we will directly query the level for block entities
    // when needed

    private ItemHandler[] itemHandlers = new ItemHandler[6];
    private FluidHandler[] fluidHandlers = new FluidHandler[6];
    private GasHandler[] gasHandlers = new GasHandler[6];
    private ElectrodynamicHandler[] electrodynamicHandlers = new ElectrodynamicHandler[6];
    private FEHandler[] feHandlers = new FEHandler[6];

    public HashMap<UUID, HashSet<TunnelFrequency>> clientFrequencies = new HashMap<>();
    public TunnelFrequencyBuffer clientBuffer = TunnelFrequencyBuffer.EMPTY;

    public TileQuantumTunnel(BlockPos pos, BlockState state) {
	super(NuclearScienceTiles.TILE_QUANTUMCAPACITOR.get(), pos, state);
	addComponent(new ComponentTickable(this).tickServer(this::tickServer));
	addComponent(new ComponentInventory(this));
	addComponent(new ComponentContainerProvider("quantumcapacitor", this)
		.createMenu((id, player) -> new ContainerQuantumTunnel(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));

    }

    public void tickServer(Level level, ComponentTickable tickable) {
	if (!TunnelFrequencyManager.doesFrequencyExist(frequency.getValue())) {
	    frequency.setValue(TunnelFrequency.NO_FREQUENCY);
	}

	// No caching: directly operate on the neighboring block entities when
	// processing outputs

	if (frequency.getValue().equals(TunnelFrequency.NO_FREQUENCY)
		|| frequency.getValue().equals(TunnelFrequency.NO_FREQUENCY))
	    return;

	for (Direction direction : readOutputDirections()) {

	    Direction relative = BlockEntityUtils.getRelativeSide(getFacing(), direction);

	    BlockPos targetPos = worldPosition.relative(relative);
	    BlockEntity tile = level.getBlockEntity(targetPos);

	    if (tile == null)
		return;

	    ResourceHandler<ItemResource> itemCap = level.getCapability(Capabilities.Item.BLOCK, tile.getBlockPos(),
		    tile.getBlockState(), tile, relative.getOpposite());

	    if (itemCap != null) {
		ItemStack bufferedItem = FrequencyConnectionManager.getBufferedItem(frequency.getValue()).copy();
		ItemStack formerBufferedItem = bufferedItem.copy();

		if (!bufferedItem.isEmpty()) {
		    // MC 1.21.9+: the block item capability is a ResourceHandler<ItemResource>;
		    // insert runs in
		    // a committed root transaction and reports how much was taken, so the leftover
		    // is shrunk
		    // off the local stack as it moves across slots
		    ItemResource resource = ItemResource.of(bufferedItem);
		    for (int i = 0; i < itemCap.size(); i++) {
			int inserted;
			try (Transaction transaction = Transaction.openRoot()) {
			    inserted = itemCap.insert(i, resource, bufferedItem.getCount(), transaction);
			    transaction.commit();
			}
			bufferedItem.shrink(inserted);

			if (bufferedItem.isEmpty()) {
			    break;
			}

		    }
		    int delta = formerBufferedItem.getCount() - bufferedItem.getCount();
		    if (delta > 0) {
			formerBufferedItem.setCount(delta);
			FrequencyConnectionManager.extractItem(frequency.getValue(), formerBufferedItem, false);
		    }
		}
	    }

	    ResourceHandler<FluidResource> fluidCap = level.getCapability(Capabilities.Fluid.BLOCK, tile.getBlockPos(),
		    tile.getBlockState(), tile, relative.getOpposite());

	    if (fluidCap != null) {
		FluidStack bufferedFluid = FrequencyConnectionManager.getBufferedFluid(frequency.getValue()).copy();

		if (!bufferedFluid.isEmpty()) {
		    // MC 1.21.9+: the block fluid capability is a ResourceHandler<FluidResource>;
		    // fill runs in a
		    // committed root transaction and reports how much was accepted
		    FluidResource resource = FluidResource.of(bufferedFluid);
		    int taken;
		    try (Transaction transaction = Transaction.openRoot()) {
			taken = fluidCap.insert(resource, bufferedFluid.getAmount(), transaction);
			transaction.commit();
		    }
		    if (taken > 0) {
			bufferedFluid.setAmount(taken);
			FrequencyConnectionManager.extractFluid(frequency.getValue(), bufferedFluid, true);
		    }
		}
	    }

	    IGasHandler gasCap = level.getCapability(VoltaicCapabilities.CAPABILITY_GASHANDLER_BLOCK,
		    tile.getBlockPos(), tile.getBlockState(), tile, relative.getOpposite());

	    if (gasCap != null) {
		GasStack bufferedGas = FrequencyConnectionManager.getBufferedGas(frequency.getValue()).copy();

		if (!bufferedGas.isEmpty()) {
		    int taken = gasCap.fill(bufferedGas, GasAction.EXECUTE);
		    if (taken > 0) {
			bufferedGas.setAmount(taken);
			FrequencyConnectionManager.extractGas(frequency.getValue(), bufferedGas, GasAction.EXECUTE);
		    }
		}
	    }

	    ICapabilityElectrodynamic electroCap = level.getCapability(
		    VoltaicCapabilities.CAPABILITY_ELECTRODYNAMIC_BLOCK, tile.getBlockPos(), tile.getBlockState(), tile,
		    relative.getOpposite());

	    if (electroCap != null && electroCap.isEnergyReceiver()) {
		TransferPack bufferedEnergy = FrequencyConnectionManager.getBufferedEnergy(frequency.getValue());
		if (bufferedEnergy.getJoules() > 0) {
		    TransferPack taken = electroCap.receivePower(bufferedEnergy, false);
		    if (taken.getJoules() > 0) {
			FrequencyConnectionManager.extractEnergy(frequency.getValue(), taken, false);
		    }
		}
	    }

	    // MC 1.21.9+: the energy capability is now Capabilities.Energy.BLOCK returning
	    // an EnergyHandler;
	    // there is no canReceive probe, so a committed insert reports what was actually
	    // accepted
	    EnergyHandler feCap = level.getCapability(Capabilities.Energy.BLOCK, tile.getBlockPos(),
		    tile.getBlockState(), tile, relative.getOpposite());

	    if (feCap != null) {
		TransferPack bufferedEnergy = FrequencyConnectionManager.getBufferedEnergy(frequency.getValue());
		if (bufferedEnergy.getJoules() > 0
			&& bufferedEnergy.getVoltage() == VoltaicCapabilities.DEFAULT_VOLTAGE) {
		    int amount = (int) Math.min(Integer.MAX_VALUE, bufferedEnergy.getJoules());
		    int taken;
		    try (Transaction transaction = Transaction.openRoot()) {
			taken = feCap.insert(amount, transaction);
			transaction.commit();
		    }
		    if (taken > 0) {
			FrequencyConnectionManager.extractEnergy(frequency.getValue(),
				TransferPack.joulesVoltage(taken, VoltaicCapabilities.DEFAULT_VOLTAGE), false);
		    }
		}
	    }

	}

    }

    @Nullable
    public EnergyHandler getFECapability(@Nullable Direction side) {
	if (side == null || frequency.getValue().equals(TunnelFrequency.NO_FREQUENCY))
	    return null;
	return feHandlers[side.ordinal()];
    }

    @Override
    @Nullable
    public ResourceHandler<ItemResource> getItemHandlerCapability(@Nullable Direction side) {
	if (side == null || frequency.getValue().equals(TunnelFrequency.NO_FREQUENCY))
	    return null;
	return itemHandlers[side.ordinal()];
    }

    @Override
    @Nullable
    public ResourceHandler<FluidResource> getFluidHandlerCapability(@Nullable Direction side) {
	if (side == null || frequency.getValue().equals(TunnelFrequency.NO_FREQUENCY))
	    return null;
	return fluidHandlers[side.ordinal()];
    }

    @Override
    @Nullable
    public ICapabilityElectrodynamic getElectrodynamicCapability(@Nullable Direction side) {
	if (side == null || frequency.getValue().equals(TunnelFrequency.NO_FREQUENCY))
	    return null;
	return electrodynamicHandlers[side.ordinal()];
    }

    @Override
    @Nullable
    public IGasHandler getGasHandlerCapability(@Nullable Direction side) {
	if (side == null || frequency.getValue().equals(TunnelFrequency.NO_FREQUENCY))
	    return null;
	return gasHandlers[side.ordinal()];
    }

    @Override
    public void onLoad() {
	refreshCapabilities();
	super.onLoad();
    }

    private void refreshCapabilities() {
	itemHandlers = new ItemHandler[6];
	fluidHandlers = new FluidHandler[6];
	gasHandlers = new GasHandler[6];
	electrodynamicHandlers = new ElectrodynamicHandler[6];
	feHandlers = new FEHandler[6];

	for (Direction dir : readInputDirections()) {
	    int index = BlockEntityUtils.getRelativeSide(getFacing(), dir).ordinal();
	    itemHandlers[index] = new ItemHandler(true);
	    fluidHandlers[index] = new FluidHandler(true);
	    gasHandlers[index] = new GasHandler(true);
	    electrodynamicHandlers[index] = new ElectrodynamicHandler(true);
	    feHandlers[index] = new FEHandler(true);
	}

	for (Direction dir : readOutputDirections()) {
	    int index = BlockEntityUtils.getRelativeSide(getFacing(), dir).ordinal();
	    itemHandlers[index] = new ItemHandler(false);
	    fluidHandlers[index] = new FluidHandler(false);
	    gasHandlers[index] = new GasHandler(false);
	    electrodynamicHandlers[index] = new ElectrodynamicHandler(false);
	    feHandlers[index] = new FEHandler(false);
	}

    }

    public List<Direction> readInputDirections() {
	return readDirections(inputDirections.getValue(), 1);
    }

    public List<Direction> readOutputDirections() {
	return readDirections(outputDirections.getValue(), 2);
    }

    public void writeInputDirection(Direction dir) {
	inputDirections.setValue(writeDirection(inputDirections.getValue(), dir, 1));
    }

    public void writeOutputDirection(Direction dir) {
	outputDirections.setValue(writeDirection(outputDirections.getValue(), dir, 2));
    }

    public void removeInputDirection(Direction dir) {
	inputDirections.setValue(removeDirection(inputDirections.getValue(), dir));
    }

    public void removeOutputDirection(Direction dir) {
	outputDirections.setValue(removeDirection(outputDirections.getValue(), dir));
    }

    private static List<Direction> readDirections(int directions, int checkValue) {
	List<Direction> values = new ArrayList<>();
	if ((directions & DOWN_MASK) >> Direction.DOWN.ordinal() * 4 == checkValue) {
	    values.add(Direction.DOWN);
	}
	if ((directions & UP_MASK) >> Direction.UP.ordinal() * 4 == checkValue) {
	    values.add(Direction.UP);
	}
	if ((directions & NORTH_MASK) >> Direction.NORTH.ordinal() * 4 == checkValue) {
	    values.add(Direction.NORTH);
	}
	if ((directions & SOUTH_MASK) >> Direction.SOUTH.ordinal() * 4 == checkValue) {
	    values.add(Direction.SOUTH);
	}
	if ((directions & WEST_MASK) >> Direction.WEST.ordinal() * 4 == checkValue) {
	    values.add(Direction.WEST);
	}
	if ((directions & EAST_MASK) >> Direction.EAST.ordinal() * 4 == checkValue) {
	    values.add(Direction.EAST);
	}
	return values;
    }

    private static int writeDirection(int directions, Direction dir, int value) {

	int masked = switch (dir) {
	case DOWN -> directions & ~DOWN_MASK;
	case UP -> directions & ~UP_MASK;
	case NORTH -> directions & ~NORTH_MASK;
	case SOUTH -> directions & ~SOUTH_MASK;
	case WEST -> directions & ~WEST_MASK;
	case EAST -> directions & ~EAST_MASK;
	default -> 0;
	};

	return masked | value << dir.ordinal() * 4;

    }

    private static int removeDirection(int directions, Direction dir) {
	return switch (dir) {
	case DOWN -> directions & ~DOWN_MASK;
	case UP -> directions & ~UP_MASK;
	case NORTH -> directions & ~NORTH_MASK;
	case SOUTH -> directions & ~SOUTH_MASK;
	case WEST -> directions & ~WEST_MASK;
	case EAST -> directions & ~EAST_MASK;
	};
    }

    // MC 1.21.9+: the block item capability is a ResourceHandler<ItemResource>; the
    // legacy IItemHandler
    // surface (getSlots/insertItem/extractItem with an explicit simulate flag) no
    // longer exists. This
    // single-index proxy routes to the per-frequency buffer exactly as before:
    // receiver sides accept
    // items, output sides hand out the buffered stack.
    private class ItemHandler implements ResourceHandler<ItemResource> {

	private final boolean isReciever;

	public ItemHandler(boolean isReciever) {
	    this.isReciever = isReciever;
	}

	@Override
	public int size() {
	    return 1;
	}

	@Override
	public ItemResource getResource(int index) {
	    return ItemResource.of(FrequencyConnectionManager.getBufferedItem(frequency.getValue()));
	}

	@Override
	public long getAmountAsLong(int index) {
	    return FrequencyConnectionManager.getBufferedItem(frequency.getValue()).getCount();
	}

	@Override
	public long getCapacityAsLong(int index, @SuppressWarnings("null") ItemResource resource) {
	    return TunnelFrequencyBuffer.MAX_ITEM_STACK_SIZE;
	}

	@Override
	public boolean isValid(int index, @SuppressWarnings("null") ItemResource resource) {
	    return true;
	}

	@Override
	public int insert(int index, @SuppressWarnings("null") ItemResource resource, int amount, TransactionContext transaction) {
	    if (!isReciever || amount <= 0)
		return 0;

	    ItemStack incoming = resource.toStack(amount);
	    if (incoming.isEmpty())
		return 0;

	    // MC 1.21.9+: recieveItem returns the unaccepted remainder, so report how much
	    // was taken
	    ItemStack remainder = FrequencyConnectionManager.recieveItem(frequency.getValue(), incoming, false);
	    return amount - remainder.getCount();
	}

	@Override
	public int extract(int index, @SuppressWarnings("null") ItemResource resource, int amount, TransactionContext transaction) {
	    if (isReciever || amount <= 0)
		return 0;

	    ItemStack buffered = FrequencyConnectionManager.getBufferedItem(frequency.getValue()).copy();

	    if (buffered.isEmpty())
		return 0;

	    ItemStack toTake = buffered.copy();
	    toTake.setCount(Math.min(amount, buffered.getCount()));

	    return FrequencyConnectionManager.extractItem(frequency.getValue(), toTake, false).getCount();
	}
    }

    // MC 1.21.9+: the block fluid capability is a ResourceHandler<FluidResource>;
    // the legacy IFluidHandler
    // surface (getTanks/fill/drain) no longer exists. This single-index proxy
    // routes to the per-frequency
    // buffer: receiver sides accept fluid, output sides hand it out.
    private class FluidHandler implements ResourceHandler<FluidResource> {

	private final boolean isReciever;

	public FluidHandler(boolean isReciever) {
	    this.isReciever = isReciever;
	}

	@Override
	public int size() {
	    return 1;
	}

	@Override
	public FluidResource getResource(int index) {
	    return FluidResource.of(FrequencyConnectionManager.getBufferedFluid(frequency.getValue()));
	}

	@Override
	public long getAmountAsLong(int index) {
	    return FrequencyConnectionManager.getBufferedFluid(frequency.getValue()).getAmount();
	}

	@Override
	public long getCapacityAsLong(int index, @SuppressWarnings("null") FluidResource resource) {
	    return TunnelFrequencyBuffer.MAX_FLUID_CAP;
	}

	@Override
	public boolean isValid(int index, @SuppressWarnings("null") FluidResource resource) {
	    return true;
	}

	@Override
	public int insert(int index, @SuppressWarnings("null") FluidResource resource, int amount, TransactionContext transaction) {
	    if (!isReciever || amount <= 0)
		return 0;

	    FluidStack incoming = resource.toStack(amount);
	    if (incoming.isEmpty())
		return 0;

	    return FrequencyConnectionManager.recieveFluid(frequency.getValue(), incoming, true).getAmount();
	}

	@Override
	public int extract(int index, @SuppressWarnings("null") FluidResource resource, int amount, TransactionContext transaction) {
	    if (isReciever || amount <= 0)
		return 0;

	    FluidStack toTake = resource.toStack(amount);
	    if (toTake.isEmpty())
		return 0;

	    return FrequencyConnectionManager.extractFluid(frequency.getValue(), toTake, true).getAmount();
	}
    }

    private class GasHandler implements IGasHandler {

	private final boolean isReciever;

	public GasHandler(boolean isReciever) {
	    this.isReciever = isReciever;
	}

	@Override
	public int getTanks() {
	    return 1;
	}

	@Override
	public GasStack getGasInTank(int i) {
	    return FrequencyConnectionManager.getBufferedGas(frequency.getValue());
	}

	@Override
	public int getTankCapacity(int i) {
	    return TunnelFrequencyBuffer.MAX_GAS_CAP;
	}

	@Override
	public int getTankMaxTemperature(int i) {
	    return Integer.MAX_VALUE;
	}

	@Override
	public int getTankMaxPressure(int i) {
	    return Integer.MAX_VALUE;
	}

	@Override
	public boolean isGasValid(int i, GasStack gasStack) {
	    return true;
	}

	@Override
	public int fill(GasStack gasStack, GasAction gasAction) {
	    return isReciever
		    ? FrequencyConnectionManager.receiveGas(frequency.getValue(), gasStack, gasAction).getAmount()
		    : 0;
	}

	@Override
	public GasStack drain(GasStack gasStack, GasAction gasAction) {
	    return isReciever ? GasStack.EMPTY
		    : FrequencyConnectionManager.extractGas(frequency.getValue(), gasStack, gasAction);
	}

	@Override
	public GasStack drain(int i, GasAction gasAction) {
	    GasStack buffered = FrequencyConnectionManager.getBufferedGas(frequency.getValue());
	    if (buffered.isEmpty())
		return GasStack.EMPTY;
	    return drain(new GasStack(buffered.getGas(), i, buffered.getTemperature(), buffered.getPressure()),
		    gasAction);
	}

	@Override
	public int heat(int i, int i1, GasAction gasAction) {
	    return -1;
	}

	@Override
	public int bringPressureTo(int i, int i1, GasAction gasAction) {
	    return -1;
	}
    }

    private class ElectrodynamicHandler implements ICapabilityElectrodynamic {

	private final boolean isReciever;

	public ElectrodynamicHandler(boolean isReciever) {
	    this.isReciever = isReciever;
	}

	@Override
	public double getJoulesStored() {
	    return FrequencyConnectionManager.getBufferedEnergy(frequency.getValue()).getJoules();
	}

	@Override
	public double getMaxJoulesStored() {
	    return TunnelFrequencyBuffer.MAX_JOULES_CAP;
	}

	@Override
	public void setJoulesStored(double v) {

	}

	@Override
	public double getVoltage() {
	    return -1;
	}

	@Override
	public double getMinimumVoltage() {
	    return -1;
	}

	@Override
	public double getMaximumVoltage() {
	    return Double.MAX_VALUE;
	}

	@Override
	public double getAmpacity() {
	    return -1;
	}

	@Override
	public boolean isEnergyReceiver() {
	    return isReciever;
	}

	@Override
	public boolean isEnergyProducer() {
	    return !isReciever;
	}

	@Override
	public TransferPack extractPower(TransferPack transfer, boolean debug) {
	    return FrequencyConnectionManager.extractEnergy(frequency.getValue(), transfer, debug);
	}

	@Override
	public TransferPack receivePower(TransferPack transfer, boolean debug) {
	    return FrequencyConnectionManager.recieveEnergy(frequency.getValue(), transfer, debug);
	}

	@Override
	public void overVoltage(TransferPack transfer) {

	}

	@Override
	public void onChange() {

	}

	@Override
	public TransferPack getConnectedLoad(LoadProfile loadProfile, Direction direction) {
	    return isReciever
		    ? TransferPack.joulesVoltage(
			    TunnelFrequencyBuffer.MAX_JOULES_CAP
				    - FrequencyConnectionManager.getBufferedEnergy(frequency.getValue()).getJoules(),
			    -1)
		    : TransferPack.EMPTY;
	}
    }

    // MC 1.21.9+ removed IEnergyStorage in favour of the transfer-API
    // EnergyHandler; this handler is not
    // registered as a block capability (the quantum capacitor routes energy through
    // the electrodynamic
    // capability), but it is migrated one-for-one so the legacy receive/extract
    // logic is preserved.
    private class FEHandler implements EnergyHandler {

	private final boolean isReciever;

	public FEHandler(boolean isReciever) {
	    this.isReciever = isReciever;
	}

	@Override
	public int insert(int amount, TransactionContext transaction) {
	    if (!isReciever || amount <= 0)
		return 0;

	    return (int) FrequencyConnectionManager.recieveEnergy(frequency.getValue(),
		    TransferPack.joulesVoltage(amount, VoltaicCapabilities.DEFAULT_VOLTAGE), false).getJoules();
	}

	@Override
	public int extract(int amount, TransactionContext transaction) {
	    if (isReciever || amount <= 0)
		return 0;

	    return (int) FrequencyConnectionManager.extractEnergy(frequency.getValue(),
		    TransferPack.joulesVoltage(amount, VoltaicCapabilities.DEFAULT_VOLTAGE), false).getJoules();
	}

	@Override
	public long getAmountAsLong() {
	    return (long) FrequencyConnectionManager.getBufferedEnergy(frequency.getValue()).getJoules();
	}

	@Override
	public long getCapacityAsLong() {
	    return (long) TunnelFrequencyBuffer.MAX_JOULES_CAP;
	}
    }

}
