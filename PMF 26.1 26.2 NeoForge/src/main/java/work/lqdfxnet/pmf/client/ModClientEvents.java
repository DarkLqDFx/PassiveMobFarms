package work.lqdfxnet.pmf.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import work.lqdfxnet.pmf.lqdfxspmf;
import work.lqdfxnet.pmf.menu.ModMenuTypes;
import work.lqdfxnet.pmf.menu.custom.PassiveFarmScreen;

@EventBusSubscriber(modid = lqdfxspmf.MODID, value = Dist.CLIENT)
public class ModClientEvents {

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.PASSIVE_FARM_MENU.get(), PassiveFarmScreen::new);
    }

}