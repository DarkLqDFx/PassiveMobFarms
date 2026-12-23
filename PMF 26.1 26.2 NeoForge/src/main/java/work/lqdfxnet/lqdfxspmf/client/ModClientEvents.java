package work.lqdfxnet.lqdfxspmf.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import work.lqdfxnet.lqdfxspmf.lqdfxspmf;
import work.lqdfxnet.lqdfxspmf.menu.ModMenuTypes;
import work.lqdfxnet.lqdfxspmf.menu.custom.PassiveFarmScreen;

@EventBusSubscriber(modid = lqdfxspmf.MODID, value = Dist.CLIENT)
public class ModClientEvents {

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.PASSIVE_FARM_MENU.get(), PassiveFarmScreen::new);
    }

}