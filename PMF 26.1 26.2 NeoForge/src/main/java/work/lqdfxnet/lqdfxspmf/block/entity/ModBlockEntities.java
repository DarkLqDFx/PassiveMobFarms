package work.lqdfxnet.lqdfxspmf.block.entity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import work.lqdfxnet.lqdfxspmf.block.ModBlocks;
import work.lqdfxnet.lqdfxspmf.block.entity.custom.PassiveFarmBlockEntity;
import work.lqdfxnet.lqdfxspmf.lqdfxspmf;

import java.util.function.Supplier;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, lqdfxspmf.MODID);

    public static final Supplier<BlockEntityType<PassiveFarmBlockEntity>> PASSIVEFARM_BE =
            BLOCK_ENTITIES.register("passivefarm_be", () -> new BlockEntityType<>(
                    PassiveFarmBlockEntity::new, ModBlocks.PASSIVE_FARM_BLOCK.get()));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
