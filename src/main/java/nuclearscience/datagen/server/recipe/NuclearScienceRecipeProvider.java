package nuclearscience.datagen.server.recipe;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import nuclearscience.datagen.server.recipe.custom.NuclearScienceChemicalReactorRecipes;
import nuclearscience.datagen.server.recipe.custom.fluid2item.NuclearScienceChemicalCrystalizerRecipes;
import nuclearscience.datagen.server.recipe.custom.fluiditem2fluid.NuclearScienceChemicalMixerRecipes;
import nuclearscience.datagen.server.recipe.custom.fluiditem2gas.NuclearScienceNuclaerBoilerRecipes;
import nuclearscience.datagen.server.recipe.custom.fluiditem2item.NuclearScienceChemicalExtractorRecipes;
import nuclearscience.datagen.server.recipe.custom.fluiditem2item.NuclearScienceMSRFuelPreprocessorRecipes;
import nuclearscience.datagen.server.recipe.custom.fluiditem2item.NuclearScienceRadioactiveProcessorRecipes;
import nuclearscience.datagen.server.recipe.custom.item2item.NuclearScienceFissionReactorRecipes;
import nuclearscience.datagen.server.recipe.custom.item2item.NuclearScienceFuelReprocessorRecipes;
import nuclearscience.datagen.server.recipe.vanilla.NuclearScienceCraftingTableRecipes;
import voltaic.datagen.utils.server.recipe.BaseRecipeProvider;

/**
 * MC 1.21.4 port.
 *
 * RecipeProvider is no longer a DataProvider, so DataGenerators can no longer
 * hand it to DataGenerator.addProvider directly. RecipeProvider.Runner is the
 * DataProvider now: it owns the PackOutput and creates the real provider once
 * the registry lookup future completes. This mirrors NeoForge's own
 * NeoForgeRecipeProvider.Runner and the Electrodynamics/Voltaic ports.
 *
 * The generator list moved into the inner provider, because it is the inner
 * provider that owns registries/output and therefore the
 * AbstractRecipeGenerator instances that need them.
 */
public class NuclearScienceRecipeProvider extends RecipeProvider.Runner {

    public NuclearScienceRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
	super(output, lookupProvider);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
	return new NuclearScienceRecipes(registries, output);
    }

    @Override
    public String getName() {
	return "Nuclear Science Recipes";
    }

    private static class NuclearScienceRecipes extends BaseRecipeProvider {

	protected NuclearScienceRecipes(HolderLookup.Provider registries, RecipeOutput output) {
	    super(registries, output);
	}

	@Override
	public void addRecipes() {
	    generators.add(new NuclearScienceCraftingTableRecipes());
	    generators.add(new NuclearScienceChemicalMixerRecipes());
	    generators.add(new NuclearScienceNuclaerBoilerRecipes());
	    generators.add(new NuclearScienceChemicalExtractorRecipes());
	    generators.add(new NuclearScienceMSRFuelPreprocessorRecipes());
	    generators.add(new NuclearScienceRadioactiveProcessorRecipes());
	    generators.add(new NuclearScienceFissionReactorRecipes());
	    generators.add(new NuclearScienceFuelReprocessorRecipes());
	    generators.add(new NuclearScienceChemicalCrystalizerRecipes());
	    generators.add(new NuclearScienceChemicalReactorRecipes());
	}

    }

}