package work.lqdfxnet.lqdfxspmf.datagen;

import net.minecraft.advancements.Advancement;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.Tags;
import work.lqdfxnet.lqdfxspmf.block.ModBlocks;

public class ModRecipeProvider extends RecipeProvider {

    public ModRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
    }


    @Override
    protected void buildRecipes() {
        //List<ItemLike> passiveFarmItems = new ArrayList<>();

        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.PASSIVE_FARM_BLOCK.get())
                .pattern("   ")
                .pattern("HFH")
                .pattern("PPP")
                .define('H', Items.HAY_BLOCK)
                .define('F', Tags.BlockItems.FENCE_GATES_WOODEN.item())
                .define('P', ItemTags.PLANKS)
                .unlockedBy("has_hay_block", has(Items.HAY_BLOCK))
                .unlockedBy("has_log", has(ItemTags.LOGS))
                .save(output);

    }


}
