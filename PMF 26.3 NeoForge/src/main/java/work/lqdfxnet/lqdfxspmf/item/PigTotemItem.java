package work.lqdfxnet.lqdfxspmf.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class PigTotemItem extends Item {

    public PigTotemItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack itemStack) {
        return true;
    }

}
