package work.lqdfxnet.lqdfxspmf.datagen;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import work.lqdfxnet.lqdfxspmf.block.ModBlocks;
import work.lqdfxnet.lqdfxspmf.block.custom.PassiveFarmBlock;
import work.lqdfxnet.lqdfxspmf.item.ModItems;
import work.lqdfxnet.lqdfxspmf.lqdfxspmf;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, lqdfxspmf.MODID);
    }


    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {

        /* Item Models - FlatItem */
        //itemModels.generateFlatItem(ModItems.VOID_EGG.get(), ModelTemplates.FLAT_ITEM);
        //itemModels.generateFlatItem(ModItems.EGG_CARTON.get(), ModelTemplates.FLAT_ITEM);

        /* Item Models - Custom */
        itemModels.declareCustomModelItem(ModItems.CHICKEN_TOTEM.get());
        itemModels.declareCustomModelItem(ModItems.COW_TOTEM.get());
        itemModels.declareCustomModelItem(ModItems.PIG_TOTEM.get());
        itemModels.declareCustomModelItem(ModItems.SHEEP_TOTEM.get());


        /* Block Models - Custom */
        /*
        // Old code for Block Model - Kept in case needed for example in future
        blockModels.blockStateOutput.accept(
                BlockModelGenerators.createSimpleBlock(ModBlocks.PASSIVE_FARM_BLOCK.get(),
                BlockModelGenerators.plainVariant(Identifier.fromNamespaceAndPath(lqdfxspmf.MODID, "block/passive_farm_block"))));
        */

        blockModels.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(ModBlocks.PASSIVE_FARM_BLOCK.get())
                        .with(PropertyDispatch.initial(PassiveFarmBlock.BREEDING_LEVEL)
                                .generate(level -> BlockModelGenerators.plainVariant(
                                        Identifier.fromNamespaceAndPath(lqdfxspmf.MODID, "block/passive_farm_block_" + level))))

        );
        itemModels.declareCustomModelItem(ModBlocks.PASSIVE_FARM_BLOCK.get().asItem());
    }
}
