package work.lqdfxnet.passiveanimalfarm.functions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/**
 Computes the Area of Effect (AOE) box for the Passive Farm block.

 Shape: 11x3x11 (X/Y/Z), centered on the block itself - +-5.5 blocks
 horizontally in both X and Z, and -1/+1 vertically.
 */

public final class AreaOfEffectUtil {

    private static final double HORIZONTAL_HALF_WIDTH = 5.5;
    private static final double VERTICAL_HALF_HEIGHT = 1.0;

    private AreaOfEffectUtil() {
    }

    public static AABB getAreaOfEffect(BlockPos pos) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;

        return new AABB(
                x - HORIZONTAL_HALF_WIDTH, y - VERTICAL_HALF_HEIGHT, z - HORIZONTAL_HALF_WIDTH,
                x + HORIZONTAL_HALF_WIDTH, y + VERTICAL_HALF_HEIGHT, z + HORIZONTAL_HALF_WIDTH
        );
    }
}
