package nuclearscience.compatibility.jei.recipecategories.psuedo.specificmachines;

import java.util.Arrays;
import java.util.List;

// MC 26.4: RenderPipeline moved from com.mojang.renderpearl.api.pipeline to
// com.mojang.blaze3d.pipeline; the state types stayed with renderpearl.
// MC 26.2: SourceFactor/DestFactor were consolidated into a single BlendFactor type.
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;

import electrodynamics.compatibility.jei.recipecategories.utils.psuedorecipes.types.PsuedoItem2ItemRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableAnimated.StartDirection;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant;
import net.minecraft.world.item.ItemStack;
import nuclearscience.NuclearScience;
import nuclearscience.common.block.subtype.SubtypeNuclearMachine;
import nuclearscience.common.settings.NuclearConfig;
import nuclearscience.compatibility.jei.utils.NuclearJeiTextures;
import nuclearscience.prefab.utils.NuclearTextUtils;
import nuclearscience.registers.NuclearScienceBlocks;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.compatibility.jei.recipecategories.AbstractRecipeCategory;
import voltaic.compatibility.jei.utils.gui.ScreenObject;
import voltaic.compatibility.jei.utils.gui.types.ArrowAnimatedObject;
import voltaic.compatibility.jei.utils.gui.types.BackgroundObject;
import voltaic.compatibility.jei.utils.gui.types.ItemSlotObject;
import voltaic.compatibility.jei.utils.label.types.LabelWrapperGeneric;
import voltaic.prefab.screen.component.types.ScreenComponentSlot;
import voltaic.prefab.utilities.math.Color;

public class ParticleAcceleratorDarkMatterRecipeCategory extends AbstractRecipeCategory<PsuedoItem2ItemRecipe> {

    public static final BackgroundObject BACK_WRAP = new BackgroundObject(132, 132);

    /*
     * 1.21.5 dropped RenderSystem.blendFuncSeparate/disableBlend - the blend
     * function now belongs to the render pipeline. This is the same inverted colour
     * blend the old imperative calls set up, built on the GUI texturing snippet
     * with the standard GUI texture state, so the icon still draws over the
     * background instead of replacing it.
     */
    private static final GuiPipeline BLACK_HOLE_PIPELINE = GuiPipeline.of(() -> RenderPipelines
	    // MC 26.4: GUI blits go through GuiPipeline; the textured GUI pipeline is built
	    // from
	    // the TEXTURED variant and re-targeted below.
	    .gui(new RenderPipelines.GuiParameters(GuiRenderPipelineVariant.TEXTURED)).toBuilder()
	    .withLocation(NuclearScience.rl("pipeline/jei_particle_accelerator_black_hole"))
	    // MC 26.1: RenderPipeline.Builder lost withBlend; blending lives in
	    // ColorTargetState.
	    .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.ONE_MINUS_SRC_COLOR,
		    BlendFactor.ONE_MINUS_SRC_ALPHA, BlendFactor.ONE, BlendFactor.ZERO)))
	    .build());

    public static final ScreenObject ATOM_TOP = new ScreenObject(NuclearJeiTextures.PARTICLEACCELERATOR_DMATOM, 60, 16);
    public static final ScreenObject ATOM_BOTTOM = new ScreenObject(NuclearJeiTextures.PARTICLEACCELERATOR_DMATOM, 55,
	    101);

    public static final ItemSlotObject OUTPUT_SLOT = new ItemSlotObject(ScreenComponentSlot.SlotType.NORMAL, 57, 57,
	    RecipeIngredientRole.OUTPUT);

    public static final ArrowAnimatedObject ANIM_RIGHT_LEFT = new ArrowAnimatedObject(
	    NuclearJeiTextures.PARTICLEACCELERATOR_DMARROWOFF_LEFT,
	    NuclearJeiTextures.PARTICLEACCELERATOR_DMARROWON_LEFT, 25, 22, StartDirection.TOP);
    public static final ArrowAnimatedObject ANIM_RIGHT_RIGHT = new ArrowAnimatedObject(
	    NuclearJeiTextures.PARTICLEACCELERATOR_DMARROWOFF_RIGHT,
	    NuclearJeiTextures.PARTICLEACCELERATOR_DMARROWON_RIGHT, 72, 39, StartDirection.BOTTOM);

    public static final LabelWrapperGeneric POWER_LABEL = new LabelWrapperGeneric(Color.JEI_TEXT_GRAY, 124, 2, false,
	    ChatFormatter.getChatDisplayShort(960, DisplayUnits.VOLTAGE).append(" ")
		    .append(ChatFormatter.getChatDisplayShort(
			    NuclearConfig.getInstance().PARTICLEINJECTOR_USAGE_PER_PARTICLE.get(),
			    DisplayUnits.JOULES)));

    public static final int ANIM_TIME = 50;

    public static ItemStack INPUT_MACHINE = new ItemStack(
	    NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(SubtypeNuclearMachine.particleinjector));

    public static final String RECIPE_GROUP = "particalacceleratordarkmatter";

    public static final IRecipeType<PsuedoItem2ItemRecipe> RECIPE_TYPE = IRecipeType.create(NuclearScience.ID,
	    RECIPE_GROUP, PsuedoItem2ItemRecipe.class);

    public ParticleAcceleratorDarkMatterRecipeCategory(IGuiHelper guiHelper) {
	super(guiHelper, NuclearTextUtils.jeiTranslated(RECIPE_GROUP), INPUT_MACHINE, BACK_WRAP, RECIPE_TYPE,
		ANIM_TIME);

	setOutputSlots(guiHelper, OUTPUT_SLOT);
	setAnimatedArrows(guiHelper, ANIM_RIGHT_LEFT, ANIM_RIGHT_RIGHT);
	setScreenObjects(guiHelper, ATOM_TOP, ATOM_BOTTOM);
	setLabels(POWER_LABEL);

    }

    @Override
    public List<ItemStack> getItemOutputs(PsuedoItem2ItemRecipe recipe) {
	return Arrays.asList(recipe.OUTPUT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, PsuedoItem2ItemRecipe recipe, IFocusGroup focuses) {
	builder.addInvisibleIngredients(RecipeIngredientRole.INPUT)
		.addItemStacks(ParticleAcceleratorAntiMatterRecipeCategory.getMatterItems());
	builder.addInvisibleIngredients(RecipeIngredientRole.INPUT)
		.addItemStacks(recipe.INPUTS.get(0).items().map(holder -> new ItemStack(holder.value())).toList());
	super.setRecipe(builder, recipe, focuses);
    }

    @Override
    public void drawPre(GuiGraphicsExtractor graphics, PsuedoItem2ItemRecipe recipe) {

	graphics.pose().pushMatrix();

	NuclearJeiTextures texture = NuclearJeiTextures.PARTICLEACCELERATOR_DMBLACKHOLE;

	// This GUI-only texture must not limit the block atlas mip level.
	graphics.blit(BLACK_HOLE_PIPELINE, texture.getLocation(), 28, 28, texture.textureU(), texture.textureV(),
		texture.textureWidth(), texture.textureHeight(), texture.imageWidth(), texture.imageHeight());

	graphics.pose().popMatrix();

    }

}
