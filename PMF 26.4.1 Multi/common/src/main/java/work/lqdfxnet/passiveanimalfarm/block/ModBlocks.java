package work.lqdfxnet.passiveanimalfarm.block;

import net.blay09.mods.balm.world.level.block.BalmBlockRegistrar;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

public class ModBlocks {

    public static DeferredBlock passiveFarmBlock;

    public static void initialize(BalmBlockRegistrar blocks) {
        passiveFarmBlock = blocks.register("passive_farm_block", PassiveFarmBlock::new,
                        it -> it.sound(BlockSoundSets.WOOD).strength(1f, 10f).noOcclusion())
                .withDefaultItem()
                .asDeferredBlock();
    }

}
