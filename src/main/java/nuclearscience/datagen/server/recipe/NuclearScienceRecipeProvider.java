package nuclearscience.datagen.server.recipe;

import net.minecraft.advancements.Advancement;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Recipe;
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
 * MC 26.3 port (mirrors
 * electrodynamics.datagen...ElectrodynamicsRecipeProvider).
 *
 * RecipeProvider.Runner is gone and providers are no longer DataProviders - the
 * datapack registry gatherer builds this one via .recipe(...) with the recipe
 * and advancement bootstrap contexts, wired in
 * nuclearscience.datagen.DataGenerators. The generator list lives directly in
 * addRecipes(), exactly like Voltaic's and Electrodynamics' ports.
 */
public class NuclearScienceRecipeProvider extends BaseRecipeProvider {

    public NuclearScienceRecipeProvider(BootstrapContext<Recipe<?>> recipes,
	    BootstrapContext<Advancement> advancements) {
	super(recipes, advancements);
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