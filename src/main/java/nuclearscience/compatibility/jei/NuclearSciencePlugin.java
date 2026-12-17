package nuclearscience.compatibility.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import electrodynamics.compatibility.jei.recipecategories.utils.psuedorecipes.types.PsuedoItem2ItemRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IExtraIngredientRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import nuclearscience.NuclearScience;
import nuclearscience.client.screen.ScreenChemicalExtractor;
import nuclearscience.client.screen.ScreenFissionReactorCore;
import nuclearscience.client.screen.ScreenGasCentrifuge;
import nuclearscience.client.screen.ScreenMSRFuelPreProcessor;
import nuclearscience.client.screen.ScreenNuclearBoiler;
import nuclearscience.client.screen.ScreenParticleInjector;
import nuclearscience.client.screen.ScreenRadioactiveProcessor;
import nuclearscience.common.recipe.categories.fluiditem2gas.NuclearBoilerRecipe;
import nuclearscience.common.recipe.categories.fluiditem2item.ChemicalExtractorRecipe;
import nuclearscience.common.recipe.categories.fluiditem2item.MSRFuelPreProcessorRecipe;
import nuclearscience.common.recipe.categories.fluiditem2item.RadioactiveProcessorRecipe;
import nuclearscience.common.recipe.categories.item2item.FissionReactorRecipe;
import nuclearscience.common.recipe.categories.item2item.FuelReprocessorRecipe;
import nuclearscience.compatibility.jei.recipecategories.fluiditem2gas.specificmachines.NuclearBoilerRecipeCategory;
import nuclearscience.compatibility.jei.recipecategories.fluiditem2item.specificmachines.ChemicalExtractorRecipeCategory;
import nuclearscience.compatibility.jei.recipecategories.fluiditem2item.specificmachines.MSRProcessorRecipeCategory;
import nuclearscience.compatibility.jei.recipecategories.fluiditem2item.specificmachines.RadioactiveProcessorRecipeCategory;
import nuclearscience.compatibility.jei.recipecategories.item2item.FissionReactorRecipeCategory;
import nuclearscience.compatibility.jei.recipecategories.item2item.FuelReprocessorRecipeCategory;
import nuclearscience.compatibility.jei.recipecategories.psuedo.specificmachines.GasCentrifugeRecipeCategory;
import nuclearscience.compatibility.jei.recipecategories.psuedo.specificmachines.ParticleAcceleratorAntiMatterRecipeCategory;
import nuclearscience.compatibility.jei.recipecategories.psuedo.specificmachines.ParticleAcceleratorDarkMatterRecipeCategory;
import nuclearscience.compatibility.jei.utils.psuedorecipes.NuclearSciencePsuedoRecipes;
import nuclearscience.compatibility.jei.utils.psuedorecipes.PsuedoGasCentrifugeRecipe;
import nuclearscience.prefab.utils.RecipeUtils;
import nuclearscience.registers.NuclearScienceFluids;
import nuclearscience.registers.NuclearScienceGases;
import nuclearscience.registers.NuclearScienceItems;
import nuclearscience.registers.NuclearScienceRecipies;
import voltaic.api.gas.Gas;
import voltaic.api.gas.GasStack;
import voltaic.compatibility.jei.VoltaicJEIPlugin;
import voltaic.compatibility.jei.utils.ingredients.VoltaicJeiTypes;
import voltaic.registers.VoltaicGases;

@JeiPlugin
public class NuclearSciencePlugin implements IModPlugin {

    public static final Identifier ID = NuclearScience.rl("jei");

    @Override
    public Identifier getPluginUid() {
	return ID;
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
	VoltaicJEIPlugin.registerItemVariants(registration, NuclearScienceItems.ITEM_GEIGERCOUNTER.get());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
	registration.addCraftingStation(GasCentrifugeRecipeCategory.RECIPE_TYPE,
		GasCentrifugeRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(NuclearBoilerRecipeCategory.RECIPE_TYPE,
		NuclearBoilerRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(ChemicalExtractorRecipeCategory.RECIPE_TYPE,
		ChemicalExtractorRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(FissionReactorRecipeCategory.RECIPE_TYPE,
		FissionReactorRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(ParticleAcceleratorAntiMatterRecipeCategory.RECIPE_TYPE,
		ParticleAcceleratorAntiMatterRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(ParticleAcceleratorDarkMatterRecipeCategory.RECIPE_TYPE,
		ParticleAcceleratorDarkMatterRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(FuelReprocessorRecipeCategory.RECIPE_TYPE,
		FuelReprocessorRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(RadioactiveProcessorRecipeCategory.RECIPE_TYPE,
		RadioactiveProcessorRecipeCategory.INPUT_MACHINE);
	registration.addCraftingStation(MSRProcessorRecipeCategory.RECIPE_TYPE,
		MSRProcessorRecipeCategory.INPUT_MACHINE);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
	NuclearSciencePsuedoRecipes.addNuclearScienceRecipes();
	Minecraft mc = Minecraft.getInstance();
	ClientLevel world = Objects.requireNonNull(mc.level);

	// Gas Centrifuge
	List<PsuedoGasCentrifugeRecipe> gasCentrifugeRecipes = new ArrayList<>(
		NuclearSciencePsuedoRecipes.GAS_CENTRIFUGE_RECIPES);
	registration.addRecipes(GasCentrifugeRecipeCategory.RECIPE_TYPE, gasCentrifugeRecipes);

	// Nuclear Boiler
	List<NuclearBoilerRecipe> nuclearBoilerRecipes = RecipeUtils
		.getAllRecipes(world, NuclearScienceRecipies.NUCLEAR_BOILER_TYPE.get()).stream()
		.map(RecipeHolder::value).toList();
	registration.addRecipes(NuclearBoilerRecipeCategory.RECIPE_TYPE, nuclearBoilerRecipes);

	// Chemical Extractor
	List<ChemicalExtractorRecipe> chemicalExtractorRecipes = RecipeUtils
		.getAllRecipes(world, NuclearScienceRecipies.CHEMICAL_EXTRACTOR_TYPE.get()).stream()
		.map(RecipeHolder::value).toList();
	registration.addRecipes(ChemicalExtractorRecipeCategory.RECIPE_TYPE, chemicalExtractorRecipes);

	// Fission Reactor
	List<FissionReactorRecipe> fissionReactorRecipes = RecipeUtils
		.getAllRecipes(world, NuclearScienceRecipies.FISSION_REACTOR_TYPE.get()).stream()
		.map(RecipeHolder::value).toList();
	registration.addRecipes(FissionReactorRecipeCategory.RECIPE_TYPE, fissionReactorRecipes);

	// Anti-Matter
	List<PsuedoItem2ItemRecipe> antiMatterRecipes = new ArrayList<>(
		NuclearSciencePsuedoRecipes.ANTI_MATTER_RECIPES);
	registration.addRecipes(ParticleAcceleratorAntiMatterRecipeCategory.RECIPE_TYPE, antiMatterRecipes);

	// Dark Mattere
	List<PsuedoItem2ItemRecipe> darkMatterRecipes = new ArrayList<>(
		NuclearSciencePsuedoRecipes.DARK_MATTER_RECIPES);
	registration.addRecipes(ParticleAcceleratorDarkMatterRecipeCategory.RECIPE_TYPE, darkMatterRecipes);

	// Fuel Reprocessor
	List<FuelReprocessorRecipe> fuelReprocessorRecipes = RecipeUtils
		.getAllRecipes(world, NuclearScienceRecipies.FUEL_REPROCESSOR_TYPE.get()).stream()
		.map(RecipeHolder::value).toList();
	registration.addRecipes(FuelReprocessorRecipeCategory.RECIPE_TYPE, fuelReprocessorRecipes);

	// Radioactive Processor
	List<RadioactiveProcessorRecipe> radioactiveProcessorRecipes = RecipeUtils
		.getAllRecipes(world, NuclearScienceRecipies.RADIOACTIVE_PROCESSOR_TYPE.get()).stream()
		.map(RecipeHolder::value).toList();
	registration.addRecipes(RadioactiveProcessorRecipeCategory.RECIPE_TYPE, radioactiveProcessorRecipes);

	// MSR Processor
	List<MSRFuelPreProcessorRecipe> msrProcessorRecipes = RecipeUtils
		.getAllRecipes(world, NuclearScienceRecipies.MSR_FUEL_PREPROCESSOR_TYPE.get()).stream()
		.map(RecipeHolder::value).toList();
	registration.addRecipes(MSRProcessorRecipeCategory.RECIPE_TYPE, msrProcessorRecipes);

	nuclearScienceInfoTabs(registration);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {

	IGuiHelper helper = registration.getJeiHelpers().getGuiHelper();

	registration.addRecipeCategories(new GasCentrifugeRecipeCategory(helper));
	registration.addRecipeCategories(new NuclearBoilerRecipeCategory(helper));
	registration.addRecipeCategories(new ChemicalExtractorRecipeCategory(helper));
	registration.addRecipeCategories(new FissionReactorRecipeCategory(helper));
	registration.addRecipeCategories(new ParticleAcceleratorAntiMatterRecipeCategory(helper));
	registration.addRecipeCategories(new ParticleAcceleratorDarkMatterRecipeCategory(helper));
	registration.addRecipeCategories(new FuelReprocessorRecipeCategory(helper));
	registration.addRecipeCategories(new RadioactiveProcessorRecipeCategory(helper));
	registration.addRecipeCategories(new MSRProcessorRecipeCategory(helper));

    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registry) {
	// registry.addRecipeClickArea(ScreenO2OProcessor.class, 48, 35, 22, 15,
	// ElectrodynamicsJEIPlugin.O2O_CLICK_AREAS.toArray(new
	// RecipeType<?>[ElectrodynamicsJEIPlugin.O2O_CLICK_AREAS.size()]));
	registry.addRecipeClickArea(ScreenNuclearBoiler.class, 42, 31, 22, 15, NuclearBoilerRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenNuclearBoiler.class, 98, 31, 22, 15, NuclearBoilerRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenRadioactiveProcessor.class, 42, 31, 22, 15,
		RadioactiveProcessorRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenRadioactiveProcessor.class, 98, 31, 22, 15,
		RadioactiveProcessorRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenChemicalExtractor.class, 42, 31, 22, 15,
		ChemicalExtractorRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenChemicalExtractor.class, 98, 31, 22, 15,
		ChemicalExtractorRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenGasCentrifuge.class, 106, 14, 20, 54,
		GasCentrifugeRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenFissionReactorCore.class, 77, 38, 22, 15,
		FissionReactorRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenParticleInjector.class, 102, 43, 28, 14,
		ParticleAcceleratorAntiMatterRecipeCategory.RECIPE_TYPE,
		ParticleAcceleratorDarkMatterRecipeCategory.RECIPE_TYPE);
	registry.addRecipeClickArea(ScreenMSRFuelPreProcessor.class, 98, 40, 16, 16,
		MSRProcessorRecipeCategory.RECIPE_TYPE);
    }

    private static void nuclearScienceInfoTabs(IRecipeRegistration registration) {

    }

    @Override
    public void registerExtraIngredients(IExtraIngredientRegistration registration) {
	List<FluidStack> fluids = new ArrayList<>();
	for (DeferredHolder<Fluid, ? extends Fluid> fluid : NuclearScienceFluids.FLUIDS.getEntries()) {
	    fluids.add(new FluidStack(fluid.get(), 1000));
	}
	registration.addExtraIngredients(NeoForgeTypes.FLUID_STACK, fluids);

	List<GasStack> gases = new ArrayList<>();
	for (DeferredHolder<Gas, ? extends Gas> gas : NuclearScienceGases.GASES.getEntries()) {
	    if (gas.get() == VoltaicGases.EMPTY.value()) {
		continue;
	    }

	    gases.add(new GasStack(gas.get(), 1000, Gas.ROOM_TEMPERATURE, Gas.PRESSURE_AT_SEA_LEVEL));
	}
	registration.addExtraIngredients(VoltaicJeiTypes.GAS_STACK, gases);
    }

}
