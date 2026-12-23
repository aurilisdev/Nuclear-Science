package nuclearscience;

import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import nuclearscience.client.NuclearScienceClientRegister;
import nuclearscience.common.block.states.NuclearScienceBlockStates;
import nuclearscience.common.block.voxelshapes.NuclearScienceVoxelShapes;
import nuclearscience.common.reloadlistener.AtomicAssemblerBlacklistRegister;
import nuclearscience.common.reloadlistener.AtomicAssemblerWhitelistRegister;
import nuclearscience.common.settings.NuclearConfig;
import nuclearscience.common.tags.NuclearScienceTags;
import nuclearscience.registers.NuclearScienceRecipies;
import nuclearscience.registers.UnifiedNuclearScienceRegister;

@Mod(NuclearScience.ID)
@EventBusSubscriber(modid = NuclearScience.ID)
public final class NuclearScience {

    public static final String ID = "nuclearscience";
    public static final String NAME = "Nuclear Science";

    public NuclearScience(IEventBus bus, ModContainer container) {
	// 26.3: COMMON removed; LOCAL keeps both-sides loading without sync. Historical
	// filename preserved on purpose.
	container.registerConfig(ModConfig.Type.LOCAL, NuclearConfig.getInstance().SPEC, "nuclearscience-local.toml");
	if (FMLEnvironment.getDist() == Dist.CLIENT) {
	    container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
	}
	NuclearScienceBlockStates.init();
	NuclearScienceVoxelShapes.init();
	UnifiedNuclearScienceRegister.register(bus);
	// MC 26.4: menu screens, particle providers and entity/BER renderers are
	// deferred registers that must bind while mod construction runs.
	if (FMLEnvironment.getDist() == Dist.CLIENT) {
	    NuclearScienceClientRegister.registerClientRegistries(bus);
	}
    }

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
	NuclearScienceTags.init();
	AtomicAssemblerBlacklistRegister.INSTANCE = new AtomicAssemblerBlacklistRegister().subscribeAsSyncable();
	AtomicAssemblerWhitelistRegister.INSTANCE = new AtomicAssemblerWhitelistRegister().subscribeAsSyncable();

    }

    // 1.21.4: the server only syncs recipes of types explicitly requested here
    // (JEI only asks for vanilla types), so without this none of our recipe
    // types reach the client-side RecipeMap used by JEI categories
    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
	for (var holder : NuclearScienceRecipies.RECIPE_TYPES.getEntries()) {
	    event.sendRecipes(holder.get());
	}
    }

    public static final Identifier rl(String path) {
	return Identifier.fromNamespaceAndPath(NuclearScience.ID, path);
    }

}
