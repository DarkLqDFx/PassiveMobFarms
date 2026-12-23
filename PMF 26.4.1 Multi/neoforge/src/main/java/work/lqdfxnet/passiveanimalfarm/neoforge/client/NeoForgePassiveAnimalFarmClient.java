package work.lqdfxnet.passiveanimalfarm.neoforge.client;

import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import work.lqdfxnet.passiveanimalfarm.PassiveAnimalFarm;
import work.lqdfxnet.passiveanimalfarm.client.PassiveAnimalFarmClient;

@Mod(value = PassiveAnimalFarm.MOD_ID, dist = Dist.CLIENT)
public class NeoForgePassiveAnimalFarmClient {

    public NeoForgePassiveAnimalFarmClient(ModContainer modContainer, IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modContainer, modEventBus);
        BalmClient.initializeMod(PassiveAnimalFarm.MOD_ID, context, PassiveAnimalFarmClient::initialize);
    }
}
