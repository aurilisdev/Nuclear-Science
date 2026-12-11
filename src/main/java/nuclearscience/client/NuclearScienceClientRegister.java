package nuclearscience.client;

import java.util.HashMap;
import java.util.List;

import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterStandalone;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import nuclearscience.NuclearScience;
import nuclearscience.client.guidebook.ModuleNuclearScience;
import nuclearscience.client.particle.smoke.ParticleSmoke;
import nuclearscience.client.render.entity.RenderParticle;
import nuclearscience.client.render.tile.CherenkovCoolant;
import nuclearscience.client.render.tile.RenderAtomicAssembler;
import nuclearscience.client.render.tile.RenderChemicalExtractor;
import nuclearscience.client.render.tile.RenderCloudChamber;
import nuclearscience.client.render.tile.RenderControlRodModule;
import nuclearscience.client.render.tile.RenderElectromagneticGateway;
import nuclearscience.client.render.tile.RenderFalloutScrubber;
import nuclearscience.client.render.tile.RenderFissionControlRod;
import nuclearscience.client.render.tile.RenderFissionInterface;
import nuclearscience.client.render.tile.RenderFissionReactorCore;
import nuclearscience.client.render.tile.RenderFusionInterface;
import nuclearscience.client.render.tile.RenderFusionReactorCore;
import nuclearscience.client.render.tile.RenderGasCentrifuge;
import nuclearscience.client.render.tile.RenderMSControlRod;
import nuclearscience.client.render.tile.RenderMSInterface;
import nuclearscience.client.render.tile.RenderMonitorModule;
import nuclearscience.client.render.tile.RenderNuclearBoiler;
import nuclearscience.client.render.tile.RenderQuantumTunnel;
import nuclearscience.client.render.tile.RenderRadioactiveProcessor;
import nuclearscience.client.render.tile.RenderTeleporter;
import nuclearscience.client.render.tile.RenderThermometerModule;
import nuclearscience.client.render.tile.RenderTurbine;
import nuclearscience.client.screen.ScreenAtomicAssembler;
import nuclearscience.client.screen.ScreenChemicalExtractor;
import nuclearscience.client.screen.ScreenCloudChamber;
import nuclearscience.client.screen.ScreenControlRodModule;
import nuclearscience.client.screen.ScreenElectromagneticGateway;
import nuclearscience.client.screen.ScreenFalloutScrubber;
import nuclearscience.client.screen.ScreenFissionReactorCore;
import nuclearscience.client.screen.ScreenFreezePlug;
import nuclearscience.client.screen.ScreenGasCentrifuge;
import nuclearscience.client.screen.ScreenMSRFuelPreProcessor;
import nuclearscience.client.screen.ScreenMSReactorCore;
import nuclearscience.client.screen.ScreenMoltenSaltSupplier;
import nuclearscience.client.screen.ScreenMonitorModule;
import nuclearscience.client.screen.ScreenNuclearBoiler;
import nuclearscience.client.screen.ScreenParticleInjector;
import nuclearscience.client.screen.ScreenQuantumTunnel;
import nuclearscience.client.screen.ScreenRadioactiveProcessor;
import nuclearscience.client.screen.ScreenRadioisotopeGenerator;
import nuclearscience.client.screen.ScreenSupplyModule;
import nuclearscience.client.screen.ScreenTeleporter;
import nuclearscience.client.screen.ScreenThermometerModule;
import nuclearscience.common.item.ItemHazmatArmor;
import nuclearscience.registers.NuclearScienceEntities;
import nuclearscience.registers.NuclearScienceFluids;
import nuclearscience.registers.NuclearScienceItems;
import nuclearscience.registers.NuclearScienceMenuTypes;
import nuclearscience.registers.NuclearScienceParticles;
import nuclearscience.registers.NuclearScienceTiles;
import voltaic.client.VoltaicClientRegister;
import voltaic.client.guidebook.ScreenGuidebook;
import voltaic.client.misc.SWBFClientExtensions;
import voltaic.common.fluid.SimpleWaterBasedFluidType;

@EventBusSubscriber(modid = NuclearScience.ID, value = { Dist.CLIENT })
public class NuclearScienceClientRegister {

    // Decorative models that no blockstate refers to. MC 1.21.5 compares
    // StandaloneModelKey by
    // identity rather than by id, so these fields have to be the very instances
    // used both for
    // registration and for lookup - rebuilding one at the call site silently
    // resolves to nothing.
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_GASCENTRIFUGECENTER = new StandaloneModelKey<>(
	    () -> NuclearScience.rl("block/gascentrifugecenter").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_TURBINECASING = new StandaloneModelKey<>(
	    () -> NuclearScience.rl("block/turbinecasing").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_TURBINEROTORLAYER = new StandaloneModelKey<>(
	    () -> NuclearScience.rl("block/turbinerotorlayer").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_FISSIONCONTROLROD_ROD = new StandaloneModelKey<>(
	    () -> NuclearScience.rl("block/fissioncontrolrodrod").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_MSCONTROLROD_ROD = new StandaloneModelKey<>(
	    () -> NuclearScience.rl("block/mscontrolrodrod").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_FALLOUTSCRUBBER_FAN = new StandaloneModelKey<>(
	    () -> NuclearScience.rl("block/falloutscrubberfan").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_CONTROLRODMODULE_ROD = new StandaloneModelKey<>(
	    () -> NuclearScience.rl("block/controlrodmodulerod").toString());
    public static final StandaloneModelKey<SimpleModelWrapper> MODEL_FISSIONINTERFACE_ROD = new StandaloneModelKey<>(
	    () -> NuclearScience.rl("block/fissioninterfacerods").toString());

    public static final ResourceLocation TEXTURE_JEIBLACKHOLE = NuclearScience
	    .rl("block/custom/particleaccelerator_dmblackhole");
    public static final ResourceLocation TEXTURE_FUELCELL = NuclearScience.rl("block/custom/fuelcell");
    public static final ResourceLocation TEXTURE_GATEWAYLASER = NuclearScience.rl("block/custom/gatewaylaser");

    private static final HashMap<ResourceLocation, TextureAtlasSprite> CACHED_TEXTUREATLASSPRITES = new HashMap<>();
    private static final List<ResourceLocation> CUSTOM_TEXTURES = List.of(TEXTURE_FUELCELL, TEXTURE_GATEWAYLASER);

    public static void setup() {

	NuclearScienceClientEvents.init();
	ScreenGuidebook.addGuidebookModule(new ModuleNuclearScience());
    }

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
	CherenkovCoolant.register(event);
    }

    @SubscribeEvent
    public static void onModelEvent(RegisterStandalone event) {
	event.register(MODEL_GASCENTRIFUGECENTER,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(NuclearScience.rl("block/gascentrifugecenter")));
	event.register(MODEL_TURBINECASING,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(NuclearScience.rl("block/turbinecasing")));
	event.register(MODEL_TURBINEROTORLAYER,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(NuclearScience.rl("block/turbinerotorlayer")));
	event.register(MODEL_FISSIONCONTROLROD_ROD,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(NuclearScience.rl("block/fissioncontrolrodrod")));
	event.register(MODEL_MSCONTROLROD_ROD,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(NuclearScience.rl("block/mscontrolrodrod")));
	event.register(MODEL_FALLOUTSCRUBBER_FAN,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(NuclearScience.rl("block/falloutscrubberfan")));
	event.register(MODEL_CONTROLRODMODULE_ROD,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(NuclearScience.rl("block/controlrodmodulerod")));
	event.register(MODEL_FISSIONINTERFACE_ROD,
		SimpleUnbakedStandaloneModel.simpleModelWrapper(NuclearScience.rl("block/fissioninterfacerods")));
    }

    @SubscribeEvent
    public static void registerMenus(RegisterMenuScreensEvent event) {
	event.register(NuclearScienceMenuTypes.CONTAINER_GASCENTRIFUGE.get(), ScreenGasCentrifuge::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_NUCLEARBOILER.get(), ScreenNuclearBoiler::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_CHEMICALEXTRACTOR.get(), ScreenChemicalExtractor::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_RADIOISOTOPEGENERATOR.get(), ScreenRadioisotopeGenerator::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_FREEZEPLUG.get(), ScreenFreezePlug::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_REACTORCORE.get(), ScreenFissionReactorCore::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_PARTICLEINJECTOR.get(), ScreenParticleInjector::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_QUANTUMTUNNEL.get(), ScreenQuantumTunnel::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_MSRFUELPREPROCESSOR.get(), ScreenMSRFuelPreProcessor::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_RADIOACTIVEPROCESSOR.get(), ScreenRadioactiveProcessor::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_MSRREACTORCORE.get(), ScreenMSReactorCore::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_MOLTENSALTSUPPLIER.get(), ScreenMoltenSaltSupplier::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_ATOMICASSEMBLER.get(), ScreenAtomicAssembler::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_TELEPORTER.get(), ScreenTeleporter::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_CLOUDCHAMBER.get(), ScreenCloudChamber::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_FALLOUTSCRUBBER.get(), ScreenFalloutScrubber::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_SUPPLYMODULE.get(), ScreenSupplyModule::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_CONTROLRODMODULE.get(), ScreenControlRodModule::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_MONITORMODULE.get(), ScreenMonitorModule::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_THERMOMETERMODULE.get(), ScreenThermometerModule::new);
	event.register(NuclearScienceMenuTypes.CONTAINER_ELECTROMAGNETICGATEWAY.get(),
		ScreenElectromagneticGateway::new);
    }

    @SubscribeEvent
    public static void registerEntities(EntityRenderersEvent.RegisterRenderers event) {
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_GASCENTRIFUGE.get(), RenderGasCentrifuge::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_CHEMICALEXTRACTOR.get(),
		RenderChemicalExtractor::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_CHEMICALBOILER.get(), RenderNuclearBoiler::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_TURBINE.get(), RenderTurbine::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_REACTORCORE.get(), RenderFissionReactorCore::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_FUSIONREACTORCORE.get(),
		RenderFusionReactorCore::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_QUANTUMCAPACITOR.get(), RenderQuantumTunnel::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_TELEPORTER.get(), RenderTeleporter::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_FISSIONCONTROLROD.get(),
		RenderFissionControlRod::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_MSCONTROLROD.get(), RenderMSControlRod::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_ATOMICASSEMBLER.get(), RenderAtomicAssembler::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_RADIOACTIVEPROCESSOR.get(),
		RenderRadioactiveProcessor::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_CLOUDCHAMBER.get(), RenderCloudChamber::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_FALLOUTSCRUBBER.get(), RenderFalloutScrubber::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_CONTROLRODMODULE.get(), RenderControlRodModule::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_FISSIONINTERFACE.get(), RenderFissionInterface::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_MSINTERFACE.get(), RenderMSInterface::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_FUSIONINTERFACE.get(), RenderFusionInterface::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_THERMOMETERMODULE.get(),
		RenderThermometerModule::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_MONITORMODULE.get(), RenderMonitorModule::new);
	event.registerBlockEntityRenderer(NuclearScienceTiles.TILE_ELECTROMAGNETICGATEWAY.get(),
		RenderElectromagneticGateway::new);

	event.registerEntityRenderer(NuclearScienceEntities.ENTITY_PARTICLE.get(), RenderParticle::new);

    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
	// 1.21.4: Item.getArmorTexture(...) was removed, so the hazmat suit textures
	// are
	// bound here instead. The suit uses the humanoid model, so no model swap is
	// needed.
	event.registerItem(new IClientItemExtensions() {
	    @Override
	    public ResourceLocation getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, ResourceLocation _default) {
		return ((ItemHazmatArmor) stack.getItem()).getHazmatArmorTexture();
	    }
	}, NuclearScienceItems.ITEM_HAZMATHELMET, NuclearScienceItems.ITEM_HAZMATPLATE,
		NuclearScienceItems.ITEM_HAZMATLEGS, NuclearScienceItems.ITEM_HAZMATBOOTS);

	event.registerItem(new IClientItemExtensions() {
	    @Override
	    public ResourceLocation getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, ResourceLocation _default) {
		return ((ItemHazmatArmor) stack.getItem()).getHazmatArmorTexture();
	    }
	}, NuclearScienceItems.ITEM_REINFORCEDHAZMATHELMET, NuclearScienceItems.ITEM_REINFORCEDHAZMATPLATE,
		NuclearScienceItems.ITEM_REINFORCEDHAZMATLEGS, NuclearScienceItems.ITEM_REINFORCEDHAZMATBOOTS);

	NuclearScienceFluids.FLUIDS.getEntries().forEach(fluid -> {
	    event.registerFluidType(new SWBFClientExtensions((SimpleWaterBasedFluidType) fluid.get().getFluidType()),
		    fluid.get().getFluidType());
	});

    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
	event.registerSpriteSet(NuclearScienceParticles.PARTICLE_SMOKE.get(), ParticleSmoke.Factory::new);
    }

    @SubscribeEvent
    public static void cacheCustomTextureAtlases(TextureAtlasStitchedEvent event) {
	if (event.getAtlas().location().equals(TextureAtlas.LOCATION_BLOCKS)) {
	    CACHED_TEXTUREATLASSPRITES.clear();
	    for (ResourceLocation loc : CUSTOM_TEXTURES) {
		NuclearScienceClientRegister.CACHED_TEXTUREATLASSPRITES.put(loc, event.getAtlas().getSprite(loc));
	    }
	}
    }

    public static TextureAtlasSprite getSprite(ResourceLocation sprite) {
	return CACHED_TEXTUREATLASSPRITES.getOrDefault(sprite, VoltaicClientRegister.whiteSprite());
    }

}
