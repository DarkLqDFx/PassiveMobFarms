package work.lqdfxnet.lqdfxspmf.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import work.lqdfxnet.lqdfxspmf.block.ModBlocks;
import work.lqdfxnet.lqdfxspmf.item.ModItems;
import work.lqdfxnet.lqdfxspmf.lqdfxspmf;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends BlockTagsProvider {

    public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, lqdfxspmf.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.PASSIVE_FARM_BLOCK.get());
    }
}
