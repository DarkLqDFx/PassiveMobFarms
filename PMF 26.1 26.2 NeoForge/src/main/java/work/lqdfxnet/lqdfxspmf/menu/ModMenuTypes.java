package work.lqdfxnet.lqdfxspmf.menu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import work.lqdfxnet.lqdfxspmf.lqdfxspmf;
import work.lqdfxnet.lqdfxspmf.menu.custom.PassiveFarmMenu;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(Registries.MENU, lqdfxspmf.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<PassiveFarmMenu>> PASSIVE_FARM_MENU =
            registerMenuType("passive_farm_menu", PassiveFarmMenu::new);


    private static <T extends AbstractContainerMenu>DeferredHolder<MenuType<?>, MenuType<T>> registerMenuType(String name, IContainerFactory<T> factory) {
        return MENU_TYPES.register(name, () -> IMenuTypeExtension.create(factory));
    }

    public static void register(IEventBus eventbus) {
        MENU_TYPES.register(eventbus);
    }

}
