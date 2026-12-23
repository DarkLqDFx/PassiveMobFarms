package work.lqdfxnet.passiveanimalfarm.fabric;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ModInitializer;
import work.lqdfxnet.passiveanimalfarm.PassiveAnimalFarm;
import work.lqdfxnet.passiveanimalfarm.fabric.loot.TotemDrops;

public class FabricPassiveAnimalFarm implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initializeMod(PassiveAnimalFarm.MOD_ID, FabricLoadContext.INSTANCE, PassiveAnimalFarm::initialize);
        FarmItemStorage.register();
        TotemDrops.register();
    }
}
