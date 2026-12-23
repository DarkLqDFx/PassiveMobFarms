package work.lqdfxnet.lqdfxspmf.tag;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import work.lqdfxnet.lqdfxspmf.lqdfxspmf;

public class ModTags {

    public static class Items {
        public static final TagKey<Item> FARM_TOTEMS = createTag("farm_totems");
        public static final TagKey<Item> FARM_TOOLS = createTag("farm_tools");
        public static final TagKey<Item> FARM_FOODS = createTag("farm_foods");

        private static TagKey<Item> createTag(String name) {
            return ItemTags.create(Identifier.fromNamespaceAndPath(lqdfxspmf.MODID, name));
        };


    }
}
