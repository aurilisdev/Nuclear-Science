package nuclearscience.datagen.client;

import org.jspecify.annotations.Nullable;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import nuclearscience.NuclearScience;
import nuclearscience.common.block.states.NuclearScienceBlockStates;
import nuclearscience.common.block.states.facing.FacingDirection;
import nuclearscience.common.block.subtype.SubtypeElectromagent;
import nuclearscience.common.block.subtype.SubtypeIrradiatedBlock;
import nuclearscience.common.block.subtype.SubtypeMoltenSaltPipe;
import nuclearscience.common.block.subtype.SubtypeNuclearMachine;
import nuclearscience.common.block.subtype.SubtypeRadiationShielding;
import nuclearscience.common.block.subtype.SubtypeReactorLogisticsCable;
import nuclearscience.registers.NuclearScienceBlocks;
import voltaic.Voltaic;
import voltaic.common.block.states.VoltaicBlockStates;
import voltaic.datagen.utils.client.BaseBlockstateProvider;
import voltaic.datagen.utils.client.model.ModelFile;

public class NuclearScienceBlockStateProvider extends BaseBlockstateProvider {

    private static final Identifier STEEL_CASING = Voltaic.rl("block/steelcasing");

    private static final Direction[] HORIZONTALS = { Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST };

    public NuclearScienceBlockStateProvider(PackOutput output) {
	super(output, NuclearScience.ID);
	models.layeredBlockModels("atomicassembler", "chemicalextractor", "cloudchamber", "electromagneticdiode",
		"fissioninterface", "fissionreactorcore", "fusioninterface", "logisticscontroller",
		"logisticscontrolleron", "msinterface", "nuclearboiler", "radioactiveprocessor",
		"radioactiveprocessoron", "supplymodule", "thermometermodule", "thermometermoduleon");
    }

    // 1.21.4: BaseModelProvider declares getName() abstract, so every provider must
    // supply one.
    @Override
    public String getName() {
	return "Block States: " + modID;
    }

    // 1.21.4: the registration hook was renamed from registerStatesAndModels() to
    // registerModels() by BaseModelProvider.
    @Override
    protected void registerModels() {

	simpleBlock(NuclearScienceBlocks.BLOCKS_RADIATION_SHIELDING.getValue(SubtypeRadiationShielding.base),
		blockLoc("leadlinedblock"), true);
	doorBlockWithRenderType(
		(DoorBlock) NuclearScienceBlocks.BLOCKS_RADIATION_SHIELDING.getValue(SubtypeRadiationShielding.door),
		blockLoc("leadlineddoor_bottom"), blockLoc("leadlineddoor_top"), Voltaic.vanillarl("cutout"));
	glassBlock(NuclearScienceBlocks.BLOCKS_RADIATION_SHIELDING.getValue(SubtypeRadiationShielding.glass),
		blockLoc("leadlinedglass"), true);
	trapdoorBlockWithRenderType(
		(TrapDoorBlock) NuclearScienceBlocks.BLOCKS_RADIATION_SHIELDING
			.getValue(SubtypeRadiationShielding.trapdoor),
		blockLoc("leadlinedtrapdoor"), true, Voltaic.vanillarl("cutout"));

	simpleColumnBlock(NuclearScienceBlocks.BLOCKS_ELECTROMAGENT.getValue(SubtypeElectromagent.electromagnet),
		blockLoc("electromagnet"), blockLoc("electromagnettop"), true);
	glassBlock(NuclearScienceBlocks.BLOCKS_ELECTROMAGENT.getValue(SubtypeElectromagent.electromagneticglass),
		blockLoc("electromagneticglass"), true);
	simpleBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.freezeplug),
		existingBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.freezeplug)),
		true);
	simpleBlockCustomRenderType(NuclearScienceBlocks.BLOCK_PLASMA, blockLoc("plasma"),
		Voltaic.vanillarl("translucent"), true);
	airBlock(NuclearScienceBlocks.BLOCK_RADIOACTIVEAIR, "block/plasma", true);
	simpleBlock(NuclearScienceBlocks.BLOCKS_IRRADIATED.getValue(SubtypeIrradiatedBlock.soil),
		blockLoc("irradiatedblocksoil"), true);
	simpleColumnBlock(NuclearScienceBlocks.BLOCKS_IRRADIATED.getValue(SubtypeIrradiatedBlock.petrifiedwood),
		modLoc("block/irradiatedblockpetrifiedwood"), modLoc("block/irradiatedblockpetrifiedwoodtop"), true);

	Block block = NuclearScienceBlocks.BLOCKS_IRRADIATED.getValue(SubtypeIrradiatedBlock.grass);
	// 26.3: a plain cube() model cannot carry per-face tint indices, and the old
	// mapColor copy no longer tints anything, so the top face is tinted by biome
	// through an explicit elements model plus the grassBlock() source registered in
	// NuclearScienceBlocks.ColorHandlerInternal. The item preview needs its own
	// data-driven tint, since block colour handlers never apply to items.
	ModelFile builder = irradiatedGrassModel(
		name(NuclearScienceBlocks.BLOCKS_IRRADIATED.getValue(SubtypeIrradiatedBlock.grass)));
	models.blockstate(block).variant().model(builder).end();
	blockItem(block, builder);

	JsonObject grassTint = new JsonObject();
	grassTint.addProperty("type", "minecraft:grass");
	grassTint.addProperty("temperature", 0.5);
	grassTint.addProperty("downfall", 1.0);
	JsonArray grassTints = new JsonArray();
	grassTints.add(grassTint);
	models.clientItemTints("irradiatedblockgrass", grassTints);

	simpleBlock(NuclearScienceBlocks.BLOCK_MELTEDREACTOR, existingBlock(NuclearScienceBlocks.BLOCK_MELTEDREACTOR),
		true);
	simpleBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.radioisotopegenerator),
		existingBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE
			.getValue(SubtypeNuclearMachine.radioisotopegenerator)),
		true);
	simpleBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.siren), blockLoc("siren"),
		true);
	simpleBlock(NuclearScienceBlocks.BLOCK_TURBINE, existingBlock(blockLoc("turbinecasing")), false);
	simpleColumnBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.steamfunnel),
		blockLoc("steamfunnelside"), blockLoc("steamfunneltop"), true);
	simpleBlock(NuclearScienceBlocks.BLOCK_ELECTROMAGNETICSWITCH,
		existingBlock(NuclearScienceBlocks.BLOCK_ELECTROMAGNETICSWITCH), true);

	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.atomicassembler),
		existingBlock(
			NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.atomicassembler)),
		false);
	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.chemicalextractor),
		existingBlock(
			NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.chemicalextractor)),
		true);
	simpleBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.fissioncontrolrod),
		existingBlock(
			NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.fissioncontrolrod)),
		false);
	rotatedLeftRightBlock(NuclearScienceBlocks.BLOCK_ELECTORMAGNETICBOOSTER.get(),
		existingBlock(blockLoc("electromagneticbooster")),
		existingBlock(blockLoc("electromagneticboosterleft")),
		existingBlock(blockLoc("electromagneticboosterright")), 90, true);
	horrRotatedLitBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.fuelreprocessor),
		existingBlock(
			NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.fuelreprocessor)),
		existingBlock(blockLoc("fuelreprocessoron")), true);
	horrRotatedLitBlock(
		NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.fusionreactorcore),
		existingBlock(
			NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.fusionreactorcore)),
		existingBlock(blockLoc("fusionreactorcoreon")), true);
	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.gascentrifuge),
		existingBlock(blockLoc("gascentrifugeoutline")), 180, 0, false);
	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.heatexchanger),
		existingBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.heatexchanger)),
		true);
	horrRotatedLitBlock(
		NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.moltensaltsupplier),
		existingBlock(
			NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.moltensaltsupplier)),
		existingBlock(blockLoc("moltensaltsupplieron")), true);
	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.msrfuelpreprocessor),
		existingBlock(
			NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.msrfuelpreprocessor)),
		true);
	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.msreactorcore),
		existingBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.msreactorcore)),
		180, 0, true);
	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.nuclearboiler),
		existingBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.nuclearboiler)),
		180, 0, true);
	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.particleinjector),
		existingBlock(
			NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.particleinjector)),
		180, 0, false);
	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.quantumcapacitor),
		existingBlock(
			NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.quantumcapacitor)),
		true);
	horrRotatedLitBlock(
		NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.radioactiveprocessor),
		existingBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE
			.getValue(SubtypeNuclearMachine.radioactiveprocessor)),
		existingBlock(blockLoc("radioactiveprocessoron")), true);
	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.fissionreactorcore),
		existingBlock(
			NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.fissionreactorcore)),
		true);
	horrRotatedLitBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.teleporter),
		existingBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.teleporter)),
		existingBlock(blockLoc("teleporteron")), true);

	simpleBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.chunkloader),
		existingBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.chunkloader)),
		true);
	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.mscontrolrod),
		existingBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.mscontrolrod)),
		180, 0, false);
	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.cloudchamber),
		existingBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.cloudchamber)),
		0, 0, true);
	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.falloutscrubber),
		existingBlock(blockLoc("falloutscrubberframe")), false);
	horrRotatedLitBlock(
		NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.logisticscontroller),
		existingBlock(
			NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.logisticscontroller)),
		existingBlock(blockLoc("logisticscontrolleron")), true);
	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.supplymodule),
		existingBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.supplymodule)),
		true);
	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.fissioninterface),
		existingBlock(
			NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.fissioninterface)),
		false);
	horrRotatedBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.msinterface),
		existingBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.msinterface)),
		180, 0, false);
	simpleBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.fusioninterface),
		existingBlock(
			NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.fusioninterface)),
		true);

	horrRotatedLitBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.controlrodmodule),
		existingBlock(
			NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.controlrodmodule)),
		existingBlock(blockLoc("controlrodmoduleon")), false);
	horrRotatedLitBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.monitormodule),
		existingBlock(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.monitormodule)),
		existingBlock(blockLoc("monitormoduleon")), true);
	horrRotatedLitBlock(
		NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.thermometermodule),
		existingBlock(
			NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.thermometermodule)),
		existingBlock(blockLoc("thermometermoduleon")), true);
	simpleBlock(NuclearScienceBlocks.BLOCK_ELECTROMAGNETICGATEWAY,
		existingBlock(NuclearScienceBlocks.BLOCK_ELECTROMAGNETICGATEWAY), true);
	horrRotatedBlock(NuclearScienceBlocks.BLOCK_ELECTROMAGNETICDIODE,
		existingBlock(NuclearScienceBlocks.BLOCK_ELECTROMAGNETICDIODE), true);

	genPipes();
	genLogisticsCables();

    }

    private void genPipes() {

	String parent = "parent/";
	String name = "block/pipe/";
	String texture = "pipe/";

	for (SubtypeMoltenSaltPipe pipe : SubtypeMoltenSaltPipe.values()) {
	    wire(
		    //
		    NuclearScienceBlocks.BLOCKS_MOLTENSALTPIPE.getValue(pipe),
		    //
		    models.withExistingParent(name + pipe.tag() + "_none", modLoc(parent + "pipe_none"))
			    .texture("texture", blockLoc(texture + pipe.tag())).texture("particle", "#texture")
			    .renderType("cutout"),
		    //
		    models.withExistingParent(name + pipe.tag() + "_side", modLoc(parent + "pipe_side"))
			    .texture("texture", blockLoc(texture + pipe.tag())).texture("particle", "#texture")
			    .renderType("cutout"),
		    //
		    false);
	}

    }

    private void genLogisticsCables() {

	String parent = "parent/";
	String name = "block/pipe/";
	String texture = "pipe/";

	for (SubtypeReactorLogisticsCable cable : SubtypeReactorLogisticsCable.values()) {
	    wire(
		    //
		    NuclearScienceBlocks.BLOCKS_REACTORLOGISTICSCABLE.getValue(cable),
		    //
		    models.withExistingParent(name + cable.tag() + "_none", modLoc(parent + "logisticscable_none"))
			    .texture("texture", blockLoc(texture + cable.tag() + "_none"))
			    .texture("particle", STEEL_CASING).renderType("cutout"),
		    //
		    models.withExistingParent(name + cable.tag() + "_side", modLoc(parent + "logisticscable_side"))
			    .texture("texture", blockLoc(texture + cable.tag() + "_side"))
			    .texture("particle", STEEL_CASING).renderType("cutout"),
		    //
		    false);
	}

    }

    public @Nullable ModelFile rotatedLeftRightBlock(Block block, ModelFile none, ModelFile left, ModelFile right,
	    boolean registerItem) {
	return rotatedLeftRightBlock(block, none, left, right, 0, registerItem);
    }

    public @Nullable ModelFile rotatedLeftRightBlock(Block block, ModelFile none, ModelFile left, ModelFile right,
	    int rotationOffset, boolean registerItem) {
	FacingDirection[] sides = { FacingDirection.NONE, FacingDirection.LEFT, FacingDirection.RIGHT };
	ModelFile[] sideModels = { none, left, right };

	// 1.21.1 rotated NORTH/EAST/SOUTH/WEST by 270/0/90/180 plus the offset. That is
	// exactly toYRot() + 90, so the mapping is expressed rather than tabulated.
	for (int side = 0; side < sideModels.length; side++)
	    for (Direction facing : HORIZONTALS) {
		models.blockstate(block).variant()//
			.with(VoltaicBlockStates.FACING, facing)//
			.with(NuclearScienceBlockStates.FACINGDIRECTION, sides[side])//
			.model(sideModels[side])//
			.rotationY((((int) facing.toYRot()) + 90 + rotationOffset) % 360)//
			.end();
	    }

	if (registerItem)
	    return blockItem(block, none);
	return null;

    }

    // ---------------------------------------------------------------- 1.21.4 local
    // helpers

    /**
     * A six-face cube parented to {@code minecraft:block/cube}. 1.21.1 spelled this
     * {@code models().cube(name, down, up, north, south, east, west)}; Volt has no
     * equivalent, so Electrodynamics and Nuclear Science each keep a private copy.
     */
    @SuppressWarnings("unused")
    private ModelFile cube(String name, Identifier down, Identifier up, Identifier north, Identifier south,
	    Identifier east, Identifier west) {
	return models.withExistingParent(name, models.mcLoc("block/cube"))//
		.texture("down", down)//
		.texture("up", up)//
		.texture("north", north)//
		.texture("south", south)//
		.texture("east", east)//
		.texture("west", west);
    }

    /**
     * The irradiated grass block as a vanilla-style {@code elements} model parented
     * to {@code minecraft:block/block}, shaped like vanilla's own grass_block: one
     * full cube whose up face carries {@code tintindex: 0}. MC 26.3 only tints a
     * face when the model declares an index and the block has a registered
     * BlockTintSource list, so this pairs with
     * NuclearScienceBlocks.ColorHandlerInternal registering grassBlock(). The sides
     * keep their pre-drawn fringe texture and stay untinted.
     */
    private ModelFile irradiatedGrassModel(String name) {
	Identifier down = modLoc("block/irradiatedblocksoil");
	Identifier up = modLoc("block/irradiatedblockgrass");
	Identifier side = modLoc("block/irradiatedblockgrassside");

	JsonArray elements = new JsonArray();
	JsonObject faces = new JsonObject();
	faces.add("down", cubeFace("down", "#down"));
	faces.add("east", cubeFace("east", "#east"));
	faces.add("north", cubeFace("north", "#north"));
	faces.add("south", cubeFace("south", "#south"));
	JsonObject upFace = cubeFace("up", "#up");
	upFace.addProperty("tintindex", 0);
	faces.add("up", upFace);
	faces.add("west", cubeFace("west", "#west"));

	JsonArray from = new JsonArray();
	JsonArray to = new JsonArray();
	for (int axis = 0; axis < 3; axis++) {
	    from.add(0);
	    to.add(16);
	}

	JsonObject element = new JsonObject();
	element.add("faces", faces);
	element.add("from", from);
	element.add("to", to);
	elements.add(element);

	return models.withExistingParent(name, models.mcLoc("block/block"))//
		.texture("down", down)//
		.texture("up", up)//
		.texture("north", side)//
		.texture("south", side)//
		.texture("east", side)//
		.texture("west", side)//
		.texture("particle", down)//
		.property("elements", elements);
    }

    /**
     * A single full-face cube side: uv covering the whole texture, that face
     * culled.
     */
    private static JsonObject cubeFace(String face, String slot) {
	JsonArray uv = new JsonArray();
	uv.add(0);
	uv.add(0);
	uv.add(16);
	uv.add(16);

	JsonObject json = new JsonObject();
	json.add("uv", uv);
	json.addProperty("texture", slot);
	json.addProperty("cullface", face);
	return json;
    }

    /**
     * Door models and blockstate, reproducing 1.21.1's
     * {@code doorBlockWithRenderType} byte for byte: eight parented models named
     * {@code <base>_{bottom,top}_{left,right}{,_open}} plus one variant per state
     * with {@code POWERED} excluded.
     */
    private void doorBlockWithRenderType(DoorBlock block, Identifier bottom, Identifier top, Identifier renderType) {
	String base = key(block).toString();

	ModelFile bottomLeft = doorModel(base + "_bottom_left", "door_bottom_left", bottom, top, renderType);
	ModelFile bottomLeftOpen = doorModel(base + "_bottom_left_open", "door_bottom_left_open", bottom, top,
		renderType);
	ModelFile bottomRight = doorModel(base + "_bottom_right", "door_bottom_right", bottom, top, renderType);
	ModelFile bottomRightOpen = doorModel(base + "_bottom_right_open", "door_bottom_right_open", bottom, top,
		renderType);
	ModelFile topLeft = doorModel(base + "_top_left", "door_top_left", bottom, top, renderType);
	ModelFile topLeftOpen = doorModel(base + "_top_left_open", "door_top_left_open", bottom, top, renderType);
	ModelFile topRight = doorModel(base + "_top_right", "door_top_right", bottom, top, renderType);
	ModelFile topRightOpen = doorModel(base + "_top_right_open", "door_top_right_open", bottom, top, renderType);

	for (Direction facing : HORIZONTALS)
	    for (DoubleBlockHalf half : DoubleBlockHalf.values())
		for (DoorHingeSide hinge : DoorHingeSide.values())
		    for (boolean open : new boolean[] { false, true }) {
			int yRot = ((int) facing.toYRot()) + 90;
			boolean right = hinge == DoorHingeSide.RIGHT;
			if (open)
			    yRot += 90;
			if (right && open)
			    yRot += 180;
			yRot %= 360;

			boolean lower = half == DoubleBlockHalf.LOWER;
			ModelFile model = !lower
				? (right ? (open ? topRightOpen : topRight) : (open ? topLeftOpen : topLeft))
				: (right ? (open ? bottomRightOpen : bottomRight)
					: (open ? bottomLeftOpen : bottomLeft));

			models.blockstate(block).variant()//
				.with(DoorBlock.FACING, facing)//
				.with(DoorBlock.HALF, half)//
				.with(DoorBlock.HINGE, hinge)//
				.with(DoorBlock.OPEN, open)//
				.model(model)//
				.rotationY(yRot)//
				.end();
		    }
    }

    private ModelFile doorModel(String name, String parent, Identifier bottom, Identifier top, Identifier renderType) {
	return models.withExistingParent(name, models.mcLoc("block/" + parent))//
		.texture("bottom", bottom)//
		.texture("top", top)//
		.renderType(renderType);
    }

    /**
     * Trapdoor models and blockstate, reproducing 1.21.1's
     * {@code trapdoorBlockWithRenderType} byte for byte. Nuclear Science only uses
     * the orientable variants, whose parents are the vanilla
     * {@code template_orientable_trapdoor_*} templates.
     */
    private void trapdoorBlockWithRenderType(TrapDoorBlock block, Identifier texture, boolean orientable,
	    Identifier renderType) {
	String base = key(block).toString();
	String prefix = orientable ? "template_orientable_trapdoor_" : "trapdoor_";

	ModelFile bottom = trapdoorModel(base + "_bottom", prefix + "bottom", texture, renderType);
	ModelFile top = trapdoorModel(base + "_top", prefix + "top", texture, renderType);
	ModelFile open = trapdoorModel(base + "_open", prefix + "open", texture, renderType);

	for (Direction facing : HORIZONTALS)
	    for (Half half : Half.values())
		for (boolean isOpen : new boolean[] { false, true }) {
		    int xRot = 0;
		    int yRot = ((int) facing.toYRot()) + 180;
		    if (orientable && isOpen && half == Half.TOP) {
			xRot += 180;
			yRot += 180;
		    }
		    if (!orientable && !isOpen)
			yRot = 0;
		    yRot %= 360;

		    ModelFile model = isOpen ? open : (half == Half.TOP ? top : bottom);

		    models.blockstate(block).variant()//
			    .with(TrapDoorBlock.FACING, facing)//
			    .with(TrapDoorBlock.HALF, half)//
			    .with(TrapDoorBlock.OPEN, isOpen)//
			    .model(model)//
			    .rotationX(xRot)//
			    .rotationY(yRot)//
			    .end();
		}
    }

    private ModelFile trapdoorModel(String name, String parent, Identifier texture, Identifier renderType) {
	return models.withExistingParent(name, models.mcLoc("block/" + parent))//
		.texture("texture", texture)//
		.renderType(renderType);
    }

}
