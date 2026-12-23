package work.lqdfxnet.passiveanimalfarm.neoforge;

import net.minecraft.core.Direction;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import work.lqdfxnet.passiveanimalfarm.PassiveAnimalFarm;
import work.lqdfxnet.passiveanimalfarm.block.entity.ModBlockEntities;

/**
 * Lets pipes from other mods take items out of the farm. Vanilla hoppers use the container directly.
 * There is deliberately no Dist here: dedicated servers need this too.
 */
@EventBusSubscriber(modid = PassiveAnimalFarm.MOD_ID)
public final class ModCapabilities {

    private ModCapabilities() {
    }

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        // Without a side the wrapper skips the farm's extraction rules, which would expose the totem and
        // tool slots. Every side has the same rules, so any side will do.
        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.passiveFarm.value(),
                (farm, side) -> new WorldlyContainerWrapper(farm, side == null ? Direction.DOWN : side)
        );
    }
}
