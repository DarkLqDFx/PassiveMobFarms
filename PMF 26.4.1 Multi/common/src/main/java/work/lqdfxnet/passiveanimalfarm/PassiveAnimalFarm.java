package work.lqdfxnet.passiveanimalfarm;

import net.blay09.mods.balm.Balm;
import net.minecraft.resources.Identifier;
import net.blay09.mods.balm.core.BalmRegistrars;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import work.lqdfxnet.passiveanimalfarm.block.ModBlocks;
import work.lqdfxnet.passiveanimalfarm.block.entity.ModBlockEntities;
import work.lqdfxnet.passiveanimalfarm.item.ModItems;
import work.lqdfxnet.passiveanimalfarm.menu.ModMenuTypes;

public class PassiveAnimalFarm {

    public static final Logger logger = LoggerFactory.getLogger(PassiveAnimalFarm.class);

    public static final String MOD_ID = "passiveanimalfarm";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static PassiveAnimalFarmConfig config() {
        return Balm.config().getActiveConfig(PassiveAnimalFarmConfig.class);
    }

    public static void initialize(BalmRegistrars registrars) {
        Balm.config().registerConfig(PassiveAnimalFarmConfig.class);

        registrars.blocks(ModBlocks::initialize);
        registrars.blockEntityTypes(ModBlockEntities::initialize);
        registrars.menuTypes(ModMenuTypes::initialize);
        registrars.items(ModItems::initialize);
        registrars.creativeModeTabs(ModItems::initialize);
    }

}
