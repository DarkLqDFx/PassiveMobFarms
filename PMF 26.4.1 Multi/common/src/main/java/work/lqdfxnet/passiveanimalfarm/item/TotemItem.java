package work.lqdfxnet.passiveanimalfarm.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class TotemItem extends Item {

    public TotemItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack itemStack) {
        return true;
    }
}
