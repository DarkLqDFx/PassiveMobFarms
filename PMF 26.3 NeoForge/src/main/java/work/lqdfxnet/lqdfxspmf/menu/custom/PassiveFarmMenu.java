package work.lqdfxnet.lqdfxspmf.menu.custom;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import work.lqdfxnet.lqdfxspmf.block.ModBlocks;
import work.lqdfxnet.lqdfxspmf.block.entity.custom.PassiveFarmBlockEntity;
import work.lqdfxnet.lqdfxspmf.lqdfxspmf;
import work.lqdfxnet.lqdfxspmf.menu.ModMenuTypes;

public class PassiveFarmMenu extends AbstractContainerMenu {
    public final PassiveFarmBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;
    public static final Identifier EMPTY_SLOT_TOTEM = Identifier.fromNamespaceAndPath(lqdfxspmf.MODID,"empty_totem");
    public static final Identifier EMPTY_SLOT_TOOL = Identifier.fromNamespaceAndPath(lqdfxspmf.MODID,"empty_tool");
    public static final Identifier EMPTY_SLOT_FOOD = Identifier.fromNamespaceAndPath(lqdfxspmf.MODID,"empty_food");
    public static final Identifier EMPTY_SLOT_FILTER = Identifier.fromNamespaceAndPath(lqdfxspmf.MODID,"empty_filter");

    private static final int INPUT_SLOT_COUNT = PassiveFarmBlockEntity.INPUT_SLOTS;
    private static final int OUTPUT_SLOT_COUNT = PassiveFarmBlockEntity.OUTPUT_SLOTS;

    public PassiveFarmMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()),
                new ItemStacksResourceHandler(INPUT_SLOT_COUNT),
                new ItemStacksResourceHandler(OUTPUT_SLOT_COUNT),
                new SimpleContainerData(5));
    }

    public PassiveFarmMenu(int containerId, Inventory inv, BlockEntity blockEntity,
                           ItemStacksResourceHandler inputHandler, ItemStacksResourceHandler outputHandler,
                           ContainerData data) {
        super(ModMenuTypes.PASSIVE_FARM_MENU.get(), containerId);
        this.blockEntity = ((PassiveFarmBlockEntity) blockEntity);
        this.level = inv.player.level();
        this.data = data;

        addPlayerInventory(inv);
        addPlayerHotbar(inv);

        // --- Input slots (Totem, Tool, Breeding Item, Filter Item) ---
        // GUI-only, per the class comment on inputSlots - never exposed to
        // the item capability, so hoppers cannot reach these regardless of
        // what happens here.
        addSlot(new ResourceHandlerSlot(inputHandler, inputHandler::set, 0, 8, 18) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }
            public Identifier getNoItemIcon() { return PassiveFarmMenu.EMPTY_SLOT_TOTEM; }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ItemTags.create(Identifier.fromNamespaceAndPath(lqdfxspmf.MODID,"farm_totems")));
            }
        });
        addSlot(new ResourceHandlerSlot(inputHandler, inputHandler::set, 1, 26, 18){
            public Identifier getNoItemIcon() {
                return PassiveFarmMenu.EMPTY_SLOT_TOOL;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ItemTags.create(Identifier.fromNamespaceAndPath(lqdfxspmf.MODID,"farm_tools")));
            }
        });
        addSlot(new ResourceHandlerSlot(inputHandler, inputHandler::set, 2, 44, 18){
            public Identifier getNoItemIcon() {
                return PassiveFarmMenu.EMPTY_SLOT_FOOD;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ItemTags.create(Identifier.fromNamespaceAndPath(lqdfxspmf.MODID,"farm_foods")));
            }
        });

        addSlot(new ResourceHandlerSlot(inputHandler, inputHandler::set, 3, 62, 18) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }
            public Identifier getNoItemIcon() {
                return PassiveFarmMenu.EMPTY_SLOT_FILTER;
            }
        });

        // --- Output slots (3 columns x 4 rows) ---
        // Hopper-accessible via ModCapabilities, which exposes outputHandler
        // directly. Nothing extra needed here for that - it's purely a
        // registration-side concern, not a slot-side one.
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 4; col++) {
                int index = row * 4 + col;
                addSlot(new ResourceHandlerSlot(outputHandler, outputHandler::set, index,
                        98 + col * 18, 18 + row * 18){
                    @Override
                    public boolean mayPlace(ItemStack stack) { return false; }
                });
            }
        }

        addDataSlots(data);
    }

    // Live count of nearby entities matching the active FarmType (updated ~once/second server-side).
    public int getEntityCount() {
        return data.get(2);
    }

    public int getMinEntityCount() {
        return data.get(3);
    }

    public int getMaxEntityCount() {
        return data.get(4);
    }

    // 0-6000 progress toward the next main cycle.
    public int getProgress() {
        return data.get(0);
    }

    // Ordinal of the active FarmType, or -1 if no valid totem is inserted.
    public int getActiveFarmTypeOrdinal() {
        return data.get(1);
    }

    /**
     CREDIT GOES TO: diesieben07 | <a href="https://github.com/diesieben07/SevenCommons">...</a>
     must assign a slot number to each of the slots used by the GUI.
     For this container, we can see both the tile inventory's slots and the player inventory slots and the hotbar.
     Each time we add a Slot to the container, it automatically increases the slotIndex, which means
     0 - 8 = hotbar slots (which will map to the InventoryPlayer slot numbers 0 - 8)
     9 - 35 = player inventory slots (which map to the InventoryPlayer slot numbers 9 - 35)
     36+ = block entity slots: 36-39 input, 40-51 output
     **/
    private static final int HOTBAR_SLOT_COUNT = 9;
    private static final int PLAYER_INVENTORY_ROW_COUNT = 3;
    private static final int PLAYER_INVENTORY_COLUMN_COUNT = 9;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = PLAYER_INVENTORY_COLUMN_COUNT * PLAYER_INVENTORY_ROW_COUNT;
    private static final int VANILLA_SLOT_COUNT = HOTBAR_SLOT_COUNT + PLAYER_INVENTORY_SLOT_COUNT;
    private static final int VANILLA_FIRST_SLOT_INDEX = 0;
    private static final int INPUT_FIRST_SLOT_INDEX = VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT;
    private static final int OUTPUT_FIRST_SLOT_INDEX = INPUT_FIRST_SLOT_INDEX + INPUT_SLOT_COUNT;

    @Override
    public ItemStack quickMoveStack(Player playerIn, int pIndex) {
        Slot sourceSlot = slots.get(pIndex);
        if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        if (pIndex < VANILLA_SLOT_COUNT) {
            // From player inventory -> try input slots first, then the
            // output slots (shift-clicking a finished item back in is an
            // edge case, but harmless to allow).
            if (!moveItemStackTo(sourceStack, INPUT_FIRST_SLOT_INDEX, INPUT_FIRST_SLOT_INDEX + INPUT_SLOT_COUNT, false)
                    && !moveItemStackTo(sourceStack, OUTPUT_FIRST_SLOT_INDEX, OUTPUT_FIRST_SLOT_INDEX + OUTPUT_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
        } else if (pIndex < OUTPUT_FIRST_SLOT_INDEX + OUTPUT_SLOT_COUNT) {
            // From a block entity slot (input or output) -> into player inventory
            if (!moveItemStackTo(sourceStack, VANILLA_FIRST_SLOT_INDEX, VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }

        if (sourceStack.getCount() == 0) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        sourceSlot.onTake(playerIn, sourceStack);
        return copyOfSourceStack;
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                pPlayer, ModBlocks.PASSIVE_FARM_BLOCK.get());
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }
}