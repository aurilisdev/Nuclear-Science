package nuclearscience.datagen;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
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
import voltaic.datagen.utils.server.DataGenComponents;

/**
 * MC 1.21.4 split datagen into GatherDataEvent.Client / GatherDataEvent.Server
 * and replaced the Gradle "data" run with clientData / serverData. Split
 * generation is supported but discouraged (two runs, two output folders), so
 * Nuclear Science - like Voltaic and Electrodynamics - generates BOTH client
 * assets and server data from one clientData run via GatherDataEvent.Client.
 *
 * Consequences of the split applied here: - event.includeClient() /
 * event.includeServer() were removed; the run type alone decides what runs, so
 * the two if-blocks collapsed into one. - event.getExistingFileHelper() was
 * removed together with net.neoforged.neoforge.common.data.ExistingFileHelper;
 * no helper is threaded in. - addProvider no longer takes a leading boolean
 * "enabled" flag. - the listener is registered on the client dist only, since
 * it hangs off GatherDataEvent.Client.
 */
@EventBusSubscriber(modid = NuclearScience.ID, value = Dist.CLIENT)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {

	DataGenerator generator = event.getGenerator();

	PackOutput output = generator.getPackOutput();

	// MC 26.1: bind default data components before any provider runs, so the
	// new ItemStack(...)/new FluidStack(...) constructions in the recipe providers
	// do not hit "Components not bound yet" (Holder.Reference#components() is
	// null until bound; pure datagen never loads server resources). Same wiring
	// as ElectrodynamicsDataGenerators.
	CompletableFuture<HolderLookup.Provider> lookupProvider = DataGenComponents.bindDefaultComponents(
		event.getLookupProvider());

	// --- server data (now generated from the same clientData run) ---

	event.addProvider(new LootTableProvider(output, Collections.emptySet(),
		List.of(new LootTableProvider.SubProviderEntry(NuclearScienceLootTablesProvider::new,
			LootContextParamSets.BLOCK)),
		lookupProvider));
	event.addProvider(new NuclearScienceRecipeProvider(output, lookupProvider));
	event.addProvider(new NuclearScienceRadioactiveItemsProvider(output));
	event.addProvider(new NuclearScienceRadioactiveGasesProvider(output));
	event.addProvider(new NuclearScienceRadioactiveFluidsProvider(output));
	event.addProvider(new NuclearScienceRadiationShieldingProvider(output));
	event.addProvider(new AtomicAssemblerBlacklistProvider(output));

	DatapackBuiltinEntriesProvider datapacks = new DatapackBuiltinEntriesProvider(output, lookupProvider,
		new RegistrySetBuilder()
			//
			.add(Registries.DAMAGE_TYPE, NuclearScienceDamageTypes::registerTypes),
		//
		Set.of(NuclearScience.ID));

	event.addProvider(datapacks);
	NuclearScienceTagsProvider.addTagProviders(event, output, datapacks.getRegistryProvider());

	// --- client assets ---

	event.addProvider(new NuclearScienceBlockStateProvider(output));
	event.addProvider(new NuclearScienceItemModelsProvider(output));
	event.addProvider(new NuclearScienceLangKeyProvider(output, BaseLangKeyProvider.Locale.EN_US));
	event.addProvider(new NuclearScienceSoundProvider(output));

    }

}