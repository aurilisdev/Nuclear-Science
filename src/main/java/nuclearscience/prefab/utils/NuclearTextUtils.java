package nuclearscience.prefab.utils;

import static electrodynamics.prefab.utilities.ElectroTextUtils.ADVANCEMENT_BASE;
import static electrodynamics.prefab.utilities.ElectroTextUtils.BLOCK_BASE;
import static electrodynamics.prefab.utilities.ElectroTextUtils.CREATIVE_TAB;
import static electrodynamics.prefab.utilities.ElectroTextUtils.GAS_BASE;
import static electrodynamics.prefab.utilities.ElectroTextUtils.GUIDEBOOK_BASE;
import static electrodynamics.prefab.utilities.ElectroTextUtils.GUI_BASE;
import static electrodynamics.prefab.utilities.ElectroTextUtils.JEI_BASE;
import static electrodynamics.prefab.utilities.ElectroTextUtils.JEI_INFO_FLUID;
import static electrodynamics.prefab.utilities.ElectroTextUtils.JEI_INFO_ITEM;
import static electrodynamics.prefab.utilities.ElectroTextUtils.MESSAGE_BASE;
import static electrodynamics.prefab.utilities.ElectroTextUtils.TOOLTIP_BASE;

// MC 26.2: I18n#exists is gone; Language exposes the same check as has(...).
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import nuclearscience.NuclearScience;

/**
 * I will see about condensing this into a single class later, for now this
 * works
 * 
 * @author skip999
 *
 */
public class NuclearTextUtils {

    // 1.21.4: Item.getDescription() was removed; display names are data-driven now
    // and
    // can only be read off a stack, so guidebook/tooltip code goes through this
    // helper.
    public static Component itemName(Item item) {
	return new ItemStack(item).getHoverName();
    }

    public static MutableComponent tooltip(String key, Object... additional) {
	return translated(TOOLTIP_BASE, key, additional);
    }

    public static MutableComponent guidebook(String key, Object... additional) {
	return translated(GUIDEBOOK_BASE, key, additional);
    }

    public static MutableComponent gui(String key, Object... additional) {
	return translated(GUI_BASE, key, additional);
    }

    public static MutableComponent chatMessage(String key, Object... additional) {
	return translated(MESSAGE_BASE, key, additional);
    }

    public static MutableComponent jeiTranslated(String key, Object... additional) {
	return Component.translatable(JEI_BASE + "." + key, additional);
    }

    public static MutableComponent jeiItemTranslated(String key, Object... additional) {
	return jeiTranslated(JEI_INFO_ITEM + "." + key, additional);
    }

    public static MutableComponent jeiFluidTranslated(String key, Object... additional) {
	return jeiTranslated(JEI_INFO_FLUID + "." + key, additional);
    }

    public static MutableComponent block(String key, Object... additional) {
	return translated(BLOCK_BASE, key, additional);
    }

    public static MutableComponent gas(String key, Object... additional) {
	return translated(GAS_BASE, key, additional);
    }

    public static MutableComponent advancement(String key, Object... additional) {
	return translated(ADVANCEMENT_BASE, key, additional);
    }

    public static MutableComponent creativeTab(String key, Object... additional) {
	return translated(CREATIVE_TAB, key, additional);
    }

    public static MutableComponent translated(String base, String key, Object... additional) {
	return Component.translatable(base + "." + NuclearScience.ID + "." + key, additional);
    }

    public static boolean guiExists(String key) {
	return translationExists(GUI_BASE, key);
    }

    public static boolean tooltipExists(String key) {
	return translationExists(TOOLTIP_BASE, key);
    }

    public static boolean translationExists(String base, String key) {
	return Language.getInstance().has(base + "." + NuclearScience.ID + "." + key);
    }

}
