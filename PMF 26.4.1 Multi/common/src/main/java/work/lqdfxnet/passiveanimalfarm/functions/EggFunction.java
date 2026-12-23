package work.lqdfxnet.passiveanimalfarm.functions;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import work.lqdfxnet.passiveanimalfarm.block.entity.PassiveFarmBlockEntity;

import java.util.List;

/**
 * Chicken-only sub-cycle function
 *  - Fired every 600 ticks (30 seconds) rather than on the main cycle
 *  - Reads the Functional Item slot (Filter), if egg is in slot
 *    discard every egg entity in the AOE, no collection. Else
 *    Collects the eggs and deposits then in slots 8-11
 */
public final class EggFunction {

    /** The common egg tag. Fabric and NeoForge both ship it with the same id. */
    private static final TagKey<Item> EGGS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "eggs"));

    public static final int EGG_SLOT_START = 8;
    public static final int EGG_SLOT_COUNT = 4;

    private EggFunction() {
    }

    public static void run(Level level, BlockPos pos, BlockState state, PassiveFarmBlockEntity be) {
        ItemStack functional = be.getFilterItemStack();

        // Functional Slot (Filter) has an egg -> discard eggEntity
        if (FilterItemUtil.containsItem(functional, EGGS)) {
            processEggs(be, getEggEntitiesInAOE(level, be.getAreaOfEffect()), false);
        }
        // Empty Functional Slot (Filter) -> collect eggs
        else {
            processEggs(be, getEggEntitiesInAOE(level, be.getAreaOfEffect()), true);
        }
    }

    private static List<ItemEntity> getEggEntitiesInAOE(Level level, AABB aoe) {
        return level.getEntitiesOfClass(ItemEntity.class, aoe,
                item -> item.getItem().is(EGGS));

    }

    private static void processEggs(PassiveFarmBlockEntity be, List<ItemEntity> eggs, boolean collect) {
        for (ItemEntity eggEntity : eggs) {
            if (collect) {
                insertIntoEggSlots(be, eggEntity.getItem().copy());
            }
            eggEntity.discard(); // always removed from the world, full or not
        }
    }

    private static void insertIntoEggSlots(PassiveFarmBlockEntity be, ItemStack stack) {
        for (int i = EGG_SLOT_START; i < EGG_SLOT_START + EGG_SLOT_COUNT && !stack.isEmpty(); i++) {
            stack = be.insertIntoOutputSlot(i, stack);
        }
        // any remainder that doesn't fit is intentionally dropped
    }
}
