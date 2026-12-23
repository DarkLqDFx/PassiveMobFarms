package work.lqdfxnet.lqdfxspmf.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.lqdfxspmf.block.entity.custom.PassiveFarmBlockEntity;

public class PassiveFarmBlock extends BaseEntityBlock {
    public static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D);
    public static final MapCodec<PassiveFarmBlock> CODEC = simpleCodec(PassiveFarmBlock::new);

    /**
     * 0-5, breeding item's fill level relative to its max stack size
     * 0 = empty, 1 = 1-20%, 2 = 21-40%, 3 = 41-60%, 4 = 61-80%, 5 = 81-100%
     * Updated whenever the breeding item slot changes
     * PassiveFarmBlockEntity#updateBreedingLevel.
     */
    public static final IntegerProperty BREEDING_LEVEL = IntegerProperty.create("breeding_level", 0, 5);

    public PassiveFarmBlock(Properties properties) {
        super(properties);
        registerDefaultState(getStateDefinition().any().setValue(BREEDING_LEVEL, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BREEDING_LEVEL);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {
        return new PassiveFarmBlockEntity(worldPosition, blockState);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return (lvl, pos, st, be) -> {
            if (be instanceof PassiveFarmBlockEntity farmEntity) {
                PassiveFarmBlockEntity.serverTick(lvl, pos, st, farmEntity);
            }
        };
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, ItemStack toolStack, boolean willHarvest, FluidState fluid) {
        if (level.getBlockEntity(pos) instanceof PassiveFarmBlockEntity passiveFarmBlockEntity) {
            passiveFarmBlockEntity.drops();
            level.updateNeighbourForOutputSignal(pos, this);
        }
        return super.onDestroyedByPlayer(state, level, pos, player, toolStack, willHarvest, fluid);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level,
                                          BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof PassiveFarmBlockEntity passiveFarmBlockEntity && !level.isClientSide()) {
            player.openMenu(new SimpleMenuProvider(passiveFarmBlockEntity,
                    Component.translatable("block.lqdfxspmf.passive_farm_block")), pos);
        }
        return InteractionResult.SUCCESS;
    }
}