package work.lqdfxnet.lqdfxspmf.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;
import work.lqdfxnet.lqdfxspmf.block.ModBlocks;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {

    public ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }


    @Override
    protected void buildRecipes() {
        //List<ItemLike> passiveFarmItems = new ArrayList<>();

        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.PASSIVE_FARM_BLOCK.get())
                .pattern("   ")
                .pattern("HFH")
                .pattern("PPP")
                .define('H', Items.HAY_BLOCK)
                .define('F', Tags.Items.FENCES_WOODEN)
                .define('P', ItemTags.PLANKS)
                .unlockedBy("has_hay_block", has(Items.HAY_BLOCK))
                .unlockedBy("has_log", has(ItemTags.LOGS))
                .save(output);
        /*
        shaped(RecipeCategory.MISC, ModItems.VOID_EGG,9)
                .pattern("EEE")
                .pattern("EOE")
                .pattern("EEE")
                .define('E', Tags.Items.EGGS)
                .define('O', Blocks.OBSIDIAN)
                .unlockedBy("has_egg", has(ItemTags.EGGS))
                .unlockedBy(getHasName(Blocks.OBSIDIAN), has(Blocks.OBSIDIAN))
                .save(output);

        shaped(RecipeCategory.MISC, ModItems.EGG_CARTON,1)
                .pattern("   ")
                .pattern("EEE")
                .pattern("BBB")
                .define('E', Tags.Items.EGGS)
                .define('B', Items.BAMBOO)
                .unlockedBy("has_egg", has(ItemTags.EGGS))
                .unlockedBy("has_bamboo", has(Items.BAMBOO))
                .save(output);
         */
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
            super(packOutput, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "LqDFxnet Recipes";
        }
    }

}
