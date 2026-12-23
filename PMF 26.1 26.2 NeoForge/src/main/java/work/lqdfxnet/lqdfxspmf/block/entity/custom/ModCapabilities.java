package work.lqdfxnet.lqdfxspmf.block.entity.custom;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import work.lqdfxnet.lqdfxspmf.block.entity.ModBlockEntities;
import work.lqdfxnet.lqdfxspmf.lqdfxspmf;

@EventBusSubscriber(modid = lqdfxspmf.MODID, value = Dist.CLIENT)
public class ModCapabilities {

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.PASSIVEFARM_BE.get(),
                (blockEntity, side) -> blockEntity.outputSlots
        );
    }
}