package nuclearscience.prefab.screen.component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.ChatFormatting;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import nuclearscience.common.tile.reactor.moltensalt.TileMSReactorCore;
import voltaic.api.electricity.formatting.ChatFormatter;
import voltaic.prefab.inventory.container.types.GenericContainerBlockEntity;
import voltaic.prefab.screen.GenericScreen;
import voltaic.prefab.screen.component.types.gauges.AbstractScreenComponentGauge;
import voltaic.prefab.utilities.VoltaicTextUtils;
import voltaic.prefab.utilities.math.Color;

public class ScreenComponentReactorFuel extends AbstractScreenComponentGauge {

    public ScreenComponentReactorFuel(int x, int y) {
	super(x, y);
    }

    @Override
    protected Color applyColor() {
	// MC 26.1 removed IClientFluidTypeExtensions#getTintColor/getStillTexture.
	// NeoForge's own
	// 1.21.11 lava client-extension registered no tint override (default
	// 0xFFFFFFFF), so the
	// gauge stayed an untinted multiply over the lava still texture - preserved
	// here.
	return new Color(0xFFFFFFFF);
    }

    @Override
    protected int getScaledLevel() {
	Optional<TileMSReactorCore> oCore = ((GenericContainerBlockEntity<TileMSReactorCore>) ((GenericScreen<?>) requireScreen())
		.getMenu()).getSafeHost();
	return oCore.map(core -> (int) ((GaugeTextures.BACKGROUND_DEFAULT.textureHeight() - 2)
		* core.currentFuel.getValue() / TileMSReactorCore.FUEL_CAPACITY)).orElseGet(() -> 0);
    }

    @Override
    protected Identifier getTexture() {
	// Same literal NeoForge's 1.21.11 lava client-extension used for the still
	// texture.
	return Identifier.withDefaultNamespace("block/lava_still");
    }

    @Override
    protected List<? extends FormattedCharSequence> getTooltips() {
	List<FormattedCharSequence> list = new ArrayList<>();
	TileMSReactorCore core = ((GenericContainerBlockEntity<TileMSReactorCore>) ((GenericScreen<?>) requireScreen())
		.getMenu()).getSafeHost().orElse(null);
	if (core == null)
	    return list;
	list.add(VoltaicTextUtils
		.ratio(ChatFormatter.formatFluidMilibuckets(core.currentFuel.getValue()),
			ChatFormatter.formatFluidMilibuckets(TileMSReactorCore.FUEL_CAPACITY))
		.withStyle(ChatFormatting.GRAY).getVisualOrderText());
	return list;
    }

}
