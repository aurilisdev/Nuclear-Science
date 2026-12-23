package nuclearscience.client.model;

import org.jspecify.annotations.NonNull;

import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
// MC 26.2: UnbakedStandaloneModel#bake now takes the model's debug name as well.
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.model.standalone.UnbakedStandaloneModel;

/**
 * Standalone-model unbaker for the plain {@link SimpleModelWrapper} geometry
 * that Nuclear Science draws on top of tile entities (gas-centrifuge core,
 * turbine casing and rotor, control-rod rods, ...). This mirrors the equivalent
 * unbaker in Electrodynamics.
 *
 * <p>
 * MC 1.21.5 removed {@code StandaloneModelBaker}:
 * {@code ModelEvent.RegisterStandalone} now takes an
 * {@link UnbakedStandaloneModel} that declares its own dependencies and returns
 * whatever it bakes, mirroring how vanilla bakes block models. Each model file
 * here is an ordinary (parented) block model with no block-state variants, so
 * it is baked once with the identity rotation. The {@code
 * StandaloneModelKey} under which the result is registered and looked up
 * carries the same id, so identity matching between registration and lookup is
 * preserved.
 */
public record SimpleModelStandalone(Identifier modelId) implements UnbakedStandaloneModel<SimpleModelWrapper> {

    @Override
    public SimpleModelWrapper bake(@NonNull ModelBaker baker, @NonNull ModelDebugName name) {
	// MC 1.21.9+ widens SimpleModelWrapper.bake to return BlockModelPart, with a
	// missing-model fallback for unsupported atlases. These standalone models are
	// plain block-texture files that always bake to the wrapper; keeping the
	// instanceof preserves the StandaloneModelKey<SimpleModelWrapper> typing, and
	// anything unexpected fails loudly here instead of as a cast error at render
	// time.
	BlockStateModelPart part = SimpleModelWrapper.bake(baker, modelId, BlockModelRotation.IDENTITY);
	if (part instanceof SimpleModelWrapper wrapper)
	    return wrapper;
	throw new IllegalStateException("Standalone model " + modelId + " baked to " + part.getClass().getName());
    }

    @Override
    public void resolveDependencies(@NonNull Resolver resolver) {
	resolver.markDependency(modelId);
    }
}