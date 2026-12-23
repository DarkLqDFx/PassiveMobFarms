package work.lqdfxnet.passiveanimalfarm.block.entity;

import net.blay09.mods.balm.world.level.block.entity.BalmBlockEntityTypeRegistrar;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import work.lqdfxnet.passiveanimalfarm.block.ModBlocks;

public class ModBlockEntities {

    public static Holder<BlockEntityType<PassiveFarmBlockEntity>> passiveFarm;

    public static void initialize(BalmBlockEntityTypeRegistrar blockEntityTypes) {
        passiveFarm = blockEntityTypes.register("passivefarm_be", PassiveFarmBlockEntity::new, ModBlocks.passiveFarmBlock).asHolder();
    }

}
