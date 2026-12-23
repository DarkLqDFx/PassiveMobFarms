package work.lqdfxnet.lqdfxspmf.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import work.lqdfxnet.lqdfxspmf.item.ModItems;
import work.lqdfxnet.lqdfxspmf.lqdfxspmf;
import work.lqdfxnet.lqdfxspmf.tag.ModTags;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends ItemTagsProvider {
    public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, lqdfxspmf.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(ModTags.Items.FARM_TOTEMS)
                .add(ModItems.CHICKEN_TOTEM.get())
                .add(ModItems.COW_TOTEM.get())
                .add(ModItems.PIG_TOTEM.get())
                .add(ModItems.SHEEP_TOTEM.get());

        tag(ModTags.Items.FARM_TOOLS)
                .addTag(ItemTags.AXES)
                .addTag(ItemTags.SWORDS);

        tag(ModTags.Items.FARM_FOODS)
                .addTag(ItemTags.CHICKEN_FOOD)
                .addTag(ItemTags.COW_FOOD)
                .addTag(ItemTags.PIG_FOOD)
                .addTag(ItemTags.SHEEP_FOOD);
    }


}
