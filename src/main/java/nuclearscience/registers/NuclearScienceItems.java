package nuclearscience.registers;

import java.util.ArrayList;
import java.util.List;

import electrodynamics.registers.ElectrodynamicsItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nuclearscience.NuclearScience;
import nuclearscience.common.block.subtype.SubtypeElectromagent;
import nuclearscience.common.block.subtype.SubtypeIrradiatedBlock;
import nuclearscience.common.block.subtype.SubtypeMoltenSaltPipe;
import nuclearscience.common.block.subtype.SubtypeNuclearMachine;
import nuclearscience.common.block.subtype.SubtypeRadiationShielding;
import nuclearscience.common.block.subtype.SubtypeReactorLogisticsCable;
import nuclearscience.common.item.ItemAntimatter;
import nuclearscience.common.item.ItemCanisterLead;
import nuclearscience.common.item.ItemFrequencyCard;
import nuclearscience.common.item.ItemGeigerCounter;
import nuclearscience.common.item.ItemHazmatArmor;
import voltaic.api.creativetab.CreativeTabSupplier;
import voltaic.api.registration.BulkDeferredHolder;
import voltaic.common.blockitem.BlockItemDescriptable;
import voltaic.common.item.ItemAntidote;
import voltaic.common.item.ItemIodineTablet;
import voltaic.common.item.ItemVoltaic;
import voltaic.prefab.item.ElectricItemProperties;
import voltaic.prefab.utilities.object.TransferPack;

public class NuclearScienceItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, NuclearScience.ID);

    /* BLOCKS */

    public static final BulkDeferredHolder<Item, BlockItemDescriptable, SubtypeRadiationShielding> ITEMS_RADIATION_SHIELDING = new BulkDeferredHolder<>(
	    SubtypeRadiationShielding.values(),
	    subtype -> ITEMS.register(subtype.tag(),
		    () -> new BlockItemDescriptable(NuclearScienceBlocks.BLOCKS_RADIATION_SHIELDING.getValue(subtype),
			    new Item.Properties(), NuclearScienceCreativeTabs.MAIN)));

    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_TURBINE = ITEMS.register("turbine",
	    () -> new BlockItemDescriptable(NuclearScienceBlocks.BLOCK_TURBINE.get(), new Item.Properties(),
		    NuclearScienceCreativeTabs.MAIN));

    public static final BulkDeferredHolder<Item, BlockItemDescriptable, SubtypeNuclearMachine> ITEMS_NUCLEARMACHINE = new BulkDeferredHolder<>(
	    SubtypeNuclearMachine.values(),
	    subtype -> ITEMS.register(subtype.tag(),
		    () -> new BlockItemDescriptable(NuclearScienceBlocks.BLOCKS_NUCLEARMACHINE.getValue(subtype),
			    new Item.Properties(), NuclearScienceCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, BlockItemDescriptable, SubtypeMoltenSaltPipe> ITEMS_MOLTENSALTPIPTE = new BulkDeferredHolder<>(
	    SubtypeMoltenSaltPipe.values(),
	    subtype -> ITEMS.register(subtype.tag(),
		    () -> new BlockItemDescriptable(NuclearScienceBlocks.BLOCKS_MOLTENSALTPIPE.getValue(subtype),
			    new Item.Properties(), NuclearScienceCreativeTabs.MAIN)));
    public static final BulkDeferredHolder<Item, BlockItemDescriptable, SubtypeReactorLogisticsCable> ITEMS_REACTORLOGISTICSCABLE = new BulkDeferredHolder<>(
	    SubtypeReactorLogisticsCable.values(),
	    subtype -> ITEMS.register(subtype.tag(),
		    () -> new BlockItemDescriptable(NuclearScienceBlocks.BLOCKS_REACTORLOGISTICSCABLE.getValue(subtype),
			    new Item.Properties(), NuclearScienceCreativeTabs.MAIN)));

    public static final BulkDeferredHolder<Item, BlockItemDescriptable, SubtypeElectromagent> ITEMS_ELECTROMAGNET = new BulkDeferredHolder<>(
	    SubtypeElectromagent.values(),
	    subtype -> ITEMS.register(subtype.tag(),
		    () -> new BlockItemDescriptable(NuclearScienceBlocks.BLOCKS_ELECTROMAGENT.getValue(subtype),
			    new Item.Properties(), NuclearScienceCreativeTabs.MAIN)));

    // public static final DeferredHolder<Item, BlockItemDescriptable>
    // ITEM_ELECTROMAGNET = ITEMS.register("electromagnet", () -> new
    // BlockItemDescriptable(NuclearScienceBlocks.BLOCK_ELECTROMAGNET.get(), new
    // Item.Properties(), NuclearScienceCreativeTabs.MAIN));
    // public static final DeferredHolder<Item, BlockItemDescriptable>
    // ITEM_ELECTROMAGNETICGLASS = ITEMS.register("electromagneticglass", () -> new
    // BlockItemDescriptable(NuclearScienceBlocks.BLOCK_ELECTROMAGNETICGLASS.get(),
    // new Item.Properties(), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_ELECTROMAGNETICBOOSTER = ITEMS.register(
	    "electromagneticbooster",
	    () -> new BlockItemDescriptable(NuclearScienceBlocks.BLOCK_ELECTORMAGNETICBOOSTER.get(),
		    new Item.Properties(), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_ELECTROMAGNETICSWITCH = ITEMS.register(
	    "electromagneticswitch",
	    () -> new BlockItemDescriptable(NuclearScienceBlocks.BLOCK_ELECTROMAGNETICSWITCH.get(),
		    new Item.Properties(), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_ELECTROMAGNETICGATEWAY = ITEMS.register(
	    "electromagneticgateway",
	    () -> new BlockItemDescriptable(NuclearScienceBlocks.BLOCK_ELECTROMAGNETICGATEWAY.get(),
		    new Item.Properties(), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_ELECTROMAGNETICDIODE = ITEMS.register(
	    "electromagneticdiode",
	    () -> new BlockItemDescriptable(NuclearScienceBlocks.BLOCK_ELECTROMAGNETICDIODE.get(),
		    new Item.Properties(), NuclearScienceCreativeTabs.MAIN));

    public static final DeferredHolder<Item, BlockItemDescriptable> ITEM_MELTEDREACTOR = ITEMS.register("meltedreactor",
	    () -> new BlockItemDescriptable(NuclearScienceBlocks.BLOCK_MELTEDREACTOR.get(), new Item.Properties(),
		    null));
    public static final BulkDeferredHolder<Item, BlockItemDescriptable, SubtypeIrradiatedBlock> ITEMS_IRRADIATED = new BulkDeferredHolder<>(
	    SubtypeIrradiatedBlock.values(),
	    subtype -> ITEMS.register(subtype.tag(),
		    () -> new BlockItemDescriptable(NuclearScienceBlocks.BLOCKS_IRRADIATED.getValue(subtype),
			    new Item.Properties(), null)));

    /*
     * 1.21.4: Item.<init> consumes the registry key from Properties
     * (effectiveDescriptionId / effectiveModel), so every item needs an id or
     * construction throws "Item id not set". DeferredRegister's
     * Function<ResourceLocation, ...> overloads inject the namespace-prefixed id,
     * and these helpers put it on the properties. Block items are exempt: Volt's
     * BlockItemVoltaic derives the item id from the block key itself.
     */
    private static Item.Properties itemProps(ResourceLocation id) {
	return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id));
    }

    // ElectricItemProperties' fluent methods are not covariant, so the cast goes
    // round the head.
    private static ElectricItemProperties electricProps(ResourceLocation id) {
	return (ElectricItemProperties) new ElectricItemProperties().setId(ResourceKey.create(Registries.ITEM, id));
    }

    /* ITEMS */

    public static final DeferredHolder<Item, Item> ITEM_URANIUM235 = ITEMS.register("uranium235",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_URANIUM238 = ITEMS.register("uranium238",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_PLUTONIUM239 = ITEMS.register("plutonium239",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_POLONIUM210 = ITEMS.register("polonium210",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_ACTINIUM225 = ITEMS.register("actinium225",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_LIFHT4PUF3 = ITEMS.register("lifthf4uf4",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_FLINAK = ITEMS.register("flinak",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_YELLOWCAKE = ITEMS.register("yellowcake",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_FISSILEDUST = ITEMS.register("fissiledust",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_FISSILE_SALT = ITEMS.register("fissilesalt",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_PLUTONIUMOXIDE = ITEMS.register("plutoniumoxide",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_POLONIUM210_CHUNK = ITEMS.register("polonium210chunk",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_THORIANITEDUST = ITEMS.register("thorianitedust",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_ACTINIUMOXIDE = ITEMS.register("actiniumoxide",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));

    public static final DeferredHolder<Item, Item> ITEM_FUELLEUO2 = ITEMS.register("fuelleuo2",
	    id -> new ItemVoltaic(itemProps(id).stacksTo(1).durability(26000), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_FUELHEUO2 = ITEMS.register("fuelheuo2",
	    id -> new ItemVoltaic(itemProps(id).stacksTo(1).durability(24000), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_FUELPLUTONIUM = ITEMS.register("fuelplutonium",
	    id -> new ItemVoltaic(itemProps(id).stacksTo(1).durability(120000), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_FUELSPENT = ITEMS.register("fuelspent",
	    id -> new ItemVoltaic(itemProps(id).stacksTo(1), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_CELLEMPTY = ITEMS.register("cellempty",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_CELLDEUTERIUM = ITEMS.register("celldeuterium",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_CELLTRITIUM = ITEMS.register("celltritium",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_CELLHEAVYWATER = ITEMS.register("cellheavywater",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_CELLELECTROMAGNETIC = ITEMS.register("cellelectromagnetic",
	    id -> new ItemVoltaic(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_CELLANTIMATTERSMALL = ITEMS.register("cellantimattersmall",
	    id -> new ItemAntimatter(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_CELLANTIMATTERLARGE = ITEMS.register("cellantimatterlarge",
	    id -> new ItemAntimatter(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_CELLANTIMATTERVERYLARGE = ITEMS.register(
	    "cellantimatterverylarge", id -> new ItemAntimatter(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_CELLDARKMATTER = ITEMS.register("celldarkmatter",
	    id -> new ItemAntimatter(itemProps(id).durability(12), NuclearScienceCreativeTabs.MAIN));

    public static final DeferredHolder<Item, Item> ITEM_GEIGERCOUNTER = ITEMS.register("geigercounter",
	    id -> new ItemGeigerCounter((ElectricItemProperties) electricProps(id).capacity(1666666.66667)
		    .extract(TransferPack.joulesVoltage(694.4444444458333, 120.0))
		    .receive(TransferPack.joulesVoltage(694.4444444458333, 120.0)).setIsEnergyStorageOnly().stacksTo(1),
		    NuclearScienceCreativeTabs.MAIN, item -> ElectrodynamicsItems.ITEM_BATTERY.get()));
    // 1.21.4: the armor durability now comes from the ArmorMaterial record
    // (per-type
    // via ArmorType.unitDurability), so the old per-item .durability(26000) /
    // .durability(26000 * 5) values were dropped; see NuclearScienceArmorMaterials.
    public static final DeferredHolder<Item, Item> ITEM_HAZMATHELMET = ITEMS.register("hazmathelmet",
	    id -> new ItemHazmatArmor(NuclearScienceArmorMaterials.HAZMAT_BASE, ArmorType.HELMET, itemProps(id),
		    NuclearScienceCreativeTabs.MAIN, 1000, 1, "hazmatarmor"));
    public static final DeferredHolder<Item, Item> ITEM_HAZMATPLATE = ITEMS.register("hazmatplate",
	    id -> new ItemHazmatArmor(NuclearScienceArmorMaterials.HAZMAT_BASE, ArmorType.CHESTPLATE, itemProps(id),
		    NuclearScienceCreativeTabs.MAIN, 1000, 1, "hazmatarmor"));
    public static final DeferredHolder<Item, Item> ITEM_HAZMATLEGS = ITEMS.register("hazmatlegs",
	    id -> new ItemHazmatArmor(NuclearScienceArmorMaterials.HAZMAT_BASE, ArmorType.LEGGINGS, itemProps(id),
		    NuclearScienceCreativeTabs.MAIN, 1000, 1, "hazmatarmor"));
    public static final DeferredHolder<Item, Item> ITEM_HAZMATBOOTS = ITEMS.register("hazmatboots",
	    id -> new ItemHazmatArmor(NuclearScienceArmorMaterials.HAZMAT_BASE, ArmorType.BOOTS, itemProps(id),
		    NuclearScienceCreativeTabs.MAIN, 1000, 1, "hazmatarmor"));
    public static final DeferredHolder<Item, Item> ITEM_REINFORCEDHAZMATHELMET = ITEMS
	    .register("reinforcedhazmathelmet",
		    id -> new ItemHazmatArmor(NuclearScienceArmorMaterials.HAZMAT_REINFORCED, ArmorType.HELMET,
			    itemProps(id).stacksTo(1), NuclearScienceCreativeTabs.MAIN, 1000, 1,
			    "reinforcedhazmatarmor"));
    public static final DeferredHolder<Item, Item> ITEM_REINFORCEDHAZMATPLATE = ITEMS.register("reinforcedhazmatplate",
	    id -> new ItemHazmatArmor(NuclearScienceArmorMaterials.HAZMAT_REINFORCED, ArmorType.CHESTPLATE,
		    itemProps(id).stacksTo(1), NuclearScienceCreativeTabs.MAIN, 1000, 1, "reinforcedhazmatarmor"));
    public static final DeferredHolder<Item, Item> ITEM_REINFORCEDHAZMATLEGS = ITEMS.register("reinforcedhazmatlegs",
	    id -> new ItemHazmatArmor(NuclearScienceArmorMaterials.HAZMAT_REINFORCED, ArmorType.LEGGINGS,
		    itemProps(id).stacksTo(1), NuclearScienceCreativeTabs.MAIN, 1000, 1, "reinforcedhazmatarmor"));
    public static final DeferredHolder<Item, Item> ITEM_REINFORCEDHAZMATBOOTS = ITEMS.register("reinforcedhazmatboots",
	    id -> new ItemHazmatArmor(NuclearScienceArmorMaterials.HAZMAT_REINFORCED, ArmorType.BOOTS,
		    itemProps(id).stacksTo(1), NuclearScienceCreativeTabs.MAIN, 1000, 1, "reinforcedhazmatarmor"));
    public static final DeferredHolder<Item, Item> ITEM_ANTIDOTE = ITEMS.register("antidote",
	    id -> new ItemAntidote(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_IODINETABLET = ITEMS.register("iodinetablet",
	    id -> new ItemIodineTablet(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_FREQUENCYCARD = ITEMS.register("frequencycard",
	    id -> new ItemFrequencyCard(itemProps(id), NuclearScienceCreativeTabs.MAIN));
    public static final DeferredHolder<Item, Item> ITEM_CANISTERLEAD = ITEMS.register("canisterlead",
	    id -> new ItemCanisterLead(itemProps(id).stacksTo(1), NuclearScienceCreativeTabs.MAIN));

    @EventBusSubscriber(value = Dist.CLIENT, modid = NuclearScience.ID)
    private static class NuclearCreativeRegistry {

	@SubscribeEvent
	public static void registerItems(BuildCreativeModeTabContentsEvent event) {

	    ITEMS.getEntries().forEach(reg -> {

		CreativeTabSupplier supplier = (CreativeTabSupplier) reg.get();

		if (supplier.hasCreativeTab() && supplier.isAllowedInCreativeTab(event.getTab())) {
		    List<ItemStack> toAdd = new ArrayList<>();
		    supplier.addCreativeModeItems(event.getTab(), toAdd);
		    event.acceptAll(toAdd);
		}

	    });

	}

    }

}
