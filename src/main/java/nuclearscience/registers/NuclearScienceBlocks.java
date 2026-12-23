package nuclearscience.registers;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nuclearscience.NuclearScience;
import nuclearscience.common.block.BlockElectromagneticBooster;
import nuclearscience.common.block.BlockElectromagneticDiode;
import nuclearscience.common.block.BlockElectromagneticGateway;
import nuclearscience.common.block.BlockElectromagneticSwitch;
import nuclearscience.common.block.BlockIrradiated;
import nuclearscience.common.block.BlockMeltedReactor;
import nuclearscience.common.block.BlockPlasma;
import nuclearscience.common.block.BlockRadioactiveAir;
import nuclearscience.common.block.BlockTurbine;
import nuclearscience.common.block.connect.BlockMoltenSaltPipe;
import nuclearscience.common.block.connect.BlockReactorLogisticsCable;
import nuclearscience.common.block.subtype.SubtypeElectromagent;
import nuclearscience.common.block.subtype.SubtypeIrradiatedBlock;
import nuclearscience.common.block.subtype.SubtypeMoltenSaltPipe;
import nuclearscience.common.block.subtype.SubtypeNuclearMachine;
import nuclearscience.common.block.subtype.SubtypeRadiationShielding;
import nuclearscience.common.block.subtype.SubtypeReactorLogisticsCable;
import nuclearscience.common.tile.TileQuantumTunnel;
import nuclearscience.common.tile.reactor.fission.TileFissionReactorCore;
import voltaic.api.registration.BulkDeferredHolder;
import voltaic.common.block.BlockCustomGlass;
import voltaic.common.block.BlockMachine;
import voltaic.prefab.utilities.math.Color;

public class NuclearScienceBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, NuclearScience.ID);

    /*
     * 1.21.4: every Block/Item now requires Properties.setId(...) - the key is
     * consumed inside the base constructors, so a missing id throws
     * "Block id not set" at construction time rather than failing to compile.
     * DeferredRegister's Function<Identifier, ...> overloads hand the
     * namespace-prefixed id to the factory for free, which is how every site below
     * gets one.
     */
    private static ResourceKey<Block> blockId(Identifier id) {
	return ResourceKey.create(Registries.BLOCK, id);
    }

    public static final BulkDeferredHolder<Block, Block, SubtypeRadiationShielding> BLOCKS_RADIATION_SHIELDING = new BulkDeferredHolder<>(
	    SubtypeRadiationShielding.values(), subtype -> BLOCKS.register(subtype.tag(), id -> {
		if (subtype == SubtypeRadiationShielding.door) {
		    return new DoorBlock(BlockSetType.IRON, subtype.properties.setId(blockId(id)));
		} else if (subtype == SubtypeRadiationShielding.trapdoor) {
		    return new TrapDoorBlock(BlockSetType.IRON, subtype.properties.setId(blockId(id)));
		} else if (subtype == SubtypeRadiationShielding.glass) {
		    return new BlockCustomGlass(5.0f, 3.0f, id);
		} else {
		    return new Block(subtype.properties.setId(blockId(id)));
		}
	    }));

    public static final DeferredHolder<Block, BlockTurbine> BLOCK_TURBINE = BLOCKS.register("turbine",
	    BlockTurbine::new);

    public static final BulkDeferredHolder<Block, BlockMachine, SubtypeNuclearMachine> BLOCKS_NUCLEARMACHINE = new BulkDeferredHolder<>(
	    SubtypeNuclearMachine.values(), subtype -> BLOCKS.register(subtype.tag(), id -> {

		if (subtype == SubtypeNuclearMachine.chunkloader) {
		    return new BlockMachine(subtype, id) {
			@Override
			public int getLightEmission(BlockState state, BlockGetter world, BlockPos pos) {
			    return 15;
			}
		    };
		} else if (subtype == SubtypeNuclearMachine.fissionreactorcore) {
		    return new BlockMachine(subtype, id) {
			@Override
			public int getLightEmission(BlockState state, BlockGetter world, BlockPos pos) {
			    if (world.getBlockEntity(pos) instanceof TileFissionReactorCore core) {
				return (int) Math.max(0, Math.min(core.temperature.getValue()
					/ TileFissionReactorCore.MELTDOWN_TEMPERATURE_ACTUAL * 15, 15));
			    }
			    return super.getLightEmission(state, world, pos);
			}
		    };
		} else {
		    return new BlockMachine(subtype, id);
		}

	    })

    );

    public static final BulkDeferredHolder<Block, Block, SubtypeElectromagent> BLOCKS_ELECTROMAGENT = new BulkDeferredHolder<>(
	    SubtypeElectromagent.values(), subtype -> BLOCKS.register(subtype.tag(), id -> {

		if (subtype == SubtypeElectromagent.electromagneticglass) {
		    return new BlockCustomGlass(3.5F, 20, id);
		}
		return new Block(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5F, 20)
			.requiresCorrectToolForDrops().setId(blockId(id)));

	    }));

    // public static final DeferredHolder<Block, BlockElectromagnet>
    // BLOCK_ELECTROMAGNET = BLOCKS.register("electromagnet", () -> new
    // BlockElectromagnet(Blocks.IRON_BLOCK.properties(), false));
    // public static final DeferredHolder<Block, BlockElectromagnet>
    // BLOCK_ELECTROMAGNETICGLASS = BLOCKS.register("electromagneticglass", () ->
    // new BlockElectromagnet(Blocks.GLASS.properties(), true));
    public static final DeferredHolder<Block, BlockElectromagneticBooster> BLOCK_ELECTORMAGNETICBOOSTER = BLOCKS
	    .register("electromagneticbooster", BlockElectromagneticBooster::new);
    public static final DeferredHolder<Block, BlockElectromagneticSwitch> BLOCK_ELECTROMAGNETICSWITCH = BLOCKS
	    .register("electromagneticswitch", BlockElectromagneticSwitch::new);
    public static final DeferredHolder<Block, BlockElectromagneticGateway> BLOCK_ELECTROMAGNETICGATEWAY = BLOCKS
	    .register("electromagneticgateway", BlockElectromagneticGateway::new);
    public static final DeferredHolder<Block, BlockElectromagneticDiode> BLOCK_ELECTROMAGNETICDIODE = BLOCKS
	    .register("electromagneticdiode", BlockElectromagneticDiode::new);
    public static final DeferredHolder<Block, BlockPlasma> BLOCK_PLASMA = BLOCKS.register("plasma", BlockPlasma::new);
    public static final BulkDeferredHolder<Block, BlockMoltenSaltPipe, SubtypeMoltenSaltPipe> BLOCKS_MOLTENSALTPIPE = new BulkDeferredHolder<>(
	    SubtypeMoltenSaltPipe.values(),
	    subtype -> BLOCKS.register(subtype.tag(), id -> new BlockMoltenSaltPipe(subtype, id)));
    public static final BulkDeferredHolder<Block, BlockReactorLogisticsCable, SubtypeReactorLogisticsCable> BLOCKS_REACTORLOGISTICSCABLE = new BulkDeferredHolder<>(
	    SubtypeReactorLogisticsCable.values(),
	    subtype -> BLOCKS.register(subtype.tag(), id -> new BlockReactorLogisticsCable(subtype, id)));
    public static final DeferredHolder<Block, BlockMeltedReactor> BLOCK_MELTEDREACTOR = BLOCKS.register("meltedreactor",
	    BlockMeltedReactor::new);
    public static final DeferredHolder<Block, BlockRadioactiveAir> BLOCK_RADIOACTIVEAIR = BLOCKS
	    .register("radioactiveair", BlockRadioactiveAir::new);
    public static final BulkDeferredHolder<Block, BlockIrradiated, SubtypeIrradiatedBlock> BLOCKS_IRRADIATED = new BulkDeferredHolder<>(
	    SubtypeIrradiatedBlock.values(),
	    subtype -> BLOCKS.register(subtype.tag(), id -> new BlockIrradiated(subtype, id)));

    @EventBusSubscriber(value = Dist.CLIENT, modid = NuclearScience.ID)
    private static class ColorHandlerInternal {

	private static final Color NONE = new Color(114, 114, 114, 255);
	private static final Color INPUT = new Color(167, 223, 248, 255);
	private static final Color OUTPUT = new Color(255, 120, 46, 255);

	// MC 26.1: block color handlers are per-block layer lists of BlockTintSource
	// now;
	// the model's tint indices 0-6 map to list order, so layer 0 stays white and
	// layers 1-6 keep their per-direction input/output colours
	// (quantumcapacitor.json).
	@SubscribeEvent
	public static void registerColoredBlocks(RegisterColorHandlersEvent.BlockTintSources event) {
	    Block block = BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.quantumcapacitor);

	    List<BlockTintSource> sources = new ArrayList<>(7);
	    sources.add(state -> Color.WHITE.color());
	    for (int index = 1; index <= 6; index++) {
		Direction dir = getDirFromIndex(index);
		sources.add(new BlockTintSource() {
		    @Override
		    public int color(BlockState state) {
			return NONE.color();
		    }

		    @Override
		    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
			BlockEntity tile = level.getBlockEntity(pos);
			if (tile instanceof TileQuantumTunnel tunnel) {
			    if (tunnel.readInputDirections().contains(dir)) {
				return INPUT.color();
			    } else if (tunnel.readOutputDirections().contains(dir)) {
				return OUTPUT.color();
			    }
			}
			return NONE.color();
		    }
		});
	    }
	    event.register(sources, block);

	    // Irradiated grass tints its up face (tintindex 0 in irradiatedblockgrass.json)
	    // with the same biome grass colour vanilla uses; without a registered source
	    // the tinted face would render untinted.
	    event.register(List.of(BlockTintSources.grassBlock()),
		    BLOCKS_IRRADIATED.getValue(SubtypeIrradiatedBlock.grass));
	}
    }

    private static Direction getDirFromIndex(int index) {
	if (index == 1) {
	    return Direction.SOUTH.getCounterClockWise();
	} else if (index == 2) {
	    return Direction.NORTH.getCounterClockWise();
	} else if (index == 3) {
	    return Direction.EAST.getCounterClockWise();
	} else if (index == 4) {
	    return Direction.WEST.getCounterClockWise();
	} else if (index == 5) {
	} else if (index == 6) {
	    return Direction.DOWN;
	}
	return Direction.UP;
    }

}
