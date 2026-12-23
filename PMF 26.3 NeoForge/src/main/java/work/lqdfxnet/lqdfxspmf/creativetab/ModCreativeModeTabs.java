package work.lqdfxnet.lqdfxspmf.creativetab;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import work.lqdfxnet.lqdfxspmf.block.ModBlocks;
import work.lqdfxnet.lqdfxspmf.item.ModItems;
import work.lqdfxnet.lqdfxspmf.lqdfxspmf;

import java.util.function.Supplier;

public class ModCreativeModeTabs {

    public static final DeferredRegister<CreativeModeTab> Creative_Mode_Tabs =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, lqdfxspmf.MODID);

    public static final Supplier<CreativeModeTab> PASSIVE_FARMS_TAB =Creative_Mode_Tabs.register("passive_farms_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModBlocks.PASSIVE_FARM_BLOCK.get()))
                    .title(Component.translatable("creativetab.passive_farms_title"))
                    .displayItems(((itemDisplayParameters, output) -> {
                        output.accept(ModBlocks.PASSIVE_FARM_BLOCK.get());
                        output.accept(ModItems.CHICKEN_TOTEM.get());
                        output.accept(ModItems.COW_TOTEM.get());
                        output.accept(ModItems.PIG_TOTEM.get());
                        output.accept(ModItems.SHEEP_TOTEM.get());
                        //output.accept(ModItems.EGG_CARTON.get());
                        //output.accept(ModItems.VOID_EGG.get());
                    })).build());

    public static void register(IEventBus eventBus) {
        Creative_Mode_Tabs.register(eventBus);
    }
}
