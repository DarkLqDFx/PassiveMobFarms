package work.lqdfxnet.passiveanimalfarm.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import work.lqdfxnet.passiveanimalfarm.item.ModItems;
import work.lqdfxnet.passiveanimalfarm.tag.ModItemTags;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
    public ModItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        tag(ModItemTags.FARM_TOTEMS)
                .add(ModItems.chickenTotem.asResourceKey())
                .add(ModItems.cowTotem.asResourceKey())
                .add(ModItems.pigTotem.asResourceKey())
                .add(ModItems.sheepTotem.asResourceKey());

        tag(ModItemTags.FARM_TOOLS)
                .forceAddTag(ItemTags.AXES)
                .forceAddTag(ItemTags.SWORDS)
                .add(Items.SHEARS.builtInRegistryHolder().key());

        tag(ModItemTags.FARM_FOODS)
                .forceAddTag(ItemTags.CHICKEN_FOOD)
                .forceAddTag(ItemTags.COW_FOOD)
                .forceAddTag(ItemTags.PIG_FOOD)
                .forceAddTag(ItemTags.SHEEP_FOOD);
    }
}
