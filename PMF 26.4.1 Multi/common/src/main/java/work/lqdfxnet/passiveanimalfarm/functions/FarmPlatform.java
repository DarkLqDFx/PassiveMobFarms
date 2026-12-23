package work.lqdfxnet.passiveanimalfarm.functions;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.ServiceLoader;

/**
 * The part of the farm logic that differs between Fabric and NeoForge.
 * Each loader module names its implementation in META-INF/services.
 */
public interface FarmPlatform {

    FarmPlatform INSTANCE = ServiceLoader.load(FarmPlatform.class, FarmPlatform.class.getClassLoader())
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No FarmPlatform implementation found for this mod loader"));

    /**
     * The loader's fake player for this level. It is shared with other mods,
     * so anything put in its hands must be taken out again.
     */
    ServerPlayer getFakePlayer(ServerLevel level);
}
