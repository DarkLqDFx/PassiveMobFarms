package work.lqdfxnet.passiveanimalfarm.functions;

import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.BundleContents;


import java.util.HashSet;
import java.util.Set;

/**
 * Shared logic for reading the Filter Item slot, which can hold either
 * a single item directly, or a Bundle containing a mix of items with anything
 * inside treated as a Basic Loot Function output blacklist.
 *
 * A plain item directly in the slot covers the common single-purpose case
 * (e.g. a lone Leather filtering a two-item cow loot table) without
 * requiring a bundle at all. A Bundle is only needed when filtering more
 * than one item type at once.
 *
 * NOTE: BundleContents#items() returns List<ItemStackTemplate> in this
 * version (not List<ItemStack>) - each entry's underlying Item is reached
 * via template.item().value(), since item() returns a Holder<Item>.
 */
public final class FilterItemUtil {

    private FilterItemUtil() {
    }

    /** True if the filter slot - directly, or inside a bundle - contains the given item. */
    public static boolean containsItem(ItemStack filterStack, TagKey<Item> target) {
        if (filterStack.isEmpty()) {
            return false;
        }
        if (filterStack.is(target)) {
            return true;
        }
        BundleContents contents = filterStack.get(DataComponents.BUNDLE_CONTENTS);
        if (contents != null) {
            for (ItemStackTemplate template : contents.items()) {
                if (template.item().is(target)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Every item in the filter slot either single direct item,
     * or everything inside a bundle. This is the Basic Loot
     * Function output blacklist.
     *
     * ** Removing Void_EGG/EGG_CARTON from mod. No need for reserved item?
     * ** Lack of Item from "Tags.Items.EGGS" will allow collection, any
     *      item for the tag will cause all items to be blacklisted
     */
    public static Set<Item> getBlacklist(ItemStack filterStack, Item... reserved) {
        Set<Item> blacklist = new HashSet<>();
        if (filterStack.isEmpty()) {
            return blacklist;
        }

        BundleContents contents = filterStack.get(DataComponents.BUNDLE_CONTENTS);
        if (contents != null) {
            for (ItemStackTemplate template : contents.items()) {
                Item item = template.item().value();
                if (!isReserved(item, reserved)) {
                    blacklist.add(item);
                }
            }
        } else if (!isReserved(filterStack.getItem(), reserved)) {
            blacklist.add(filterStack.getItem());
        }

        return blacklist;
    }

    private static boolean isReserved(Item item, Item[] reserved) {
        for (Item r : reserved) {
            if (item == r) {
                return true;
            }
        }
        return false;
    }
}
