package nuclearscience.common.item;

import java.util.EnumMap;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import nuclearscience.NuclearScience;
import voltaic.api.radiation.util.IHazmatSuit;
import voltaic.common.item.gear.ItemVoltaicArmor;

public class ItemHazmatArmor extends ItemVoltaicArmor implements IHazmatSuit {

    // 1.21.4: ArmorItem.Type moved to net.minecraft.world.item.equipment.ArmorType.
    public static final EnumMap<ArmorType, Integer> DEFENSE_MAP_BASE = Util.make(new EnumMap<>(ArmorType.class),
	    map -> {
		map.put(ArmorType.HELMET, 2);
		map.put(ArmorType.CHESTPLATE, 2);
		map.put(ArmorType.LEGGINGS, 2);
		map.put(ArmorType.BOOTS, 2);
	    });

    public static final EnumMap<ArmorType, Integer> DEFENSE_MAP_REINFORCED = Util.make(new EnumMap<>(ArmorType.class),
	    map -> {
		map.put(ArmorType.HELMET, 4);
		map.put(ArmorType.CHESTPLATE, 4);
		map.put(ArmorType.LEGGINGS, 4);
		map.put(ArmorType.BOOTS, 4);
	    });

    private final double radiationProtection;
    private final double radiationStrengthProtection;

    private final ResourceLocation armorTexture;

    public ItemHazmatArmor(ArmorMaterial materialIn, ArmorType slot, Properties properties,
	    Holder<CreativeModeTab> creativeTab, double radiationProtection, double radiationStrengthRating,
	    String armorTexture) {
	super(materialIn, slot, properties, creativeTab);
	this.radiationProtection = radiationProtection;
	radiationStrengthProtection = radiationStrengthRating;
	this.armorTexture = NuclearScience.rl("textures/models/armor/" + armorTexture + ".png");
    }

    @Override
    public double getRadResistance() {
	return radiationProtection;
    }

    @Override
    public double getRadStrengthProtection() {
	return radiationStrengthProtection;
    }

    // 1.21.4: Item.getArmorTexture(stack, entity, slot, ArmorMaterial.Layer,
    // boolean)
    // was removed together with ArmorMaterial.Layer. The suit texture is now
    // exposed
    // to the renderer through IClientItemExtensions.getArmorTexture, which is bound
    // to
    // these items in NuclearScienceClientRegister.
    public ResourceLocation getHazmatArmorTexture() {
	return armorTexture;
    }

}
