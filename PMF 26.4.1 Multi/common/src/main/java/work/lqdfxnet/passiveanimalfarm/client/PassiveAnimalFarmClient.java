package work.lqdfxnet.passiveanimalfarm.client;

import net.blay09.mods.balm.client.BalmClientRegistrars;
import work.lqdfxnet.passiveanimalfarm.menu.ModMenuTypes;

public class PassiveAnimalFarmClient {

    public static void initialize(BalmClientRegistrars registrars) {
        registrars.menuScreens(screens -> screens.register(ModMenuTypes.passiveFarm, PassiveFarmScreen::new));
    }

}
