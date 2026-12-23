package work.lqdfxnet.passiveanimalfarm.fabric;

import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.Direction;
import work.lqdfxnet.passiveanimalfarm.block.entity.ModBlockEntities;

/** Lets pipes from other mods take items out of the farm. Vanilla hoppers use the container directly. */
final class FarmItemStorage {

    private FarmItemStorage() {
    }

    static void register() {
        // Fabric would wrap the container by itself, but without a side it skips the farm's extraction rules,
        // which would expose the totem and tool slots. Every side has the same rules, so any side will do.
        ItemStorage.SIDED.registerForBlockEntity(
                (farm, side) -> ContainerStorage.of(farm, side == null ? Direction.DOWN : side),
                ModBlockEntities.passiveFarm.value()
        );
    }
}
