package nuclearscience.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import nuclearscience.NuclearScience;
import nuclearscience.datagen.client.NuclearScienceBlockStateProvider;
import nuclearscience.datagen.client.NuclearScienceItemModelsProvider;
import nuclearscience.datagen.client.NuclearScienceLangKeyProvider;
import nuclearscience.datagen.client.NuclearScienceSoundProvider;
import nuclearscience.datagen.server.AtomicAssemblerBlacklistProvider;
import nuclearscience.datagen.server.NuclearScienceLootTablesProvider;
import nuclearscience.datagen.server.radiation.NuclearScienceRadiationShieldingProvider;
import nuclearscience.datagen.server.radiation.NuclearScienceRadioactiveFluidsProvider;
import nuclearscience.datagen.server.radiation.NuclearScienceRadioactiveGasesProvider;
import nuclearscience.datagen.server.radiation.NuclearScienceRadioactiveItemsProvider;
import nuclearscience.datagen.server.recipe.NuclearScienceRecipeProvider;
import nuclearscience.datagen.server.tags.NuclearScienceTagsProvider;
import nuclearscience.registers.NuclearScienceDamageTypes;
import voltaic.datagen.utils.client.BaseLangKeyProvider;

/**
 * MC 26.3 port (mirrors electrodynamics.datagen.DataGenerators): registry
 * entries that used to go through a local DatapackBuiltinEntriesProvider +
 * RegistrySetBuilder are now contributed to the shared datagen pipeline via
 * GatherDataRegistryEntriesEvent on the mod bus; the gatherer routes each
 * registry to the right layer automatically. Only the mods passed with '--mod'
 * at runtime get their entries generated. Recipes hang off the recipe(...) hook
 * (RecipeProvider is no longer a DataProvider) and block loot tables off the
 * lootTable(...) hook with the BLOCK param set. Client assets and the tag
 * providers still run from GatherDataEvent.Client in one clientData run, as
 * before.
 */
@EventBusSubscriber(modid = NuclearScience.ID, value = Dist.CLIENT)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherDataRegistryEntries(GatherDataRegistryEntriesEvent event) {
	event.add(Registries.DAMAGE_TYPE, NuclearScienceDamageTypes::registerTypes)
		//
		.lootTable(new LootTableProvider.SubProviderEntry(NuclearScienceLootTablesProvider::new,
			LootContextParamSets.BLOCK))
		//
		.recipe(NuclearScienceRecipeProvider::new);
    }

    /**
     * MC 26.3: event.getLookupProvider() is gone; the reloadable lookup chain
     * resolves the world registries too, so this one future covers the tag
     * providers. DataGenComponents.bindDefaultComponents is no longer needed - like
     * Voltaic's and Electrodynamics' ports, the gatherer pipeline binds item
     * defaults itself; if "Components not bound yet" ever resurfaces during
     * runData, re-wrap this future instead of the old getLookupProvider() one.
     */
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
	// MC 26.4: providers are registered through factory lambdas; each factory
	// receives
	// the mod-bound PackOutput, so no output is held here any more. The reloadable
	// lookup
	// chain resolves the world registries too, so this one future covers the tag
	// providers. DataGenComponents.bindDefaultComponents is no longer needed - like
	// Voltaic's and Electrodynamics' ports, the gatherer pipeline binds item
	// defaults
	// itself; if "Components not bound yet" ever resurfaces during runData, re-wrap
	// this
	// future instead of the old getLookupProvider() one.
	CompletableFuture<HolderLookup.Provider> lookupProvider = event.registries();

	// --- server data (generated from the same clientData run) ---

	event.addProvider(output -> new NuclearScienceRadioactiveItemsProvider(output));
	event.addProvider(output -> new NuclearScienceRadioactiveGasesProvider(output));
	event.addProvider(output -> new NuclearScienceRadioactiveFluidsProvider(output));
	event.addProvider(output -> new NuclearScienceRadiationShieldingProvider(output));
	event.addProvider(output -> new AtomicAssemblerBlacklistProvider(output));

	NuclearScienceTagsProvider.addTagProviders(event, lookupProvider);

	// --- client assets ---

	event.addProvider(output -> new NuclearScienceBlockStateProvider(output));
	event.addProvider(output -> new NuclearScienceItemModelsProvider(output));
	event.addProvider(output -> new NuclearScienceLangKeyProvider(output, BaseLangKeyProvider.Locale.EN_US));
	event.addProvider(output -> new NuclearScienceSoundProvider(output));
    }

}