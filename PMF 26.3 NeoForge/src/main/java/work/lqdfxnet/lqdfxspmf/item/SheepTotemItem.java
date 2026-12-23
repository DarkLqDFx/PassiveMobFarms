package work.lqdfxnet.lqdfxspmf.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class SheepTotemItem extends Item {

    public SheepTotemItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack itemStack) {
        return true;
    }

}
