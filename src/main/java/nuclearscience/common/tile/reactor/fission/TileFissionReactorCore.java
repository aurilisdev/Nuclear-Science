package nuclearscience.common.tile.reactor.fission;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import nuclearscience.api.turbine.ISteamReceiver;
import nuclearscience.common.inventory.container.ContainerFissionReactorCore;
import nuclearscience.common.settings.NuclearConfig;
import nuclearscience.common.tags.NuclearScienceTags;
import nuclearscience.common.tile.reactor.TileControlRod;
import nuclearscience.registers.NuclearScienceBlocks;
import nuclearscience.registers.NuclearScienceItems;
import nuclearscience.registers.NuclearScienceRecipies;
import nuclearscience.registers.NuclearScienceSounds;
import nuclearscience.registers.NuclearScienceTiles;
import voltaic.api.radiation.RadiationSystem;
import voltaic.api.radiation.SimpleRadiationSource;
import voltaic.common.recipe.VoltaicRecipe;
import voltaic.common.recipe.categories.item2item.Item2ItemRecipe;
import voltaic.common.recipe.recipeutils.CountableIngredient;
import voltaic.prefab.properties.types.PropertyTypes;
import voltaic.prefab.properties.variant.SingleProperty;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.BlockEntityUtils;
import voltaic.registers.VoltaicDamageTypes;

public class TileFissionReactorCore extends GenericTile {

    public static final int FUEL_ROD_COUNT = 4;

    public static final int DUETERIUM_SLOT = 4;
    public static final int OUTPUT_SLOT = 5;

    public static final int MELTDOWN_TEMPERATURE_ACTUAL = 5611;
    public static final int MELTDOWN_TEMPERATURE_CALC = 4407;
    // NB! THE VALUES ABOVE ARE USED FROM THE VERY OLD CALCULATION CODE I MADE BACK
    // IN EARLY 2019. READ LINE 51
    // TO SEE WHAT THE ACTUAL "TEMPERATURE" IS. THE VALUES ABOVE ARENT "REAL"
    // VALUES.
    public static final double WATER_TEMPERATURE = 10;
    public static final double AIR_TEMPERATURE = 15;
    public static final int STEAM_GEN_DIAMETER = 5;
    public static final int STEAM_GEN_HEIGHT = 2;
    private final ISteamReceiver[][][] cachedReceivers = new ISteamReceiver[STEAM_GEN_DIAMETER][STEAM_GEN_HEIGHT][STEAM_GEN_DIAMETER];
    public SingleProperty<Double> temperature = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.DOUBLE, "temperature", AIR_TEMPERATURE));
    public SingleProperty<Integer> fuelCount = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.INTEGER, "fuelCount", 0));
    public SingleProperty<Boolean> hasDeuterium = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "hasDeuterium", false));
    private int ticksOverheating = 0;

    private @Nullable List<RecipeHolder<VoltaicRecipe>> cachedRecipes;

    public TileFissionReactorCore(BlockPos pos, BlockState state) {
	super(NuclearScienceTiles.TILE_REACTORCORE.get(), pos, state);

	addComponent(new ComponentTickable(this).tickCommon(this::tickCommon).tickServer(this::tickServer));
	addComponent(new ComponentInventory(this, ComponentInventory.InventoryBuilder.newInv().inputs(5).outputs(1))
		.setSlotsByDirection(BlockEntityUtils.MachineDirection.TOP, 0, 1, 2, 3, 4)
		.setSlotsByDirection(BlockEntityUtils.MachineDirection.BOTTOM, 5)
		.valid((slot, stack, inv) -> slot < FUEL_ROD_COUNT ? isFuelRod(stack)
			: slot == DUETERIUM_SLOT && stack.is(NuclearScienceTags.Items.CELL_DEUTERIUM)));
	addComponent(new ComponentContainerProvider("reactorcore", this)
		.createMenu((id, player) -> new ContainerFissionReactorCore(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));
    }

    protected void tickServer(Level level, ComponentTickable tickable) {
	addRadiationSource(level);

	boolean hasWater = !getBlockState().getFluidState().isEmpty();
	passiveCoolReactor(hasWater);

	ComponentInventory inv = requireComponent(IComponentType.Inventory);
	if (fuelCount.getValue() > 0) {
	    operateReactor(level, tickable, inv, hasWater);
	} else {
	    ticksOverheating = 0;
	}
	temperature.setValue(Math.max(AIR_TEMPERATURE, temperature.getValue()));
	if (hasDeuterium.getValue() && fuelCount.getValue() > 0 && getControlRodInsertion(level) > 0
		&& level.getRandom().nextFloat() < 1 / (500.0 * MELTDOWN_TEMPERATURE_CALC / temperature.getValue())) {
	    processFissReact(inv);
	}
    }

    private static boolean isFuelRod(ItemStack stack) {
	return stack.is(NuclearScienceItems.ITEM_FUELLEUO2.get()) || stack.is(NuclearScienceItems.ITEM_FUELHEUO2.get())
		|| stack.is(NuclearScienceItems.ITEM_FUELPLUTONIUM.get());
    }

    private void addRadiationSource(Level level) {
	double totstrength = temperature.getValue() * 10;
	int range = (int) (Math.sqrt(totstrength) / (5 * Math.sqrt(2)) * 2);
	if (range > 0 && totstrength > 0 && temperature.getValue() > AIR_TEMPERATURE) {
	    RadiationSystem.addRadiationSource(level,
		    new SimpleRadiationSource(totstrength, 1, range, true, 30, getBlockPos(), true, false));
	}
    }

    private void operateReactor(Level level, ComponentTickable tickable, ComponentInventory inv, boolean hasWater) {
	if (level.getRandom().nextFloat() < 0.01F) {
	    SoundEvent sound = switch (level.getRandom().nextIntBetweenInclusive(1, 6)) {
	    case 2 -> NuclearScienceSounds.SOUND_GEIGERCOUNTER_2.get();
	    case 3 -> NuclearScienceSounds.SOUND_GEIGERCOUNTER_3.get();
	    case 4 -> NuclearScienceSounds.SOUND_GEIGERCOUNTER_4.get();
	    case 5 -> NuclearScienceSounds.SOUND_GEIGERCOUNTER_5.get();
	    case 6 -> NuclearScienceSounds.SOUND_GEIGERCOUNTER_6.get();
	    default -> NuclearScienceSounds.SOUND_GEIGERCOUNTER_1.get();
	    };
	    level.playSound(null, getBlockPos(), sound, SoundSource.BLOCKS, 1.0F, 1.0F);
	}

	tryBoilEntities(level);

	double insertDecimal = getControlRodInsertion(level);
	damageFuelRods(level, inv, insertDecimal);
	updateReactorTemperature(level, hasWater, insertDecimal);
    }

    private boolean passiveCoolReactor(boolean hasWater) {
	double decrease = (temperature.getValue() - AIR_TEMPERATURE) / 3000.0;
	if (fuelCount.getValue() == 0) {
	    decrease *= 25;
	}
	if (hasWater) {
	    decrease += (temperature.getValue() - WATER_TEMPERATURE) / 5000.0;
	}
	if (decrease != 0) {
	    temperature.setValue(temperature.getValue() - (decrease < 0.001 && decrease > 0 ? 0.001
		    : decrease > -0.001 && decrease < 0 ? -0.001 : decrease));
	}
	return hasWater;
    }

    private void tryBoilEntities(Level level) {
	if (level.getLevelData().getGameTime() % 10 == 0 && temperature.getValue() > 100) {
	    AABB bb = AABB.ofSize(new Vec3(getBlockPos().getX(), getBlockPos().getY(), getBlockPos().getZ()), 4, 4, 4);
	    List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, bb);
	    for (LivingEntity living : list) {
		if (!level.getBlockState(living.getOnPos()).getFluidState().is(FluidTags.WATER)) {
		    continue;
		}
		living.hurt(living.damageSources().drown(), 3);
	    }
	}
    }

    private double getControlRodInsertion(Level level) {
	BlockEntity tile = level.getBlockEntity(worldPosition.below());
	if (!(tile instanceof IFissionControlRod rod) || tile.isRemoved()) {
	    return 1.0;
	}
	return 1.0 - rod.getInsertion() / (double) TileControlRod.MAX_EXTENSION;
    }

    private void damageFuelRods(Level level, ComponentInventory inv, double insertDecimal) {
	if (level.getRandom().nextFloat() < insertDecimal) {
	    for (int slot = 0; slot < FUEL_ROD_COUNT; slot++) {
		ItemStack fuelRod = inv.getItem(slot);
		fuelRod.setDamageValue((int) (fuelRod.getDamageValue() + 1
			+ Math.round(temperature.getValue()) / MELTDOWN_TEMPERATURE_CALC));
		if (!fuelRod.isEmpty() && fuelRod.getDamageValue() >= fuelRod.getMaxDamage()) {
		    inv.setItem(slot, new ItemStack(NuclearScienceItems.ITEM_FUELSPENT.get()));
		}
	    }
	}
    }

    private void updateReactorTemperature(Level level, boolean hasWater, double insertDecimal) {
	temperature.setValue(temperature.getValue() + (MELTDOWN_TEMPERATURE_CALC * insertDecimal
		* (0.25 * (fuelCount.getValue() / 2.0) + level.getRandom().nextDouble() / 5.0) - temperature.getValue())
		/ (200 + 20 * (hasWater ? 4.0 : 1)));
	if (temperature.getValue() > MELTDOWN_TEMPERATURE_ACTUAL + level.getRandom().nextInt(50)
		&& fuelCount.getValue() > 0) {
	    ticksOverheating++;
	    // Implement some alarm sounds at this time
	    if (ticksOverheating > 10 * 20) {
		meltdown(level);
	    }
	}
    }

    protected void tickCommon(Level level, ComponentTickable tickable) {
	if (tickable.getTicks() % 20 == 0) {
	    level.getLightEngine().checkBlock(worldPosition);
	}
	produceSteam(level);
    }

    public void meltdown(Level levelIn) {
	// 1.21.4: Explosion became an interface whose only implementation
	// (ServerExplosion)
	// is server-side, so a meltdown can only be simulated on the logical server.
	// The
	// surrounding block-entity tick already runs there.
	if (!(levelIn instanceof ServerLevel level)) {
	    return;
	}

	int radius = STEAM_GEN_DIAMETER / 2;
	level.setBlockAndUpdate(worldPosition, getBlockState().setValue(BlockStateProperties.WATERLOGGED, false));
	for (int i = -radius; i <= radius; i++) {
	    for (int j = -radius; j <= radius; j++) {
		for (int k = -radius; k <= radius; k++) {
		    BlockPos ppos = new BlockPos(worldPosition.getX() + i, worldPosition.getY() + j,
			    worldPosition.getZ() + k);
		    BlockState state = level.getBlockState(ppos);
		    if (state.getBlock() == Blocks.WATER) {
			level.setBlockAndUpdate(ppos, Blocks.AIR.defaultBlockState());
		    }
		}
	    }
	}
	level.setBlockAndUpdate(worldPosition, Blocks.AIR.defaultBlockState());

	ServerExplosion actual = new ServerExplosion(level, null,
		level.damageSources().source(VoltaicDamageTypes.RADIATION), null, Vec3.atCenterOf(worldPosition), 20F,
		true, Explosion.BlockInteraction.KEEP);

	radius = 3 * fuelCount.getValue();
	for (int i = -radius; i <= radius; i++) {
	    for (int j = -radius; j <= radius; j++) {
		for (int k = -radius; k <= radius; k++) {
		    BlockPos ppos = new BlockPos(worldPosition.getX() + i, worldPosition.getY() + j,
			    worldPosition.getZ() + k);
		    BlockState state = level.getBlockState(ppos);
		    if (state.getBlock().getExplosionResistance(state, level, ppos, actual) < radius) {
			double distance = Math.sqrt(i * i + j * j + k * k);
			if (distance < radius
				&& level.getRandom().nextFloat() < 1 - 0.0001 * distance * distance * distance
				&& level.getRandom().nextFloat() < 0.9) {
			    state.onBlockExploded(level, ppos, actual);
			}
		    }
		}
	    }
	}
	level.explode(null, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 20,
		Level.ExplosionInteraction.BLOCK);
	level.setBlockAndUpdate(worldPosition, NuclearScienceBlocks.BLOCK_MELTEDREACTOR.get().defaultBlockState());
    }

    protected void produceSteam(Level level) {
	if (temperature.getValue() <= 400)
	    return;
	for (int i = 0; i < STEAM_GEN_DIAMETER; i++) {
	    for (int j = 0; j < STEAM_GEN_HEIGHT; j++) {
		for (int k = 0; k < STEAM_GEN_DIAMETER; k++) {
		    boolean isReactor2d = i - STEAM_GEN_DIAMETER / 2 == 0 && k - STEAM_GEN_DIAMETER / 2 == 0;
		    if (isReactor2d && j == 0) {
			if (!level.isClientSide()
				&& level.getRandom().nextFloat() < temperature.getValue() / (MELTDOWN_TEMPERATURE_CALC
					* 20.0 * STEAM_GEN_DIAMETER * STEAM_GEN_DIAMETER * STEAM_GEN_HEIGHT)) {
			    if (level.getBlockState(worldPosition).hasProperty(BlockStateProperties.WATERLOGGED)) {
				level.setBlockAndUpdate(worldPosition,
					getBlockState().setValue(BlockStateProperties.WATERLOGGED, false));
			    }
			}
			continue;
		    }
		    int offsetX = worldPosition.getX() + i - STEAM_GEN_DIAMETER / 2;
		    int offsetY = worldPosition.getY() + j;
		    int offsetZ = worldPosition.getZ() + k - STEAM_GEN_DIAMETER / 2;

		    BlockPos offpos = new BlockPos(offsetX, offsetY, offsetZ);

		    if (!isStillWater(level, offpos)) {
			continue;
		    }

		    boolean isFaceWater = isStillWater(level,
			    new BlockPos(offsetX, worldPosition.getY(), worldPosition.getZ()))
			    || isStillWater(level, new BlockPos(worldPosition.getX(), worldPosition.getY(), offsetZ))
			    || isReactor2d;
		    if (!isFaceWater) {
			continue;
		    }

		    if (!level.isClientSide()) {
			ISteamReceiver turbine = cachedReceivers[i][j][k];
			if (turbine != null) {
			    if (turbine.isStillValid()) {
				cachedReceivers[i][j][k] = null;
			    }
			    double temp = temperature.getValue();
			    turbine.receiveSteam((int) temp,
				    (int) (NuclearConfig.getInstance().FISSIONREACTOR_MAXENERGYTARGET.get()
					    / (STEAM_GEN_DIAMETER * STEAM_GEN_DIAMETER * 20.0
						    * (MELTDOWN_TEMPERATURE_ACTUAL / temperature.getValue()))));
			}
			if (level.getRandom().nextFloat() < temperature.getValue() / (MELTDOWN_TEMPERATURE_CALC * 20.0
				* STEAM_GEN_DIAMETER * STEAM_GEN_DIAMETER * STEAM_GEN_HEIGHT)) {
			    if (level.getBlockState(offpos).is(Blocks.WATER)) {
				level.setBlockAndUpdate(offpos, Blocks.AIR.defaultBlockState());
				continue;
			    }
			}
			if (turbine == null || turbine.isStillValid()) {
			    BlockEntity above = level.getBlockEntity(new BlockPos(offsetX, offsetY + 1, offsetZ));
			    if (above instanceof ISteamReceiver trb) {
				cachedReceivers[i][j][k] = trb;
			    } else {
				cachedReceivers[i][j][k] = null;
			    }
			}
		    } else if (level.isClientSide() && level.getRandom().nextFloat() < temperature.getValue()
			    / (MELTDOWN_TEMPERATURE_ACTUAL * 3)) {
			double offsetFX = offsetX
				+ level.getRandom().nextDouble() / 2.0 * (level.getRandom().nextBoolean() ? -1 : 1);
			double offsetFY = offsetY
				+ level.getRandom().nextDouble() / 2.0 * (level.getRandom().nextBoolean() ? -1 : 1);
			double offsetFZ = offsetZ
				+ level.getRandom().nextDouble() / 2.0 * (level.getRandom().nextBoolean() ? -1 : 1);
			level.addParticle(ParticleTypes.BUBBLE, offsetFX + 0.5D, offsetFY + 0.20000000298023224D,
				offsetFZ + 0.5D, 0.0D, 0.0D, 0.0D);
			if (level.getRandom().nextInt(3) == 0) {
			    level.addParticle(ParticleTypes.SMOKE, offsetFX + 0.5D, offsetFY + 0.5D, offsetFZ + 0.5D,
				    0.0D, 0.0D, 0.0D);
			}
		    }

		}
	    }
	}
    }

    public void processFissReact(ComponentInventory inv) {
	ItemStack input = inv.getItem(DUETERIUM_SLOT);
	ItemStack output = inv.getItem(OUTPUT_SLOT);

	if (input.isEmpty())
	    return;

	List<RecipeHolder<VoltaicRecipe>> pCachedRecipes = cachedRecipes;
	if (pCachedRecipes == null || pCachedRecipes.isEmpty()) {
	    pCachedRecipes = cachedRecipes = VoltaicRecipe
		    .findRecipesbyType(NuclearScienceRecipies.FISSION_REACTOR_TYPE.get(), level);
	}

	for (RecipeHolder<VoltaicRecipe> iRecipe : pCachedRecipes) {
	    Item2ItemRecipe recipe = (Item2ItemRecipe) iRecipe.value();
	    List<CountableIngredient> ingredients = recipe.getCountedIngredients();
	    if (ingredients.size() != 1) {
		continue;
	    }
	    CountableIngredient ing = ingredients.get(0);
	    int required = ing.getStackSize();
	    if (!ing.test(input) || input.getCount() < required) {
		continue;
	    }
	    ItemStack result = recipe.getItemRecipeOutput();
	    if (result.isEmpty()) {
		continue;
	    }
	    int limit = Math.min(inv.getMaxStackSize(), result.getMaxStackSize());
	    if (!output.isEmpty() && (!ItemStack.isSameItemSameComponents(output, result)
		    || output.getCount() + result.getCount() > limit)) {
		continue;
	    }
	    if (output.isEmpty() && result.getCount() > limit) {
		continue;
	    }
	    ItemStack updated = output.isEmpty() ? result.copy() : output.copy();
	    if (!output.isEmpty()) {
		updated.grow(result.getCount());
	    }
	    inv.setItem(OUTPUT_SLOT, updated);
	    inv.removeItem(DUETERIUM_SLOT, required);
	    return;
	}
    }

    @Override
    public void onInventoryChange(ComponentInventory inv, int slot) {
	Level level = this.level;
	if (level == null || level.isClientSide())
	    return;

	if (slot == -1 || slot < FUEL_ROD_COUNT) {
	    fuelCount.setValue(0);
	    for (int i = 0; i < FUEL_ROD_COUNT; i++) {
		ItemStack stack = inv.getItem(i);
		int fuelValue = 0;
		if (stack.getItem() == NuclearScienceItems.ITEM_FUELLEUO2.get()) {
		    fuelValue = 2;
		} else if (stack.getItem() == NuclearScienceItems.ITEM_FUELHEUO2.get()) {
		    fuelValue = 3;
		} else if (stack.getItem() == NuclearScienceItems.ITEM_FUELPLUTONIUM.get()) {
		    fuelValue = 2;
		}
		fuelCount.setValue(fuelCount.getValue() + fuelValue);
	    }
	}
	if (slot == -1 || slot == DUETERIUM_SLOT) {
	    hasDeuterium.setValue(!inv.getItem(DUETERIUM_SLOT).isEmpty());
	}
    }

    public static boolean isStillWater(Level world, BlockPos pos) {
	FluidState fluidState = world.getFluidState(pos);
	return fluidState.is(FluidTags.WATER) && fluidState.isSource();

    }

    @Override
    protected void saveAdditional(ValueOutput output) {
	super.saveAdditional(output);
	output.putInt("ticksoverheating", ticksOverheating);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
	super.loadAdditional(input);
	ticksOverheating = input.getIntOr("ticksoverheating", 0);
    }

    public static double getActualTemp(double temperature) {
	return temperature / 4.0 + AIR_TEMPERATURE;
    }
}
