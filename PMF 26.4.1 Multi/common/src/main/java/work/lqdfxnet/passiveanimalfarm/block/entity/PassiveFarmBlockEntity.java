package work.lqdfxnet.passiveanimalfarm.block.entity;

import net.blay09.mods.balm.world.BalmMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.passiveanimalfarm.block.PassiveFarmBlock;
import work.lqdfxnet.passiveanimalfarm.functions.AreaOfEffectUtil;
import work.lqdfxnet.passiveanimalfarm.functions.BasicLootFunction;
import work.lqdfxnet.passiveanimalfarm.functions.EggFunction;
import work.lqdfxnet.passiveanimalfarm.functions.FarmFunction;
import work.lqdfxnet.passiveanimalfarm.functions.FarmType;
import work.lqdfxnet.passiveanimalfarm.functions.ShearingFunction;
import work.lqdfxnet.passiveanimalfarm.menu.PassiveFarmMenu;

/**
 * Storage and tick state of the Passive Farm.
 * <p>
 * All items live in one vanilla container: slots 0-3 are the inputs (totem, tool, breeding item, filter),
 * slots 4-15 are the outputs. Being a vanilla container means hoppers work on every loader, and the game
 * itself drops the contents (with their components) whenever the block is removed.
 */
public class PassiveFarmBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, BalmMenuProvider<Unit> {

    public static final int INPUT_SLOTS = 4;
    public static final int OUTPUT_SLOTS = 12;
    public static final int CONTAINER_SIZE = INPUT_SLOTS + OUTPUT_SLOTS;

    public static final int SLOT_TOTEM = 0;
    public static final int SLOT_TOOL = 1;
    public static final int SLOT_BREEDING_ITEM = 2;
    public static final int SLOT_FILTER_ITEM = 3;
    public static final int FIRST_OUTPUT_SLOT = INPUT_SLOTS;

    /** Output slots open to every drop. The remaining output slots are reserved for eggs. */
    public static final int GENERAL_OUTPUT_SLOTS = 8;

    public static final int MAIN_CYCLE_TICKS = 6000; // 5 minutes
    private static final int DISPLAY_UPDATE_INTERVAL = 20; // 1 second - avoid recounting every tick just for the menu

    public static final int DEFAULT_MIN_ENTITY_COUNT = 2;
    public static final int DEFAULT_MAX_ENTITY_COUNT = 24; // configurable range 10-24

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_ACTIVE_TYPE = 1;
    public static final int DATA_ENTITY_COUNT = 2;
    public static final int DATA_MIN_ENTITY_COUNT = 3;
    public static final int DATA_MAX_ENTITY_COUNT = 4;
    public static final int DATA_COUNT = 5;

    private static final int[] AUTOMATION_SLOTS = createAutomationSlots();

    private final FarmFunction basicLootFunction = new BasicLootFunction();
    private final FarmFunction shearingFunction = new ShearingFunction();

    private NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);

    private int mainTickCounter;
    private int eggTickCounter;
    private int displayUpdateCounter;
    private int cachedEntityCount;
    private int heartsCountdown;
    private final int minEntityCount = DEFAULT_MIN_ENTITY_COUNT;
    private int maxEntityCount = DEFAULT_MAX_ENTITY_COUNT;

    private @Nullable FarmType activeType;

    /** Synced to the open menu for the countdown and the animal count. */
    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int dataId) {
            return switch (dataId) {
                case DATA_PROGRESS -> mainTickCounter;
                case DATA_ACTIVE_TYPE -> activeType == null ? -1 : activeType.ordinal();
                case DATA_ENTITY_COUNT -> cachedEntityCount;
                case DATA_MIN_ENTITY_COUNT -> minEntityCount;
                case DATA_MAX_ENTITY_COUNT -> maxEntityCount;
                default -> 0;
            };
        }

        @Override
        public void set(int dataId, int value) {
            // The server is authoritative
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public PassiveFarmBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntities.passiveFarm.value(), worldPosition, blockState);
    }

    // --- Tick handling ---

    public static void serverTick(Level level, BlockPos pos, BlockState state, PassiveFarmBlockEntity be) {
        if (be.heartsCountdown > 0 && --be.heartsCountdown == 0 && level instanceof ServerLevel serverLevel) {
            BasicLootFunction.sendHearts(serverLevel, pos);
        }

        if (be.activeType == null) {
            return;
        }

        be.mainTickCounter++;
        be.displayUpdateCounter++;
        if (be.displayUpdateCounter >= DISPLAY_UPDATE_INTERVAL) {
            be.displayUpdateCounter = 0;
            be.cachedEntityCount = be.countNearbyEntities(level);
        }

        if (be.activeType.hasSubTickFunction()) {
            be.eggTickCounter++;
            if (be.eggTickCounter >= be.activeType.getSubTickInterval()) {
                be.eggTickCounter = 0;
                EggFunction.run(level, pos, state, be);
            }
        }

        if (be.mainTickCounter >= MAIN_CYCLE_TICKS) {
            be.mainTickCounter = 0; // always resets - snapshot model, no pausing/holding
            be.resolveFunction().run(level, pos, state, be);
        }

        // Keeps the counters in the save without the neighbor and client updates of a content change
        level.blockEntityChanged(pos);
    }

    private FarmFunction resolveFunction() {
        if (activeType == FarmType.SHEEP && getItem(SLOT_TOOL).is(Items.SHEARS)) {
            return shearingFunction;
        }
        return basicLootFunction;
    }

    private void refreshActiveType() {
        FarmType resolved = resolveActiveType();
        if (resolved != activeType) {
            activeType = resolved;
            mainTickCounter = 0;
            eggTickCounter = 0;
            cachedEntityCount = 0;
            displayUpdateCounter = 0;
        }
    }

    private @Nullable FarmType resolveActiveType() {
        return FarmType.fromTotem(getItem(SLOT_TOTEM)).orElse(null);
    }

    /** Display approximation. The farm functions do their own check when a cycle fires. */
    private int countNearbyEntities(Level level) {
        FarmType type = activeType;
        if (type == null) {
            return 0;
        }
        return level.getEntitiesOfClass(Animal.class, getAreaOfEffect(),
                animal -> animal.getType().equals(type.getEntityType()) && !animal.isBaby()).size();
    }

    private void updateBreedingLevel(Level level) {
        int newLevel = computeBreedingLevel(getItem(SLOT_BREEDING_ITEM));
        BlockState state = getBlockState();
        if (state.getValue(PassiveFarmBlock.BREEDING_LEVEL) != newLevel) {
            level.setBlock(getBlockPos(), state.setValue(PassiveFarmBlock.BREEDING_LEVEL, newLevel), Block.UPDATE_ALL);
        }
    }

    /** 0 when empty, otherwise 1-5 for each started fifth of a full stack. */
    public static int computeBreedingLevel(ItemStack breedingItem) {
        if (breedingItem.isEmpty()) {
            return 0;
        }
        int max = breedingItem.getMaxStackSize();
        return Math.clamp((breedingItem.getCount() * 5 + max - 1) / max, 1, 5);
    }

    // --- Accessors used by the farm functions. Stacks are copies, so changing one never changes a slot. ---

    public @Nullable FarmType getActiveFarmType() {
        return activeType;
    }

    public int getMinEntityCount() {
        return minEntityCount;
    }

    public int getMaxEntityCount() {
        return maxEntityCount;
    }

    /** Clamped to the configurable 10-24 range. */
    public void setMaxEntityCount(int value) {
        maxEntityCount = Math.clamp(value, 10, 24);
        setChanged();
    }

    public ItemStack getToolStack() {
        return getItem(SLOT_TOOL).copy();
    }

    public ItemStack getBreedingItemStack() {
        return getItem(SLOT_BREEDING_ITEM).copy();
    }

    public ItemStack getFilterItemStack() {
        return getItem(SLOT_FILTER_ITEM).copy();
    }

    public AABB getAreaOfEffect() {
        return AreaOfEffectUtil.getAreaOfEffect(getBlockPos());
    }

    /** Shows another burst of hearts after the given number of ticks. Not saved. */
    public void scheduleHearts(int ticks) {
        heartsCountdown = ticks;
    }

    /** Inserts into the general output slots, skipping the reserved egg slots. Whatever doesn't fit is lost. */
    public void insertIntoOutput(ItemStack stack) {
        ItemStack remainder = stack;
        for (int i = 0; i < GENERAL_OUTPUT_SLOTS && !remainder.isEmpty(); i++) {
            remainder = insertIntoOutputSlot(i, remainder);
        }
    }

    /**
     * Inserts into one output slot, leaving the given stack untouched.
     *
     * @param outputSlot 0-11, counted from the first output slot
     * @return whatever didn't fit
     */
    public ItemStack insertIntoOutputSlot(int outputSlot, ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int slot = FIRST_OUTPUT_SLOT + outputSlot;
        ItemStack current = getItem(slot);
        if (!current.isEmpty() && !ItemStack.isSameItemSameComponents(current, stack)) {
            return stack.copy();
        }
        int inserted = Math.min(stack.getCount(), getMaxStackSize(stack) - current.getCount());
        if (inserted <= 0) {
            return stack.copy();
        }
        setItem(slot, stack.copyWithCount(current.getCount() + inserted));
        return stack.copyWithCount(stack.getCount() - inserted);
    }

    /** Damages the tool by 1 (Unbreaking-aware) and stores the result in the tool slot. */
    public void damageTool(ItemStack toolSnapshot, Level level) {
        if (!toolSnapshot.isDamageableItem() || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        ItemStack damaged = toolSnapshot.copy();
        damaged.hurtAndBreak(1, serverLevel, null, item -> {
            // No player to notify. The stack shrinks to empty by itself when it breaks.
        });
        setItem(SLOT_TOOL, damaged);
    }

    /** Uses up one breeding item. */
    public void shrinkBreedingItem(ItemStack breedingItemSnapshot) {
        if (!breedingItemSnapshot.isEmpty()) {
            setItem(SLOT_BREEDING_ITEM, breedingItemSnapshot.copyWithCount(breedingItemSnapshot.getCount() - 1));
        }
    }

    // --- Container ---

    @Override
    public int getContainerSize() {
        return CONTAINER_SIZE;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    /** Runs after every content change, including the ones hoppers and menus make directly on a stack. */
    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide() && !isRemoved()) {
            refreshActiveType();
            updateBreedingLevel(level);
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    // --- Automation: may take from the outputs, and nothing else ---

    @Override
    public int[] getSlotsForFace(Direction direction) {
        return AUTOMATION_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack itemStack, @Nullable Direction direction) {
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack itemStack, Direction direction) {
        return isOutputSlot(slot);
    }

    /** Only automation asks this. What a player may place is decided by the menu's slots. */
    @Override
    public boolean canPlaceItem(int slot, ItemStack itemStack) {
        return false;
    }

    @Override
    public boolean canTakeItem(Container into, int slot, ItemStack itemStack) {
        return isOutputSlot(slot);
    }

    private static boolean isOutputSlot(int slot) {
        return slot >= FIRST_OUTPUT_SLOT && slot < CONTAINER_SIZE;
    }

    private static int[] createAutomationSlots() {
        int[] slots = new int[OUTPUT_SLOTS];
        for (int i = 0; i < OUTPUT_SLOTS; i++) {
            slots[i] = FIRST_OUTPUT_SLOT + i;
        }
        return slots;
    }

    // --- Persistence and sync ---

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putInt("MainTickCounter", mainTickCounter);
        output.putInt("EggTickCounter", eggTickCounter);
        output.putInt("MaxEntityCount", maxEntityCount);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        // Empty slots are not saved, so start from an empty list or a client would keep items that are gone
        items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
        mainTickCounter = input.getIntOr("MainTickCounter", 0);
        eggTickCounter = input.getIntOr("EggTickCounter", 0);
        maxEntityCount = input.getIntOr("MaxEntityCount", DEFAULT_MAX_ENTITY_COUNT);
        // Not refreshActiveType(), which would reset the counters that were just loaded
        activeType = resolveActiveType();
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return saveCustomOnly(registries);
    }

    // --- Menu ---

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.passiveanimalfarm.passive_farm_block");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new PassiveFarmMenu(containerId, inventory, this, containerData);
    }

    @Override
    public Unit getScreenOpeningData(ServerPlayer player) {
        return Unit.INSTANCE;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Unit> getScreenStreamCodec() {
        return Unit.STREAM_CODEC.cast();
    }
}
