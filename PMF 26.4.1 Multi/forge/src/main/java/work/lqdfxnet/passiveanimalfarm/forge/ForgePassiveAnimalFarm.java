package work.lqdfxnet.passiveanimalfarm.forge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.forge.platform.runtime.ForgeLoadContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import work.lqdfxnet.passiveanimalfarm.PassiveAnimalFarm;
import work.lqdfxnet.passiveanimalfarm.client.PassiveAnimalFarmClient;

@Mod(PassiveAnimalFarm.MOD_ID)
public class ForgePassiveAnimalFarm {

    public ForgePassiveAnimalFarm(FMLJavaModLoadingContext context) {
        final var loadContext = new ForgeLoadContext(context.getModBusGroup());
        Balm.initializeMod(PassiveAnimalFarm.MOD_ID, loadContext, PassiveAnimalFarm::initialize);
        if (FMLEnvironment.dist.isClient()) {
            BalmClient.initializeMod(PassiveAnimalFarm.MOD_ID, loadContext, PassiveAnimalFarmClient::initialize);
        }
    }

}
