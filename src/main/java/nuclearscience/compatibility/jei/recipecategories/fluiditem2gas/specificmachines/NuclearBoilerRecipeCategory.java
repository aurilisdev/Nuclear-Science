package nuclearscience.compatibility.jei.recipecategories.fluiditem2gas.specificmachines;

import mezz.jei.api.gui.drawable.IDrawableAnimated.StartDirection;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.world.item.ItemStack;
import nuclearscience.NuclearScience;
import nuclearscience.common.block.subtype.SubtypeNuclearMachine;
import nuclearscience.common.recipe.categories.fluiditem2gas.NuclearBoilerRecipe;
import nuclearscience.prefab.utils.NuclearTextUtils;
import nuclearscience.registers.NuclearScienceBlocks;
import voltaic.compatibility.jei.recipecategories.fluiditem2gas.FluidItem2GasRecipeCategory;
import voltaic.compatibility.jei.utils.gui.types.ArrowAnimatedObject;
import voltaic.compatibility.jei.utils.gui.types.BackgroundObject;
import voltaic.compatibility.jei.utils.gui.types.ItemSlotObject;
import voltaic.compatibility.jei.utils.gui.types.fluidgauge.FluidGaugeObject;
import voltaic.compatibility.jei.utils.gui.types.gasgauge.GasGaugeObject;
import voltaic.compatibility.jei.utils.label.types.PowerLabelWrapperElectroRecipe;
import voltaic.compatibility.jei.utils.label.types.TimeLabelWrapperElectroRecipe;
import voltaic.prefab.screen.component.types.ScreenComponentProgress;
import voltaic.prefab.screen.component.types.ScreenComponentSlot;

public class NuclearBoilerRecipeCategory extends FluidItem2GasRecipeCategory<NuclearBoilerRecipe> {

    // JEI Window Parameters
    public static final BackgroundObject BACK_WRAP = new BackgroundObject(132, 64);

    public static final ItemSlotObject INPUT_SLOT = new ItemSlotObject(ScreenComponentSlot.SlotType.NORMAL, 57, 16,
	    RecipeIngredientRole.INPUT);
    public static final ItemSlotObject INPUT_BUCKET_SLOT = new ItemSlotObject(ScreenComponentSlot.SlotType.NORMAL,
	    ScreenComponentSlot.IconType.FLUID_DARK, 57, 36, RecipeIngredientRole.INPUT);
    public static final ItemSlotObject OUTPUT_BUCKET_SLOT = new ItemSlotObject(ScreenComponentSlot.SlotType.NORMAL,
	    ScreenComponentSlot.IconType.FLUID_DARK, 88, 36, RecipeIngredientRole.OUTPUT);

    public static final ArrowAnimatedObject ANIM_RIGHT_ARROW_1 = new ArrowAnimatedObject(
	    ScreenComponentProgress.ProgressBars.PROGRESS_ARROW_RIGHT, 30, 17, StartDirection.LEFT);
    public static final ArrowAnimatedObject ANIM_RIGHT_ARROW_2 = new ArrowAnimatedObject(
	    ScreenComponentProgress.ProgressBars.PROGRESS_ARROW_RIGHT, 80, 17, StartDirection.LEFT);
    public static final ArrowAnimatedObject ANIM_LEFT_ARROW = new ArrowAnimatedObject(
	    ScreenComponentProgress.ProgressBars.PROGRESS_ARROW_LEFT, 30, 37, StartDirection.RIGHT);

    public static final FluidGaugeObject IN_GAUGE = new FluidGaugeObject(10, 5);
    public static final GasGaugeObject OUT_GAUGE = new GasGaugeObject(108, 5);

    public static final PowerLabelWrapperElectroRecipe POWER_LABEL = new PowerLabelWrapperElectroRecipe(2, 55, 240);
    public static final TimeLabelWrapperElectroRecipe TIME_LABEL = new TimeLabelWrapperElectroRecipe(130, 55);

    public static final int ANIM_TIME = 50;

    public static ItemStack INPUT_MACHINE = new ItemStack(
	    NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.nuclearboiler));

    public static final IRecipeType<NuclearBoilerRecipe> RECIPE_TYPE = IRecipeType.create(NuclearScience.ID,
	    NuclearBoilerRecipe.RECIPE_GROUP, NuclearBoilerRecipe.class);

    public NuclearBoilerRecipeCategory(IGuiHelper guiHelper) {
	super(guiHelper, NuclearTextUtils.jeiTranslated(NuclearBoilerRecipe.RECIPE_GROUP), INPUT_MACHINE, BACK_WRAP,
		RECIPE_TYPE, ANIM_TIME);
	setInputSlots(guiHelper, INPUT_SLOT, INPUT_BUCKET_SLOT);
	setOutputSlots(guiHelper, OUTPUT_BUCKET_SLOT);
	setFluidInputs(guiHelper, IN_GAUGE);
	setGasOutputs(guiHelper, OUT_GAUGE);
	setAnimatedArrows(guiHelper, ANIM_LEFT_ARROW, ANIM_RIGHT_ARROW_1, ANIM_RIGHT_ARROW_2);
	setLabels(POWER_LABEL, TIME_LABEL);
    }

}
