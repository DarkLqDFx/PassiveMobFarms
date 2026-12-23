package work.lqdfxnet.lqdfxspmf.block.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.lqdfxspmf.block.custom.PassiveFarmBlock;
import work.lqdfxnet.lqdfxspmf.block.entity.ModBlockEntities;
import work.lqdfxnet.lqdfxspmf.functions.*;
import work.lqdfxnet.lqdfxspmf.menu.custom.PassiveFarmMenu;

public class PassiveFarmBlockEntity extends BlockEntity implements MenuProvider {

    public static final int INPUT_SLOTS = 4;
    public static final int OUTPUT_SLOTS = 12;

    public static final int SLOT_TOTEM = 0;
    public static final int SLOT_TOOL = 1;
    public static final int SLOT_BREEDING_ITEM = 2;
    public static final int SLOT_Filter_ITEM = 3;

    public static final int MAIN_CYCLE_TICKS = 6000; // 5 minutes
    public static final int EGG_CYCLE_TICKS = 600;  // 30 seconds (matches FarmType.CHICKEN's subTickInterval)
    private static final int DISPLAY_UPDATE_INTERVAL = 20; // 1 second - avoid recomputing every tick just for UI

    private int displayUpdateCounter = 0;
    private int cachedEntityCount = 0;

    public static final int DEFAULT_MIN_ENTITY_COUNT = 2;
    public static final int DEFAULT_MAX_ENTITY_COUNT = 24; // configurable range 10-24

    /**
     * GUI-only. Totem/Tool/Breeding Item/Filter Item. Never registered
     * with the block's item capability, so hoppers and pipes cannot see or
     * touch these slots at all - not for extraction, and not for insertion
     * either, since there's no automation-facing path to them.
     */
    public final ItemStacksResourceHandler inputSlots = new ItemStacksResourceHandler(INPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            PassiveFarmBlockEntity.this.setChanged();
            if (index == SLOT_TOTEM) {
                refreshActiveType();
            }
            if (index == SLOT_BREEDING_ITEM) {
                updateBreedingLevel();
            }
            if (level != null && !level.isClientSide()) {
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
        }

        @Override
        protected int getCapacity(int index, ItemResource resource) {
            if (index == SLOT_TOTEM) { return 1; }
            if  (index == SLOT_Filter_ITEM) { return 1; }
            else { return resource.getMaxStackSize(); }
        }


        @Override
        public boolean isValid(int index, ItemResource resource) {
            if (index == SLOT_TOTEM) {
                return FarmType.fromTotem(resource.toStack(1)).isPresent();
            }
            return super.isValid(index, resource);
        }
    };

    private void updateBreedingLevel() {
        if (level == null || level.isClientSide()) {
            return;
        }
        int newLevel = computeBreedingLevel(getBreedingItemStack());
        BlockState currentState = getBlockState();
        if (currentState.getValue(PassiveFarmBlock.BREEDING_LEVEL) != newLevel) {
            level.setBlock(getBlockPos(), currentState.setValue(PassiveFarmBlock.BREEDING_LEVEL, newLevel), 3);
        }
    }

    public static int computeBreedingLevel(ItemStack breedingItem) {
        if (breedingItem.isEmpty()) {
            return 0;
        }
        int max = breedingItem.getMaxStackSize();
        if (max <= 0) {
            return 0;
        }
        double percent = (breedingItem.getCount() * 100.0) / max;
        if (percent <= 0) return 0;
        if (percent <= 20) return 1;
        if (percent <= 40) return 2;
        if (percent <= 60) return 3;
        if (percent <= 80) return 4;
        return 5;
    }

    /**
     * Hopper/pipe-accessible. This is the handler exposed via
     * Capabilities.Item.BLOCK (see ModCapabilities), so automation can pull
     * finished loot out - but never push anything in from outside, since
     * nothing in this project calls insert() on it except the block's own
     * loot functions.
     */
    public final ItemStacksResourceHandler outputSlots = new ItemStacksResourceHandler(OUTPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            PassiveFarmBlockEntity.this.setChanged();
            if (level != null && !level.isClientSide()) {
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
        }
    };

    private int mainTickCounter = 0;
    private int eggTickCounter = 0;

    @Nullable
    private FarmType activeType = null;

    private int minEntityCount = DEFAULT_MIN_ENTITY_COUNT;
    private int maxEntityCount = DEFAULT_MAX_ENTITY_COUNT;

    private final FarmFunction basicLootFunction = new BasicLootFunction();
    private final FarmFunction shearingFunction = new ShearingFunction();

    public PassiveFarmBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntities.PASSIVEFARM_BE.get(), worldPosition, blockState);
    }

    // --- Tick handling -----------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, PassiveFarmBlockEntity be) {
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
    }

    private FarmFunction resolveFunction() {
        if (activeType == FarmType.SHEEP && getToolStack().is(Items.SHEARS)) {
            return shearingFunction;
        }
        return basicLootFunction;
    }

    private void refreshActiveType() {
        ItemStack totem = toItemStack(inputSlots.getResource(SLOT_TOTEM), inputSlots.getAmountAsInt(SLOT_TOTEM));
        FarmType resolved = FarmType.fromTotem(totem).orElse(null);
        if (resolved != activeType) {
            activeType = resolved;
            mainTickCounter = 0;
            eggTickCounter = 0;
            cachedEntityCount = 0;
            displayUpdateCounter = 0;
        }
    }

    // --- Accessors used by FarmFunction implementations ---------------------

    @Nullable
    public FarmType getActiveFarmType() {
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
        this.maxEntityCount = Math.clamp(value, 10, 24);
    }

    public ItemStack getToolStack() {
        return toItemStack(inputSlots.getResource(SLOT_TOOL), inputSlots.getAmountAsInt(SLOT_TOOL));
    }

    public ItemStack getBreedingItemStack() {
        return toItemStack(inputSlots.getResource(SLOT_BREEDING_ITEM), inputSlots.getAmountAsInt(SLOT_BREEDING_ITEM));
    }

    public ItemStack getFilterItemStack() {
        return toItemStack(inputSlots.getResource(SLOT_Filter_ITEM), inputSlots.getAmountAsInt(SLOT_Filter_ITEM));
    }

    public AABB getAreaOfEffect() {
        return AreaOfEffectUtil.getAreaOfEffect(getBlockPos());
    }

    /** Inserts into the 8 general output slots only (skips the 4 reserved egg slots). Any remainder is dropped. */
    public void insertIntoOutput(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ItemResource resource = ItemResource.of(stack);
        int remaining = stack.getCount();
        try (Transaction tx = Transaction.openRoot()) {
            for (int i = 0; i < EggFunction.EGG_SLOT_START && remaining > 0; i++) {
                remaining -= outputSlots.insert(i, resource, remaining, tx);
            }
            tx.commit();
        }
        // Any remainder that doesn't fit in the 8 general slots is dropped.
    }

    /** Inserts into a specific output slot (used for the 4 reserved egg slots). Returns whatever didn't fit. */
    public ItemStack insertIntoOutputSlot(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemResource resource = ItemResource.of(stack);
        int inserted;
        try (Transaction tx = Transaction.openRoot()) {
            inserted = outputSlots.insert(slot, resource, stack.getCount(), tx);
            tx.commit();
        }
        ItemStack remainder = stack.copy();
        remainder.shrink(inserted);
        return remainder;
    }

    /** Damages the tool in the tool slot by 1 (Unbreaking-aware), overwriting the slot directly. */
    public void damageTool(ItemStack toolSnapshot, Level level) {
        if (toolSnapshot.isEmpty() || !toolSnapshot.isDamageableItem()) {
            return;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        ItemStack working = toolSnapshot.copy();
        working.hurtAndBreak(1, serverLevel, null, item -> {
            // No player to notify of breakage; hurtAndBreak clears/shrinks
            // the working copy internally when it breaks.
        });
        if (working.isEmpty()) {
            inputSlots.set(SLOT_TOOL, ItemResource.EMPTY, 0);
        } else {
            inputSlots.set(SLOT_TOOL, ItemResource.of(working), working.getCount());
        }
    }

    /** Shrinks the breeding item slot by 1. */
    public void shrinkBreedingItem(ItemStack breedingItemSnapshot) {
        if (breedingItemSnapshot.isEmpty()) {
            return;
        }
        int newCount = breedingItemSnapshot.getCount() - 1;
        if (newCount <= 0) {
            inputSlots.set(SLOT_BREEDING_ITEM, ItemResource.EMPTY, 0);
        } else {
            inputSlots.set(SLOT_BREEDING_ITEM, ItemResource.of(breedingItemSnapshot), newCount);
        }
    }

    private static ItemStack toItemStack(ItemResource resource, int amount) {
        if (resource.isEmpty() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        return resource.toStack(amount);
    }

    // --- Drops / persistence / menu -----------------

    public void drops() {
        SimpleContainer inputDrop = new SimpleContainer(inputSlots.size());
        for (int i = 0; i < inputSlots.size(); i++) {
            ItemAccess itemAccess = ItemAccess.forHandlerIndex(inputSlots, i);
            inputDrop.setItem(i, new ItemStack(itemAccess.getResource().getItem(), itemAccess.getAmount()));
        }
        Containers.dropContents(this.level, this.worldPosition, inputDrop);

        SimpleContainer outputDrop = new SimpleContainer(outputSlots.size());
        for (int i = 0; i < outputSlots.size(); i++) {
            ItemAccess itemAccess = ItemAccess.forHandlerIndex(outputSlots, i);
            outputDrop.setItem(i, new ItemStack(itemAccess.getResource().getItem(), itemAccess.getAmount()));
        }
        Containers.dropContents(this.level, this.worldPosition, outputDrop);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putChild("InputSlots", inputSlots);
        output.putChild("OutputSlots", outputSlots);
        output.putInt("MainTickCounter", mainTickCounter);
        output.putInt("EggTickCounter", eggTickCounter);
        output.putInt("MaxEntityCount", maxEntityCount);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.child("InputSlots").ifPresent(inputSlots::deserialize);
        input.child("OutputSlots").ifPresent(outputSlots::deserialize);
        mainTickCounter = input.getIntOr("MainTickCounter", 0);
        eggTickCounter = input.getIntOr("EggTickCounter", 0);
        maxEntityCount = input.getIntOr("MaxEntityCount", DEFAULT_MAX_ENTITY_COUNT);
        refreshActiveType();
    }

    /* Menu */
    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new PassiveFarmMenu(containerId, inventory, this, inputSlots, outputSlots, containerData);
    }

    @Override
    public  Component getDisplayName() {
        return Component.translatable("container.lqdfxspmf.passive_farm");
    }

    /* Block Entity SYNC Methods */

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }


    // Synced to the client for the progress bar and entity-count readout.
    // Index 0: mainTickCounter (0-6000)
    // Index 1: activeType ordinal, or -1 if no valid totem
    // Index 2: cachedEntityCount (last computed nearby-entity count)
    // Index 3: minEntityCount
    // Index 4: maxEntityCount

    private final ContainerData containerData = new SimpleContainerData(5) {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> mainTickCounter;
                case 1 -> activeType == null ? -1 : activeType.ordinal();
                case 2 -> cachedEntityCount;
                case 3 -> minEntityCount;
                case 4 -> maxEntityCount;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // client-side sync target only; server is authoritative
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public ContainerData getContainerData() {
        return containerData;
    }

    // --- New method: counts non-baby entities of the active FarmType in the AOE ---
    // Uses the same predicate shape as BasicLootFunction's own counting logic -
    // this is a display approximation, not a second source of truth (the real
    // gating logic still lives in BasicLootFunction/ShearingFunction).
    public int countNearbyEntities(Level level) {
        if (activeType == null) {
            return 0;
        }
        return level.getEntitiesOfClass(Animal.class, getAreaOfEffect(),
                a -> a.getType().equals(activeType.getEntityType()) && !a.isBaby()).size();
    }

}