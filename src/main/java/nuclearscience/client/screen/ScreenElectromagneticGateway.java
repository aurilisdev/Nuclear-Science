package nuclearscience.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import nuclearscience.common.inventory.container.ContainerElectromagneticGateway;
import nuclearscience.prefab.utils.NuclearDisplayUnits;
import nuclearscience.prefab.utils.NuclearTextUtils;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.prefab.screen.GenericScreen;
import voltaic.prefab.screen.component.editbox.ScreenComponentEditBox;
import voltaic.prefab.screen.component.types.ScreenComponentSimpleLabel;
import voltaic.prefab.utilities.math.Color;

public class ScreenElectromagneticGateway extends GenericScreen<ContainerElectromagneticGateway> {

    private boolean needsUpdate = true;
    private ScreenComponentEditBox box;

    public ScreenElectromagneticGateway(ContainerElectromagneticGateway container, Inventory inv, Component title) {
	super(container, inv, title);

	addComponent(new ScreenComponentSimpleLabel(10, 25, 10, Color.TEXT_GRAY,
		NuclearTextUtils.gui("electromagneticswitch.targetspeed")));

	addEditBox(box = new ScreenComponentEditBox(10, 40, 120, 15, getFontRenderer())
		.setFilter(ScreenComponentEditBox.POSITIVE_DECIMAL).setTextColor(Color.WHITE)
		.setTextColorUneditable(Color.WHITE).setMaxLength(20).setResponder(val -> {

		    menu.getSafeHost().ifPresent(tile -> {
			float temp = 0.0F;
			try {
			    temp = Float.parseFloat(val);
			} catch (Exception e) {
			}
			if (temp < 0.0F) {
			    temp = 0.0F;
			} else if (temp > 100.0F) {
			    temp = 100.0F;
			}
			tile.targetSpeed.setValue(temp);
		    });

		}));

	addComponent(new ScreenComponentSimpleLabel(132, 43, 10, Color.TEXT_GRAY,
		DisplayUnits.PERCENTAGE.getSymbol().copy().append(NuclearDisplayUnits.SPEEDOFLIGHT.getSymbol())));

    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
	super.extractRenderState(graphics, mouseX, mouseY, partialTicks);

	if (needsUpdate) {
	    getMenu().getSafeHost()
		    .ifPresent(gateway -> { box.setValue(gateway.targetSpeed.getValue() + ""); needsUpdate = false; });
	}
    }

}
