package work.lqdfxnet.passiveanimalfarm.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import work.lqdfxnet.passiveanimalfarm.PassiveAnimalFarm;
import work.lqdfxnet.passiveanimalfarm.block.ModBlocks;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends FabricRecipeProvider {
    public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registryLookup,
                                                   BootstrapContext<Recipe<?>> recipes,
                                                   BootstrapContext<Advancement> advancements) {
        return new RecipeProvider(recipes, advancements) {
            @Override
            public void buildRecipes() {
                shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.passiveFarmBlock)
                        .pattern("   ")
                        .pattern("HFH")
                        .pattern("PPP")
                        .define('H', Items.HAY_BLOCK)
                        .define('F', ConventionalItemTags.WOODEN_FENCE_GATES)
                        .define('P', ItemTags.PLANKS)
                        .unlockedBy("has_hay_block", has(Items.HAY_BLOCK))
                        .unlockedBy("has_log", has(ItemTags.LOGS))
                        .save(output);
            }
        };
    }

    @Override
    public String getName() {
        return PassiveAnimalFarm.MOD_ID;
    }
}
