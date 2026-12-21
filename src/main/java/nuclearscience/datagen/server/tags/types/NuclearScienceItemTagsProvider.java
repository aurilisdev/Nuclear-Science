package nuclearscience.datagen.server.tags.types;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import nuclearscience.NuclearScience;
import nuclearscience.common.tags.NuclearScienceTags;
import nuclearscience.datagen.server.tags.ValueTagAppender;
import nuclearscience.registers.NuclearScienceItems;

public class NuclearScienceItemTagsProvider extends ItemTagsProvider {

    public NuclearScienceItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
	super(output, lookupProvider, NuclearScience.ID);
    }

    // MC 26.2: tag datagen adds ResourceKeys, not runtime values. The covariant appender keeps the
    // value-based add(...) call sites below unchanged (same pattern as Electrodynamics).
    @Override
    protected ValueTagAppender<Item> tag(TagKey<Item> tag) {
	return new ValueTagAppender<>(super.tag(tag),
		value -> ResourceKey.create(Registries.ITEM, BuiltInRegistries.ITEM.getKey(value)));
    }

    @Override
    protected void addTags(Provider provider) {

	tag(ItemTags.HEAD_ARMOR).add(NuclearScienceItems.ITEM_HAZMATHELMET.get(),
		NuclearScienceItems.ITEM_REINFORCEDHAZMATHELMET.get());
	tag(ItemTags.CHEST_ARMOR).add(NuclearScienceItems.ITEM_HAZMATPLATE.get(),
		NuclearScienceItems.ITEM_REINFORCEDHAZMATPLATE.get());
	tag(ItemTags.LEG_ARMOR).add(NuclearScienceItems.ITEM_HAZMATLEGS.get(),
		NuclearScienceItems.ITEM_REINFORCEDHAZMATLEGS.get());
	tag(ItemTags.FOOT_ARMOR).add(NuclearScienceItems.ITEM_HAZMATBOOTS.get(),
		NuclearScienceItems.ITEM_REINFORCEDHAZMATBOOTS.get());

	tag(NuclearScienceTags.Items.CELL_EMPTY).add(NuclearScienceItems.ITEM_CELLEMPTY.get());
	tag(NuclearScienceTags.Items.CELL_HEAVYWATER).add(NuclearScienceItems.ITEM_CELLHEAVYWATER.get());
	tag(NuclearScienceTags.Items.CELL_DEUTERIUM).add(NuclearScienceItems.ITEM_CELLDEUTERIUM.get());
	tag(NuclearScienceTags.Items.CELL_TRITIUM).add(NuclearScienceItems.ITEM_CELLTRITIUM.get());
	tag(NuclearScienceTags.Items.CELL_ANTIMATTER_SMALL).add(NuclearScienceItems.ITEM_CELLANTIMATTERSMALL.get());
	tag(NuclearScienceTags.Items.CELL_ANTIMATTER_LARGE).add(NuclearScienceItems.ITEM_CELLANTIMATTERLARGE.get());
	tag(NuclearScienceTags.Items.CELL_ANTIMATTER_VERY_LARGE)
		.add(NuclearScienceItems.ITEM_CELLANTIMATTERVERYLARGE.get());
	tag(NuclearScienceTags.Items.CELL_DARK_MATTER).add(NuclearScienceItems.ITEM_CELLDARKMATTER.get());

	tag(NuclearScienceTags.Items.FUELROD_URANIUM_LOW_EN).add(NuclearScienceItems.ITEM_FUELHEUO2.get());
	tag(NuclearScienceTags.Items.FUELROD_URANIUM_HIGH_EN).add(NuclearScienceItems.ITEM_FUELLEUO2.get());
	tag(NuclearScienceTags.Items.FUELROD_PLUTONIUM).add(NuclearScienceItems.ITEM_FUELPLUTONIUM.get());
	tag(NuclearScienceTags.Items.FUELROD_SPENT).add(NuclearScienceItems.ITEM_FUELSPENT.get());

	tag(NuclearScienceTags.Items.DUST_THORIUM).add(NuclearScienceItems.ITEM_THORIANITEDUST.get());
	tag(NuclearScienceTags.Items.DUST_FISSILE).add(NuclearScienceItems.ITEM_FISSILEDUST.get());

	tag(NuclearScienceTags.Items.SALT_FISSILE).add(NuclearScienceItems.ITEM_FISSILE_SALT.get());

	tag(NuclearScienceTags.Items.OXIDE_PLUTONIUM).add(NuclearScienceItems.ITEM_PLUTONIUMOXIDE.get());
	tag(NuclearScienceTags.Items.OXIDE_ACTINIUM).add(NuclearScienceItems.ITEM_ACTINIUMOXIDE.get());

	tag(NuclearScienceTags.Items.NUGGET_POLONIUM).add(NuclearScienceItems.ITEM_POLONIUM210_CHUNK.get());

	tag(NuclearScienceTags.Items.PELLET_URANIUM235).add(NuclearScienceItems.ITEM_URANIUM235.get());
	tag(NuclearScienceTags.Items.PELLET_URANIUM238).add(NuclearScienceItems.ITEM_URANIUM238.get());
	tag(NuclearScienceTags.Items.PELLET_PLUTONIUM).add(NuclearScienceItems.ITEM_PLUTONIUM239.get());
	tag(NuclearScienceTags.Items.PELLET_POLONIUM).add(NuclearScienceItems.ITEM_POLONIUM210.get());
	tag(NuclearScienceTags.Items.PELLET_LIFHT4PUF3).add(NuclearScienceItems.ITEM_LIFHT4PUF3.get());
	tag(NuclearScienceTags.Items.PELLET_FLINAK).add(NuclearScienceItems.ITEM_FLINAK.get());
	tag(NuclearScienceTags.Items.PELLET_ACTINIUM225).add(NuclearScienceItems.ITEM_ACTINIUM225.get());

	tag(NuclearScienceTags.Items.YELLOW_CAKE).add(NuclearScienceItems.ITEM_YELLOWCAKE.get());

    }

}
