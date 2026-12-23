package work.lqdfxnet.passiveanimalfarm.fabric.client;

import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ClientModInitializer;
import work.lqdfxnet.passiveanimalfarm.PassiveAnimalFarm;
import work.lqdfxnet.passiveanimalfarm.client.PassiveAnimalFarmClient;

public class FabricPassiveAnimalFarmClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(PassiveAnimalFarm.MOD_ID, FabricLoadContext.INSTANCE, PassiveAnimalFarmClient::initialize);
    }
}
