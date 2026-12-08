package nuclearscience.registers;

import java.util.Map;

import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.neoforge.common.Tags;
import nuclearscience.common.item.ItemHazmatArmor;
import voltaic.common.tags.VoltaicTags;

public class NuclearScienceArmorMaterials {

    // 1.21.4 port notes for the hazmat armor:
    // - ArmorMaterial is a plain data record now and Registries.ARMOR_MATERIAL no
    // longer exists, so these are ordinary constants instead of a DeferredRegister.
    // - The old ArmorMaterial.Layer list (which carried the per-item texture) is
    // gone.
    // The hazmat visuals are bound through the
    // IClientItemExtensions.getArmorTexture
    // hook in NuclearScienceClientRegister instead, so both materials reuse a
    // vanilla
    // non-dyeable equipment asset for layer/tint.
    // - Repair: the 1.21.1 record stored a repair Supplier that was never applied
    // to
    // the item properties, so the suit could not actually be repaired in an anvil.
    // humanoidProperties() applies the tag automatically in 1.21.4, so the declared
    // ingredients are wired through now.
    // - Durability: per-type durability is ArmorType.unitDurability * base (units
    // are
    // 11/16/15/13 for helmet/chestplate/leggings/boots). The 1.21.1 items each
    // carried
    // Item.Properties.durability(26000) uniformly, because the old material had no
    // durability at all and ArmorItem used the properties verbatim. A single base
    // cannot reproduce that for every slot, so the chestplate is used as the anchor
    // (the same convention Electrodynamics uses): 1625 gives 26000 chestplate,
    // 17875
    // helmet, 24375 leggings and 21125 boots; 8125 gives 130000 for the reinforced
    // chestplate. The per-item durability() calls can no longer override the
    // material
    // and were dropped from NuclearScienceItems.
    // - Enchantment value: the old materials used 0 (effectively unenchantable). MC
    // 1.21.4 always applies an Enchantable component through humanoidProperties and
    // rejects values <= 0, so 1 is the closest equivalent.
    private static final ResourceKey<EquipmentAsset> LAYER_ASSET = EquipmentAssets.IRON;

    private static final TagKey<Item> REPAIR_LEATHER = Tags.Items.LEATHERS;
    private static final TagKey<Item> REPAIR_LEAD_PLATE = VoltaicTags.Items.PLATE_LEAD;

    public static final ArmorMaterial HAZMAT_BASE = register("hazmat_base", ItemHazmatArmor.DEFENSE_MAP_BASE, 1625,
	    REPAIR_LEATHER);
    public static final ArmorMaterial HAZMAT_REINFORCED = register("hazmat_reinforced",
	    ItemHazmatArmor.DEFENSE_MAP_REINFORCED, 8125, REPAIR_LEAD_PLATE);

    private static ArmorMaterial register(String name, Map<ArmorType, Integer> slotMap, int durabilityBase,
	    TagKey<Item> repairIngredient) {
	return new ArmorMaterial(durabilityBase, slotMap, 1, SoundEvents.ARMOR_EQUIP_LEATHER, 0, 0, repairIngredient,
		LAYER_ASSET);
    }

}
