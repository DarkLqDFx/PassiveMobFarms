package work.lqdfxnet.passiveanimalfarm.neoforge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import work.lqdfxnet.passiveanimalfarm.PassiveAnimalFarm;
import work.lqdfxnet.passiveanimalfarm.neoforge.loot.ModLootModifiers;

@Mod(PassiveAnimalFarm.MOD_ID)
public class NeoForgePassiveAnimalFarm {

    public NeoForgePassiveAnimalFarm(ModContainer modContainer, IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modContainer, modEventBus);
        Balm.initializeMod(PassiveAnimalFarm.MOD_ID, context, PassiveAnimalFarm::initialize);
        ModLootModifiers.register(modEventBus);
    }
}
