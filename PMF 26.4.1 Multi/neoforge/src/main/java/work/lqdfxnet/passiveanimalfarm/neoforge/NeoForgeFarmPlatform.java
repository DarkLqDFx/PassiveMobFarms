package work.lqdfxnet.passiveanimalfarm.neoforge;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import work.lqdfxnet.passiveanimalfarm.functions.FarmPlatform;

public class NeoForgeFarmPlatform implements FarmPlatform {

    @Override
    public ServerPlayer getFakePlayer(ServerLevel level) {
        return FakePlayerFactory.getMinecraft(level);
    }
}
