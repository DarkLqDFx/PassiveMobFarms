package work.lqdfxnet.lqdfxspmf.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.lqdfxspmf.item.ModItems;
import work.lqdfxnet.lqdfxspmf.lqdfxspmf;
import work.lqdfxnet.lqdfxspmf.tag.ModTags;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends ItemTagsProvider {
    public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, lqdfxspmf.MODID);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider registries) {
        tag(ModTags.Items.FARM_TOTEMS)
                .add(ModItems.CHICKEN_TOTEM.key())
                .add(ModItems.COW_TOTEM.key())
                .add(ModItems.PIG_TOTEM.key())
                .add(ModItems.SHEEP_TOTEM.key());

        tag(ModTags.Items.FARM_TOOLS)
                .addTag(ItemTags.AXES)
                .addTag(ItemTags.SWORDS)
                .add(key(Items.SHEARS));

        tag(ModTags.Items.FARM_FOODS)
                .addTag(ItemTags.CHICKEN_FOOD)
                .addTag(ItemTags.COW_FOOD)
                .addTag(ItemTags.PIG_FOOD)
                .addTag(ItemTags.SHEEP_FOOD);
    }

    private static ResourceKey<Item> key(Item item) {
        return item.builtInRegistryHolder().key();
    }

}
