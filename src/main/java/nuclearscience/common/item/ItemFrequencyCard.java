package nuclearscience.common.item;

import java.util.function.Consumer;

import electrodynamics.prefab.utilities.ElectroTextUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import nuclearscience.prefab.utils.NuclearTextUtils;
import voltaic.common.item.ItemVoltaic;
import voltaic.registers.VoltaicDataComponentTypes;

public class ItemFrequencyCard extends ItemVoltaic {

    public ItemFrequencyCard(Properties properties, Holder<CreativeModeTab> creativeTab) {
	super(properties.stacksTo(1), creativeTab);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {

	Level level = context.getLevel();
	Player player = context.getPlayer();

	if (level.isClientSide || player == null)
	    return super.onItemUseFirst(stack, context);

	if (player.isShiftKeyDown()) {
	    stack.remove(VoltaicDataComponentTypes.RESOURCE_LOCATION);
	    stack.remove(VoltaicDataComponentTypes.BLOCK_POS);
	} else {
	    stack.set(VoltaicDataComponentTypes.BLOCK_POS, context.getClickedPos().above());
	    stack.set(VoltaicDataComponentTypes.RESOURCE_LOCATION, level.dimension().location());
	}

	return InteractionResult.SUCCESS;

    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
	    Consumer<Component> tooltips, TooltipFlag tooltipFlag) {
	super.appendHoverText(stack, context, display, tooltips, tooltipFlag);
	BlockPos pos = stack.get(VoltaicDataComponentTypes.BLOCK_POS);
	ResourceLocation location = stack.get(VoltaicDataComponentTypes.RESOURCE_LOCATION);
	if (location != null && pos != null) {
	    ResourceKey<Level> world = ResourceKey.create(Registries.DIMENSION, location);

	    MutableComponent worldKey = ElectroTextUtils.dimensionExists(world) ? ElectroTextUtils.dimension(world)
		    : Component.literal(world.location().getPath());

	    tooltips.accept(NuclearTextUtils.tooltip("frequencycard.linked", worldKey.append(pos.toShortString())));
	} else {
	    tooltips.accept(NuclearTextUtils.tooltip("frequencycard.notag"));
	}
    }

}
