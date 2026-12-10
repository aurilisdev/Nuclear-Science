package nuclearscience.compatibility.jei.recipecategories.psuedo.specificmachines;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;

import electrodynamics.compatibility.jei.recipecategories.utils.psuedorecipes.types.PsuedoItem2ItemRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableAnimated.StartDirection;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.TriState;
import net.minecraft.world.item.ItemStack;
import nuclearscience.NuclearScience;
import nuclearscience.client.NuclearScienceClientRegister;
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
     * with the texture state vanilla's guiTextured uses for an atlas blit, so the
     * icon still draws over the background instead of replacing it.
     */
    private static final RenderPipeline BLACK_HOLE_PIPELINE = RenderPipeline
	    .builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
	    .withLocation(NuclearScience.rl("pipeline/jei_particle_accelerator_black_hole"))
	    .withBlend(new BlendFunction(SourceFactor.ONE_MINUS_SRC_COLOR, DestFactor.ONE_MINUS_SRC_ALPHA,
		    SourceFactor.ONE, DestFactor.ZERO))
	    .build();

    private static final Function<ResourceLocation, RenderType> BLACK_HOLE = Util
	    .memoize(location -> RenderType.create("nuclearscience_jei_black_hole", 786432, BLACK_HOLE_PIPELINE,
		    RenderType.CompositeState.builder()
			    .setTextureState(new RenderStateShard.TextureStateShard(location, TriState.FALSE, false))
			    .createCompositeState(false)));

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
    public void drawPre(GuiGraphics graphics, PsuedoItem2ItemRecipe recipe) {

	graphics.pose().pushPose();

	NuclearJeiTextures texture = NuclearJeiTextures.PARTICLEACCELERATOR_DMBLACKHOLE;

	TextureAtlasSprite blackHole = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
		.apply(NuclearScienceClientRegister.TEXTURE_JEIBLACKHOLE);

	// blitSprite takes a render type factory now; the blend lives in
	// BLACK_HOLE_PIPELINE above.
	graphics.blitSprite(BLACK_HOLE, blackHole, 28, 28, texture.textureWidth(), texture.textureHeight());

	graphics.pose().popPose();

    }

}
