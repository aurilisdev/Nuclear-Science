package nuclearscience.client.screen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import nuclearscience.api.quantumtunnel.TunnelFrequencyBuffer;
import nuclearscience.common.inventory.container.ContainerQuantumTunnel;
import nuclearscience.prefab.screen.component.NuclearIconTypes;
import nuclearscience.prefab.screen.component.quantumtunnel.WrapperEditFrequency;
import nuclearscience.prefab.screen.component.quantumtunnel.WrapperIOEditor;
import nuclearscience.prefab.screen.component.quantumtunnel.WrapperNewFrequency;
import nuclearscience.prefab.screen.component.quantumtunnel.WrapperQuantumTunnelFrequencies;
import nuclearscience.prefab.utils.NuclearTextUtils;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.api.electricity.formatting.DisplayUnits;
import voltaic.api.gas.GasStack;
import voltaic.prefab.screen.GenericScreen;
import voltaic.prefab.screen.component.types.ScreenComponentVerticalSlider;
import voltaic.prefab.screen.component.types.guitab.ScreenComponentGuiTab;
import voltaic.prefab.screen.component.utils.AbstractScreenComponentInfo;
import voltaic.prefab.utilities.object.TransferPack;

public class ScreenQuantumTunnel extends GenericScreen<ContainerQuantumTunnel> {

    public WrapperQuantumTunnelFrequencies frequencyWrapper;
    public WrapperIOEditor ioWrapper;
    public WrapperNewFrequency newFrequencyWrapper;
    public WrapperEditFrequency editFrequencyWrapper;

    public ScreenComponentVerticalSlider slider;

    public ScreenQuantumTunnel(ContainerQuantumTunnel container, Inventory playerInventory, Component title) {
	// MC 26.1: imageWidth/imageHeight are final ctor parameters of AbstractContainerScreen;
	// pass the enlarged panel (default 176x166 + 35) to super instead of assigning after.
	super(container, playerInventory, title, 176, 166 + 35);

	frequencyWrapper = new WrapperQuantumTunnelFrequencies(this, 0, 0);

	addComponent(slider = new ScreenComponentVerticalSlider(5, 64, 125)
		.setClickConsumer(frequencyWrapper.getSliderClickedConsumer())
		.setDragConsumer(frequencyWrapper.getSliderDraggedConsumer()));

	ioWrapper = new WrapperIOEditor(this, -AbstractScreenComponentInfo.SIZE + 1,
		AbstractScreenComponentInfo.SIZE + 2, 80, 28, 8, 23);

	newFrequencyWrapper = new WrapperNewFrequency(this, -AbstractScreenComponentInfo.SIZE + 1, 2, 0, 15);

	editFrequencyWrapper = new WrapperEditFrequency(this, 0, 10);

	addComponent(new ScreenComponentGuiTab(ScreenComponentGuiTab.GuiInfoTabTextures.REGULAR,
		NuclearIconTypes.BUFFER, () -> container.getSafeHost().map(tile -> {

		    TunnelFrequencyBuffer buffer = tile.clientBuffer;

		    List<FormattedCharSequence> info = new ArrayList<>();

		    info.add(NuclearTextUtils.tooltip("quantumtunnel.buffer")
			    .withStyle(ChatFormatting.BOLD, ChatFormatting.YELLOW).getVisualOrderText());

		    ItemStack item = buffer.getBufferedItem();

		    // 1.21.4: ItemStack.getDescriptionId() is gone; the stack's display name
		    // now resolves through the item's data.
		    info.add(item.getHoverName().getVisualOrderText());
		    info.add(Component.literal(" " + item.getCount()).withStyle(ChatFormatting.GRAY)
			    .getVisualOrderText());

		    FluidStack fluid = buffer.getBufferedFluid();

		    info.add(Component.translatable(fluid.getDescriptionId()).getVisualOrderText());
		    info.add(Component.literal(" ").append(
			    ChatFormatter.formatFluidMilibuckets(fluid.getAmount()).withStyle(ChatFormatting.GRAY))
			    .getVisualOrderText());

		    GasStack gas = buffer.getBufferedGas();

		    info.add(gas.getGas().getDescription().getVisualOrderText());
		    info.add(Component.literal(" ").append(
			    ChatFormatter.formatFluidMilibuckets(gas.getAmount()).withStyle(ChatFormatting.GRAY))
			    .getVisualOrderText());
		    info.add(Component.literal(" ")
			    .append(ChatFormatter
				    .getChatDisplayShort(gas.getTemperature(), DisplayUnits.TEMPERATURE_KELVIN)
				    .withStyle(ChatFormatting.GRAY))
			    .getVisualOrderText());
		    info.add(Component.literal(" ")
			    .append(ChatFormatter.getChatDisplayShort(gas.getPressure(), DisplayUnits.PRESSURE_ATM)
				    .withStyle(ChatFormatting.GRAY))
			    .getVisualOrderText());

		    TransferPack energy = buffer.getBufferedEnergy();

		    info.add(ChatFormatter.getChatDisplayShort(energy.getJoules(), DisplayUnits.JOULES)
			    .getVisualOrderText());
		    info.add(Component.literal(" ")
			    .append(ChatFormatter.getChatDisplayShort(energy.getVoltage(), DisplayUnits.VOLTAGE)
				    .withStyle(ChatFormatting.GRAY))
			    .getVisualOrderText());

		    return info;

		}).orElse(Collections.emptyList()), -AbstractScreenComponentInfo.SIZE + 1,
		AbstractScreenComponentInfo.SIZE * 2 + 2));

    }

    @Override
    protected void containerTick() {
	super.containerTick();
	frequencyWrapper.tick();
    }

    @Override
    protected void initializeComponents() {
	super.initializeComponents();
	if (playerInvLabel != null) {
	    playerInvLabel.setVisible(false);
	}
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
	if (scrollY > 0) {
	    // scroll up
	    frequencyWrapper.handleMouseScroll(-1);
	} else if (scrollY < 0) {
	    // scroll down
	    frequencyWrapper.handleMouseScroll(1);
	}
	return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
	if (slider.isVisible()) {
	    slider.mouseClicked(event, doubleClick);
	}
	return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
	if (slider.isVisible()) {
	    slider.mouseReleased(event);
	}
	return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
	InputConstants.Key mouseKey = InputConstants.getKey(event);
	Minecraft minecraft = this.minecraft;
	if (minecraft != null && minecraft.options.keyInventory.isActiveAndMatches(mouseKey)
		&& newFrequencyWrapper.nameEditBox.isFocused())
	    return false;
	return super.keyPressed(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
	if (slider.isVisible())
	    return slider.mouseDragged(event, dragX, dragY);
	return super.mouseDragged(event, dragX, dragY);
    }
}