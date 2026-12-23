package work.lqdfxnet.passiveanimalfarm.menu;

import net.blay09.mods.balm.world.BalmMenuFactory;
import net.blay09.mods.balm.world.inventory.BalmMenuTypeRegistrar;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class ModMenuTypes {

    public static Holder<MenuType<PassiveFarmMenu>> passiveFarm;

    public static void initialize(BalmMenuTypeRegistrar menuTypes) {
        // The menu needs no opening data, but Balm's menu types always carry some
        passiveFarm = menuTypes.register("passive_farm_menu", new BalmMenuFactory<PassiveFarmMenu, Unit>() {
            @Override
            public PassiveFarmMenu create(int syncId, Inventory inventory, Unit data) {
                return new PassiveFarmMenu(syncId, inventory);
            }

            @Override
            public StreamCodec<RegistryFriendlyByteBuf, Unit> getStreamCodec() {
                return Unit.STREAM_CODEC.cast();
            }
        }).asHolder();
    }

}
