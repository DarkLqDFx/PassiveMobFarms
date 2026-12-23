package work.lqdfxnet.lqdfxspmf.functions;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import work.lqdfxnet.lqdfxspmf.item.ModItems;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Defines the animal-specific behavior for a Passive Farm block, driven by
 * whichever Totem item is currently inserted into the input inventory.
 * NOTE: replace the ModItems.* references below with your own registered
 * DeferredHolder<Item, ?> fields once Totem items exist in your mod's item
 * registry class.
 */
public enum FarmType {
    CHICKEN(() -> EntityTypes.CHICKEN, () -> ModItems.CHICKEN_TOTEM.get(), 600),
    COW(() -> EntityTypes.COW, () -> ModItems.COW_TOTEM.get(), -1),
    PIG(() -> EntityTypes.PIG, () -> ModItems.PIG_TOTEM.get(), -1),
    SHEEP(() -> EntityTypes.SHEEP, () -> ModItems.SHEEP_TOTEM.get(), -1);

    private final Supplier<EntityType<? extends Animal>> entityType;
    private final Supplier<Item> totemItem;
    private final int subTickInterval;

    FarmType(Supplier<EntityType<? extends Animal>> entityType, Supplier<Item> totemItem, int subTickInterval) {
        this.entityType = entityType;
        this.totemItem = totemItem;
        this.subTickInterval = subTickInterval;
    }

    public EntityType<? extends Animal> getEntityType() {
        return entityType.get();
    }

    public Item getTotemItem() {
        return totemItem.get();
    }

    /** -1 if this FarmType has no sub-tick function. Only Chicken's egg gather uses this. */
    public int getSubTickInterval() {
        return subTickInterval;
    }

    public boolean hasSubTickFunction() {
        return subTickInterval > 0;
    }

    /** Resolves the active FarmType from whatever is in the Totem slot, if any. */
    public static Optional<FarmType> fromTotem(ItemStack stack) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        return Arrays.stream(values())
            .filter(type -> stack.is(type.getTotemItem()))
            .findFirst();
    }
}
