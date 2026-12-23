package nuclearscience.client.screen;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import nuclearscience.NuclearScience;
import nuclearscience.common.inventory.container.ContainerFissionReactorCore;
import nuclearscience.common.tile.reactor.fission.TileFissionReactorCore;
import nuclearscience.prefab.utils.NuclearTextUtils;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.prefab.screen.GenericScreen;
import voltaic.prefab.screen.component.ScreenComponentGeneric;
import voltaic.prefab.screen.component.types.ScreenComponentProgress;
import voltaic.prefab.screen.component.types.guitab.ScreenComponentTemperature;
import voltaic.prefab.screen.component.types.wrapper.WrapperInventoryIO;
import voltaic.prefab.screen.component.utils.AbstractScreenComponentInfo;

public class ScreenFissionReactorCore extends GenericScreen<ContainerFissionReactorCore> {
    public static final Identifier SCREEN_BACKGROUND = NuclearScience.rl("textures/gui/fissionreactor.png");

    public ScreenFissionReactorCore(ContainerFissionReactorCore container, Inventory playerInventory, Component title) {
	// MC 26.1: imageWidth/imageHeight are final ctor parameters of
	// AbstractContainerScreen;
	// pass the enlarged panel (default 176x166 + 10) to super instead of assigning
	// after.
	super(container, playerInventory, title, 176, 166 + 10);

	addComponent(new ScreenComponentGeneric(ScreenComponentProgress.ProgressTextures.ARROW_RIGHT_OFF, 77, 38));

	addComponent(new ScreenComponentTemperature(() -> menu.getSafeHost().map(core -> {

	    List<FormattedCharSequence> list = new ArrayList<>();

	    list.add(
		    NuclearTextUtils
			    .tooltip("fissionreactor.maxtemp",
				    ChatFormatter
					    .getChatDisplayShort(
						    TileFissionReactorCore.getActualTemp(
							    TileFissionReactorCore.MELTDOWN_TEMPERATURE_ACTUAL),
						    DisplayUnits.TEMPERATURE_CELCIUS)
					    .withStyle(ChatFormatting.BOLD, ChatFormatting.YELLOW))
			    .withStyle(ChatFormatting.GRAY).getVisualOrderText());

	    MutableComponent text = ChatFormatter.getChatDisplayShort(
		    TileFissionReactorCore.getActualTemp(core.temperature.getValue()),
		    DisplayUnits.TEMPERATURE_CELCIUS);

	    if (core.temperature.getValue() > TileFissionReactorCore.MELTDOWN_TEMPERATURE_ACTUAL) {
		text = text.withStyle(ChatFormatting.RED);
	    } else if (core.temperature.getValue() > TileFissionReactorCore.MELTDOWN_TEMPERATURE_ACTUAL - 100) {
		text = text.withStyle(ChatFormatting.YELLOW);
	    } else {
		text = text.withStyle(ChatFormatting.GREEN);
	    }

	    list.add(NuclearTextUtils.tooltip("fissionreactor.currtemp", text).withStyle(ChatFormatting.GRAY)
		    .getVisualOrderText());
	    if (core.temperature.getValue() > TileFissionReactorCore.MELTDOWN_TEMPERATURE_ACTUAL
		    && System.currentTimeMillis() % 1000 < 500) {
		list.add(NuclearTextUtils.tooltip("fissionreactor.warning")
			.withStyle(ChatFormatting.BOLD, ChatFormatting.RED).getVisualOrderText());
	    }

	    return list;
	}).orElseGet(ArrayList::new), -AbstractScreenComponentInfo.SIZE + 1, 2));

	new WrapperInventoryIO(this, -AbstractScreenComponentInfo.SIZE + 1, AbstractScreenComponentInfo.SIZE + 2, 75,
		82 + 10, 8, 72 + 10);

    }

}