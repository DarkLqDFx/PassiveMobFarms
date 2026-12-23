package work.lqdfxnet.passiveanimalfarm.tag;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import static work.lqdfxnet.passiveanimalfarm.PassiveAnimalFarm.id;

public class ModItemTags {
    public static final TagKey<Item> FARM_TOTEMS = TagKey.create(Registries.ITEM, id("farm_totems"));
    public static final TagKey<Item> FARM_TOOLS = TagKey.create(Registries.ITEM, id("farm_tools"));
    public static final TagKey<Item> FARM_FOODS = TagKey.create(Registries.ITEM, id("farm_foods"));
}
