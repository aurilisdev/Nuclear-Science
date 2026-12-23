package nuclearscience.client;

import java.util.HashMap;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterStandalone;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import nuclearscience.NuclearScience;
import nuclearscience.client.guidebook.ModuleNuclearScience;
import nuclearscience.client.model.SimpleModelStandalone;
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
import nuclearscience.registers.NuclearScienceItems;
import nuclearscience.registers.NuclearScienceMenuTypes;
import nuclearscience.registers.NuclearScienceParticles;
import nuclearscience.registers.NuclearScienceTiles;
import voltaic.client.VoltaicClientRegister;
import voltaic.client.guidebook.ScreenGuidebook;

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

    public static final Identifier TEXTURE_FUELCELL = NuclearScience.rl("block/custom/fuelcell");
    public static final Identifier TEXTURE_GATEWAYLASER = NuclearScience.rl("block/custom/gatewaylaser");

    private static final HashMap<Identifier, TextureAtlasSprite> CACHED_TEXTUREATLASSPRITES = new HashMap<>();
    private static final List<Identifier> CUSTOM_TEXTURES = List.of(TEXTURE_FUELCELL, TEXTURE_GATEWAYLASER);

    // MC 26.4: the registration events for menu screens, particle providers and
    // entity/BER renderers were removed;
    // these deferred registers replace them and are bound to the mod bus from the
    // NuclearScience constructor.
    private static final DependentDeferredRegister.MenuScreen MENUS = DependentDeferredRegister
	    .createMenuScreens(NuclearScience.ID);
    private static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS = DependentDeferredRegister
	    .createEntityRenderers(NuclearScience.ID);
    private static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS = DependentDeferredRegister
	    .createBlockEntityRenderers(NuclearScience.ID);
    private static final DependentDeferredRegister.ParticleProviders PARTICLE_PROVIDERS = DependentDeferredRegister
	    .createParticleProviders(NuclearScience.ID);

    public static void registerClientRegistries(IEventBus bus) {
	MENUS.register(bus);
	ENTITY_RENDERERS.register(bus);
	BLOCK_ENTITY_RENDERERS.register(bus);
	PARTICLE_PROVIDERS.register(bus);

	registerScreens();
	registerEntityRenderers();
	registerBlockEntityRenderers();
	registerParticleProviders();
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
	event.enqueueWork(NuclearScienceClientRegister::setup);
    }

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
		new SimpleModelStandalone(NuclearScience.rl("block/gascentrifugecenter")));
	event.register(MODEL_TURBINECASING, new SimpleModelStandalone(NuclearScience.rl("block/turbinecasing")));
	event.register(MODEL_TURBINEROTORLAYER,
		new SimpleModelStandalone(NuclearScience.rl("block/turbinerotorlayer")));
	event.register(MODEL_FISSIONCONTROLROD_ROD,
		new SimpleModelStandalone(NuclearScience.rl("block/fissioncontrolrodrod")));
	event.register(MODEL_MSCONTROLROD_ROD, new SimpleModelStandalone(NuclearScience.rl("block/mscontrolrodrod")));
	event.register(MODEL_FALLOUTSCRUBBER_FAN,
		new SimpleModelStandalone(NuclearScience.rl("block/falloutscrubberfan")));
	event.register(MODEL_CONTROLRODMODULE_ROD,
		new SimpleModelStandalone(NuclearScience.rl("block/controlrodmodulerod")));
	event.register(MODEL_FISSIONINTERFACE_ROD,
		new SimpleModelStandalone(NuclearScience.rl("block/fissioninterfacerods")));
    }

    private static void registerScreens() {
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_GASCENTRIFUGE, ScreenGasCentrifuge::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_NUCLEARBOILER, ScreenNuclearBoiler::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_CHEMICALEXTRACTOR, ScreenChemicalExtractor::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_RADIOISOTOPEGENERATOR, ScreenRadioisotopeGenerator::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_FREEZEPLUG, ScreenFreezePlug::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_REACTORCORE, ScreenFissionReactorCore::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_PARTICLEINJECTOR, ScreenParticleInjector::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_QUANTUMTUNNEL, ScreenQuantumTunnel::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_MSRFUELPREPROCESSOR, ScreenMSRFuelPreProcessor::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_RADIOACTIVEPROCESSOR, ScreenRadioactiveProcessor::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_MSRREACTORCORE, ScreenMSReactorCore::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_MOLTENSALTSUPPLIER, ScreenMoltenSaltSupplier::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_ATOMICASSEMBLER, ScreenAtomicAssembler::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_TELEPORTER, ScreenTeleporter::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_CLOUDCHAMBER, ScreenCloudChamber::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_FALLOUTSCRUBBER, ScreenFalloutScrubber::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_SUPPLYMODULE, ScreenSupplyModule::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_CONTROLRODMODULE, ScreenControlRodModule::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_MONITORMODULE, ScreenMonitorModule::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_THERMOMETERMODULE, ScreenThermometerModule::new);
	MENUS.registerScreen(NuclearScienceMenuTypes.CONTAINER_ELECTROMAGNETICGATEWAY,
		ScreenElectromagneticGateway::new);
    }

    private static void registerEntityRenderers() {
	ENTITY_RENDERERS.registerRenderer(NuclearScienceEntities.ENTITY_PARTICLE, RenderParticle::new);
    }

    private static void registerBlockEntityRenderers() {
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_GASCENTRIFUGE, RenderGasCentrifuge::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_CHEMICALEXTRACTOR,
		RenderChemicalExtractor::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_CHEMICALBOILER, RenderNuclearBoiler::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_TURBINE, RenderTurbine::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_REACTORCORE, RenderFissionReactorCore::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_FUSIONREACTORCORE,
		RenderFusionReactorCore::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_QUANTUMCAPACITOR, RenderQuantumTunnel::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_TELEPORTER, RenderTeleporter::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_FISSIONCONTROLROD,
		RenderFissionControlRod::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_MSCONTROLROD, RenderMSControlRod::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_ATOMICASSEMBLER, RenderAtomicAssembler::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_RADIOACTIVEPROCESSOR,
		RenderRadioactiveProcessor::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_CLOUDCHAMBER, RenderCloudChamber::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_FALLOUTSCRUBBER, RenderFalloutScrubber::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_CONTROLRODMODULE, RenderControlRodModule::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_FISSIONINTERFACE, RenderFissionInterface::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_MSINTERFACE, RenderMSInterface::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_FUSIONINTERFACE, RenderFusionInterface::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_THERMOMETERMODULE,
		RenderThermometerModule::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_MONITORMODULE, RenderMonitorModule::new);
	BLOCK_ENTITY_RENDERERS.registerRenderer(NuclearScienceTiles.TILE_ELECTROMAGNETICGATEWAY,
		RenderElectromagneticGateway::new);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
	// 1.21.4: Item.getArmorTexture(...) was removed, so the hazmat suit textures
	// are
	// bound here instead. The suit uses the humanoid model, so no model swap is
	// needed.
	event.registerItem(new IClientItemExtensions() {
	    @Override
	    public @Nullable Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, Identifier _default) {
		return ((ItemHazmatArmor) stack.getItem()).getHazmatArmorTexture();
	    }
	}, NuclearScienceItems.ITEM_HAZMATHELMET, NuclearScienceItems.ITEM_HAZMATPLATE,
		NuclearScienceItems.ITEM_HAZMATLEGS, NuclearScienceItems.ITEM_HAZMATBOOTS);

	event.registerItem(new IClientItemExtensions() {
	    @Override
	    public @Nullable Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type,
		    EquipmentClientInfo.Layer layer, Identifier _default) {
		return ((ItemHazmatArmor) stack.getItem()).getHazmatArmorTexture();
	    }
	}, NuclearScienceItems.ITEM_REINFORCEDHAZMATHELMET, NuclearScienceItems.ITEM_REINFORCEDHAZMATPLATE,
		NuclearScienceItems.ITEM_REINFORCEDHAZMATLEGS, NuclearScienceItems.ITEM_REINFORCEDHAZMATBOOTS);
    }

    private static void registerParticleProviders() {
	PARTICLE_PROVIDERS.registerSpriteRegistration(NuclearScienceParticles.PARTICLE_SMOKE,
		ParticleSmoke.Factory::new);
    }

    @SubscribeEvent
    public static void cacheCustomTextureAtlases(TextureAtlasStitchedEvent event) {
	if (event.getAtlas().location().equals(TextureAtlas.LOCATION_BLOCKS)) {
	    CACHED_TEXTUREATLASSPRITES.clear();
	    for (Identifier loc : CUSTOM_TEXTURES) {
		NuclearScienceClientRegister.CACHED_TEXTUREATLASSPRITES.put(loc, event.getAtlas().getSprite(loc));
	    }
	}
    }

    public static TextureAtlasSprite getSprite(Identifier sprite) {
	return CACHED_TEXTUREATLASSPRITES.getOrDefault(sprite, VoltaicClientRegister.whiteSprite());
    }

}
