package work.lqdfxnet.passiveanimalfarm.fabric;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import work.lqdfxnet.passiveanimalfarm.functions.FarmPlatform;

public class FabricFarmPlatform implements FarmPlatform {

    @Override
    public ServerPlayer getFakePlayer(ServerLevel level) {
        return FakePlayer.get(level);
    }
}
