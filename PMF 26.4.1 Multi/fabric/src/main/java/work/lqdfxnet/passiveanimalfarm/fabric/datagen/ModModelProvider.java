package work.lqdfxnet.passiveanimalfarm.fabric.datagen;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.world.item.Item;
import work.lqdfxnet.passiveanimalfarm.block.ModBlocks;
import work.lqdfxnet.passiveanimalfarm.block.PassiveFarmBlock;
import work.lqdfxnet.passiveanimalfarm.item.ModItems;

import static work.lqdfxnet.passiveanimalfarm.PassiveAnimalFarm.id;

public class ModModelProvider extends FabricModelProvider {
    public ModModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockStateModelGenerator) {
        blockStateModelGenerator.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(ModBlocks.passiveFarmBlock.asBlock())
                        .with(PropertyDispatch.initial(PassiveFarmBlock.BREEDING_LEVEL)
                                .generate(level -> BlockModelGenerators.plainVariant(id("block/passive_farm_block_" + level)))));
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerator) {
        existingModel(itemModelGenerator, ModBlocks.passiveFarmBlock.asItem());
        existingModel(itemModelGenerator, ModItems.chickenTotem.asItem());
        existingModel(itemModelGenerator, ModItems.cowTotem.asItem());
        existingModel(itemModelGenerator, ModItems.pigTotem.asItem());
        existingModel(itemModelGenerator, ModItems.sheepTotem.asItem());
    }

    /** Points the item at the hand-written model in common/src/main/resources. */
    private static void existingModel(ItemModelGenerators generator, Item item) {
        generator.itemModelOutput.accept(item, ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item)));
    }

}
