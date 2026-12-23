package nuclearscience.datagen.server.tags;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import nuclearscience.datagen.server.tags.types.NuclearScienceBlockTagsProvider;
import nuclearscience.datagen.server.tags.types.NuclearScienceDamageTagsProvider;
import nuclearscience.datagen.server.tags.types.NuclearScienceFluidTagsProvider;
import nuclearscience.datagen.server.tags.types.NuclearScienceGasTagsProvider;
import nuclearscience.datagen.server.tags.types.NuclearScienceItemTagsProvider;

public class NuclearScienceTagsProvider {

    // MC 26.4: addProvider takes a Factory lambda that receives the mod-bound
    // PackOutput,
    // so no shared output is held here and the ExistingFileHelper era stays gone.
    public static void addTagProviders(GatherDataEvent.Client event,
	    CompletableFuture<HolderLookup.Provider> lookupProvider) {
	event.addProvider(tagOutput -> new NuclearScienceBlockTagsProvider(tagOutput, lookupProvider));
	event.addProvider(tagOutput -> new NuclearScienceItemTagsProvider(tagOutput, lookupProvider));
	event.addProvider(tagOutput -> new NuclearScienceFluidTagsProvider(tagOutput, lookupProvider));
	event.addProvider(tagOutput -> new NuclearScienceGasTagsProvider(tagOutput, lookupProvider));
	event.addProvider(tagOutput -> new NuclearScienceDamageTagsProvider(tagOutput, lookupProvider));
    }

}