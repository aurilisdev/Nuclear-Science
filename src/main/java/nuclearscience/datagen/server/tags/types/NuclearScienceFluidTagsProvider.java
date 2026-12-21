package nuclearscience.datagen.server.tags.types;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import nuclearscience.NuclearScience;
import nuclearscience.common.tags.NuclearScienceTags;
import nuclearscience.datagen.server.tags.ValueTagAppender;
import nuclearscience.registers.NuclearScienceFluids;

public class NuclearScienceFluidTagsProvider extends FluidTagsProvider {

    public NuclearScienceFluidTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
	super(output, lookupProvider, NuclearScience.ID);
    }

    // MC 26.2: tag datagen adds ResourceKeys, not runtime values. The covariant appender keeps the
    // value-based add(...) call sites below unchanged (same pattern as Electrodynamics).
    @Override
    protected ValueTagAppender<Fluid> tag(TagKey<Fluid> tag) {
	return new ValueTagAppender<>(super.tag(tag),
		value -> ResourceKey.create(Registries.FLUID, BuiltInRegistries.FLUID.getKey(value)));
    }

    @Override
    protected void addTags(Provider provider) {

	tag(NuclearScienceTags.Fluids.IODINE_SOLUTION).add(NuclearScienceFluids.FLUID_IODINESOLUTION.get());
	tag(NuclearScienceTags.Fluids.METHANOL).add(NuclearScienceFluids.FLUID_METHANOL.get());
	tag(NuclearScienceTags.Fluids.DECONTAMINATION_FOAM).add(NuclearScienceFluids.FLUID_DECONTAMINATIONFOAM.get());
	tag(NuclearScienceTags.Fluids.URANIUM_HEXAFLUORIDE).add(NuclearScienceFluids.FLUID_URANIUMHEXAFLUORIDE.get());

    }

}
