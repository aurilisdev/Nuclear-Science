package nuclearscience.common.tile;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import nuclearscience.common.inventory.container.ContainerTeleporter;
import nuclearscience.common.settings.NuclearConfig;
import nuclearscience.registers.NuclearScienceTiles;
import voltaic.prefab.properties.types.PropertyTypes;
import voltaic.prefab.properties.variant.SingleProperty;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentContainerProvider;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.BlockEntityUtils;
import voltaic.registers.VoltaicCapabilities;

public class TileTeleporter extends GenericTile {

    public final SingleProperty<BlockPos> destination = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BLOCK_POS, "location", getBlockPos()))
	    .setUpdateServer();
    public final SingleProperty<Integer> cooldown = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.INTEGER, "cooldown", 0));
    public final SingleProperty<Identifier> dimension = property(new SingleProperty<>(getPropertyManager(),
	    PropertyTypes.RESOURCE_LOCATION, "dimension", Level.OVERWORLD.identifier())).setUpdateServer();

    public TileTeleporter(BlockPos pos, BlockState state) {
	super(NuclearScienceTiles.TILE_TELEPORTER.get(), pos, state);
	addComponent(new ComponentTickable(this).tickServer(this::tickServer));
	addComponent(new ComponentElectrodynamic(this, false, true)
		.maxJoules(NuclearConfig.getInstance().TELEPORTER_USAGE_PER_TELEPORT.get() * 20)
		.voltage(VoltaicCapabilities.DEFAULT_VOLTAGE * 4)
		.setInputDirections(BlockEntityUtils.MachineDirection.BOTTOM));
	addComponent(new ComponentInventory(this, ComponentInventory.InventoryBuilder.newInv().inputs(1)));
	addComponent(new ComponentContainerProvider("teleporter", this)
		.createMenu((id, player) -> new ContainerTeleporter(id, player,
			requireComponent(IComponentType.Inventory), getCoordsArray())));
    }

    protected void tickServer(Level level, ComponentTickable tickable) {

	ComponentElectrodynamic electro = requireComponent(IComponentType.Electrodynamic);

	boolean powered = electro.getJoulesStored() > NuclearConfig.getInstance().TELEPORTER_USAGE_PER_TELEPORT.get();

	if (BlockEntityUtils.isLit(this) ^ powered) {
	    BlockEntityUtils.updateLit(this, powered);
	}

	if (destination.getValue().equals(getBlockPos()) || electro.getJoulesStored() < electro.getMaxJoulesStored())
	    return;

	if (cooldown.getValue() > 0) {
	    cooldown.setValue(cooldown.getValue() - 1);
	    return;
	}

	AABB entityCheckArea = AABB.encapsulatingFullBlocks(getBlockPos(), getBlockPos().offset(1, 2, 1));

	// MC 26.2: EntityType.PLAYER is gone; the class-typed query is the surviving
	// equivalent.
	List<Player> players = level.getEntitiesOfClass(Player.class, entityCheckArea, en -> true);

	if (players.isEmpty()) {
	    cooldown.setValue(5);
	    return;
	}

	ServerLevel destinationLevel = getDestinationLevel();
	if (destinationLevel == null) {
	    cooldown.setValue(5);
	    return;
	}

	BlockPos destPos = destination.getValue();

	/*
	 * 1.21.4: Entity.changeDimension(ServerLevel, DimensionTransition) is gone; the
	 * transition record moved to TeleportTransition and is applied through
	 * ServerPlayer.teleport(...). The old call passed missingRespawnBlock = false,
	 * which the six-argument constructor defaults to as well. tickServer runs on
	 * the logical server, so every PLAYER entity here is a ServerPlayer.
	 */
	if (players.get(0) instanceof ServerPlayer player) {
	    player.teleport(
		    new TeleportTransition(destinationLevel, new Vec3(destPos.getX(), destPos.getY(), destPos.getZ()),
			    Vec3.ZERO, player.getXRot(), player.getYRot(), TeleportTransition.PLACE_PORTAL_TICKET));
	}

	cooldown.setValue(80);

	electro.joules(electro.getJoulesStored() - NuclearConfig.getInstance().TELEPORTER_USAGE_PER_TELEPORT.get());

    }

    private @Nullable ServerLevel getDestinationLevel() {
	var server = ServerLifecycleHooks.getCurrentServer();
	if (server == null)
	    return null;
	ServerLevel level = server.getLevel(ResourceKey.create(Registries.DIMENSION, dimension.getValue()));
	if (level == null)
	    return getLevel() instanceof ServerLevel current ? current : null;
	return level;
    }

}
