package work.lqdfxnet.passiveanimalfarm.functions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import work.lqdfxnet.passiveanimalfarm.block.entity.PassiveFarmBlockEntity;

/**
 * Strategy interface for the block's main-cycle (6000 tick) behavior.
 * Exactly one implementation runs per cycle, chosen by
 * PassiveFarmBlockEntity#resolveFunction() based on the active FarmType
 * and the current contents of the tool slot.
 */
public interface FarmFunction {
    void run(Level level, BlockPos pos, BlockState state, PassiveFarmBlockEntity be);
}
