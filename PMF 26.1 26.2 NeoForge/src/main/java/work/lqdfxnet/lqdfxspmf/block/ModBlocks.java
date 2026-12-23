package work.lqdfxnet.lqdfxspmf.block;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import work.lqdfxnet.lqdfxspmf.block.custom.PassiveFarmBlock;
import work.lqdfxnet.lqdfxspmf.item.ModItems;
import work.lqdfxnet.lqdfxspmf.lqdfxspmf;

import java.util.function.Function;

public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(lqdfxspmf.MODID);

    public static final DeferredBlock<Block> PASSIVE_FARM_BLOCK = registerBlock("passive_farm_block",
            properties -> new PassiveFarmBlock(properties
                    .sound(SoundType.WOOD)
                    .strength(1f, 10f)
                    .noOcclusion()
            ));


    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> function) {
        DeferredBlock<T> toReturn = BLOCKS.registerBlock(name, function);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        ModItems.ITEMS.registerItem(name, properties -> new BlockItem(block.get(), properties.useBlockDescriptionPrefix()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
