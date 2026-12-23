package work.lqdfxnet.passiveanimalfarm.block;

import net.blay09.mods.balm.Balm;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.passiveanimalfarm.block.entity.ModBlockEntities;
import work.lqdfxnet.passiveanimalfarm.block.entity.PassiveFarmBlockEntity;

public class PassiveFarmBlock extends BaseEntityBlock {

    /**
     * 0-5, breeding item's fill level relative to its max stack size
     * 0 = empty, 1 = 1-20%, 2 = 21-40%, 3 = 41-60%, 4 = 61-80%, 5 = 81-100%
     */
    public static final IntegerProperty BREEDING_LEVEL = IntegerProperty.create("breeding_level", 0, 5);

    public PassiveFarmBlock(Properties properties) {
        super(properties);
        registerDefaultState(getStateDefinition().any().setValue(BREEDING_LEVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BREEDING_LEVEL);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PassiveFarmBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.passiveFarm.value(), PassiveFarmBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof PassiveFarmBlockEntity farm) {
            Balm.networking().openMenu(player, farm);
        }
        return InteractionResult.SUCCESS;
    }

    /** The game drops the contents by itself, because the block entity is a container. */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
    }
}
