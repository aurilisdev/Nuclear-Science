package nuclearscience.datagen.server.tags;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import nuclearscience.datagen.server.tags.types.NuclearScienceBlockTagsProvider;
import nuclearscience.datagen.server.tags.types.NuclearScienceDamageTagsProvider;
import nuclearscience.datagen.server.tags.types.NuclearScienceFluidTagsProvider;
import nuclearscience.datagen.server.tags.types.NuclearScienceGasTagsProvider;
import nuclearscience.datagen.server.tags.types.NuclearScienceItemTagsProvider;

public class NuclearScienceTagsProvider {

    // 1.21.4: must go through the event's addProvider(T). DataGenerator.addProvider
    // still requires the leading boolean and is not what GatherDataEvent exposes.
    // The
    // ExistingFileHelper parameter is gone along with the helper itself.
    public static void addTagProviders(GatherDataEvent.Client event, PackOutput output,
	    CompletableFuture<HolderLookup.Provider> lookupProvider) {
	NuclearScienceBlockTagsProvider blockProvider = new NuclearScienceBlockTagsProvider(output, lookupProvider);
	event.addProvider(blockProvider);
	event.addProvider(new NuclearScienceItemTagsProvider(output, lookupProvider, blockProvider));
	event.addProvider(new NuclearScienceFluidTagsProvider(output, lookupProvider));
	event.addProvider(new NuclearScienceGasTagsProvider(output, lookupProvider));
	event.addProvider(new NuclearScienceDamageTagsProvider(output, lookupProvider));
    }

}