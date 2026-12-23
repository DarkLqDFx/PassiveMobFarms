package work.lqdfxnet.passiveanimalfarm.menu;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.passiveanimalfarm.block.entity.PassiveFarmBlockEntity;
import work.lqdfxnet.passiveanimalfarm.tag.ModItemTags;

import static work.lqdfxnet.passiveanimalfarm.PassiveAnimalFarm.id;

/** Menu slots 0-3 are the farm's inputs, 4-15 its outputs, 16-42 the player inventory and 43-51 the hotbar. */
public class PassiveFarmMenu extends AbstractContainerMenu {

    private static final Identifier EMPTY_SLOT_TOTEM = id("empty_totem");
    private static final Identifier EMPTY_SLOT_TOOL = id("empty_tool");
    private static final Identifier EMPTY_SLOT_FOOD = id("empty_food");
    private static final Identifier EMPTY_SLOT_FILTER = id("empty_filter");

    private static final int OUTPUT_ROWS = 3;
    private static final int OUTPUT_COLUMNS = 4;

    private final Container container;
    private final ContainerData data;

    /** Client side: the contents and data arrive through the menu's own sync. */
    public PassiveFarmMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(PassiveFarmBlockEntity.CONTAINER_SIZE),
                new SimpleContainerData(PassiveFarmBlockEntity.DATA_COUNT));
    }

    public PassiveFarmMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(ModMenuTypes.passiveFarm.value(), containerId);
        checkContainerSize(container, PassiveFarmBlockEntity.CONTAINER_SIZE);
        checkContainerDataCount(data, PassiveFarmBlockEntity.DATA_COUNT);
        this.container = container;
        this.data = data;

        addSlot(new InputSlot(container, PassiveFarmBlockEntity.SLOT_TOTEM, 8, 18, ModItemTags.FARM_TOTEMS, EMPTY_SLOT_TOTEM, 1));
        addSlot(new InputSlot(container, PassiveFarmBlockEntity.SLOT_TOOL, 26, 18, ModItemTags.FARM_TOOLS, EMPTY_SLOT_TOOL, 99));
        addSlot(new InputSlot(container, PassiveFarmBlockEntity.SLOT_BREEDING_ITEM, 44, 18, ModItemTags.FARM_FOODS, EMPTY_SLOT_FOOD, 99));
        addSlot(new InputSlot(container, PassiveFarmBlockEntity.SLOT_FILTER_ITEM, 62, 18, null, EMPTY_SLOT_FILTER, 1));

        for (int row = 0; row < OUTPUT_ROWS; row++) {
            for (int column = 0; column < OUTPUT_COLUMNS; column++) {
                int slot = PassiveFarmBlockEntity.FIRST_OUTPUT_SLOT + row * OUTPUT_COLUMNS + column;
                addSlot(new OutputSlot(container, slot, 98 + column * 18, 18 + row * 18));
            }
        }

        addStandardInventorySlots(inventory, 8, 84);
        addDataSlots(data);
    }

    /** Nearby adult animals of the active type, recounted about once a second. */
    public int getEntityCount() {
        return data.get(PassiveFarmBlockEntity.DATA_ENTITY_COUNT);
    }

    public int getMinEntityCount() {
        return data.get(PassiveFarmBlockEntity.DATA_MIN_ENTITY_COUNT);
    }

    public int getMaxEntityCount() {
        return data.get(PassiveFarmBlockEntity.DATA_MAX_ENTITY_COUNT);
    }

    /** Ticks since the last main cycle, 0-6000. */
    public int getProgress() {
        return data.get(PassiveFarmBlockEntity.DATA_PROGRESS);
    }

    /** Ordinal of the active FarmType, or -1 without a valid totem. */
    public int getActiveFarmTypeOrdinal() {
        return data.get(PassiveFarmBlockEntity.DATA_ACTIVE_TYPE);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved = slotIndex < PassiveFarmBlockEntity.CONTAINER_SIZE
                ? moveItemStackTo(stack, PassiveFarmBlockEntity.CONTAINER_SIZE, slots.size(), false)
                : moveItemStackTo(stack, 0, PassiveFarmBlockEntity.INPUT_SLOTS, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, stack);
        return original;
    }

    private static class InputSlot extends Slot {
        private final @Nullable TagKey<Item> accepted;
        private final Identifier emptyIcon;
        private final int maxStackSize;

        /** @param accepted the items that fit, or null for any item */
        private InputSlot(Container container, int slot, int x, int y, @Nullable TagKey<Item> accepted, Identifier emptyIcon, int maxStackSize) {
            super(container, slot, x, y, Slot.Section.INPUT);
            this.accepted = accepted;
            this.emptyIcon = emptyIcon;
            this.maxStackSize = maxStackSize;
        }

        @Override
        public boolean mayPlace(ItemStack itemStack) {
            return accepted == null || itemStack.is(accepted);
        }

        @Override
        public int getMaxStackSize() {
            return maxStackSize;
        }

        @Override
        public Identifier getNoItemIcon() {
            return emptyIcon;
        }
    }

    private static class OutputSlot extends Slot {
        private OutputSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y, Slot.Section.RESULT);
        }

        @Override
        public boolean mayPlace(ItemStack itemStack) {
            return false;
        }
    }
}
