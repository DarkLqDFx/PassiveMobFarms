package work.lqdfxnet.lqdfxspmf.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ChickenTotemItem extends Item {

    public ChickenTotemItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack itemStack) {
        return true;
    }
}
