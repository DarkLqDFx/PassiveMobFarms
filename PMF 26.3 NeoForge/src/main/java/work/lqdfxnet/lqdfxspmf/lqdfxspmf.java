package work.lqdfxnet.lqdfxspmf;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.util.thread.SidedThreadGroups;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import work.lqdfxnet.lqdfxspmf.block.ModBlocks;
import work.lqdfxnet.lqdfxspmf.block.entity.ModBlockEntities;
import work.lqdfxnet.lqdfxspmf.creativetab.ModCreativeModeTabs;
import work.lqdfxnet.lqdfxspmf.item.ModItems;
import work.lqdfxnet.lqdfxspmf.loot.ModLootModifiers;
import work.lqdfxnet.lqdfxspmf.menu.ModMenuTypes;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(lqdfxspmf.MODID)
public class lqdfxspmf {

    public static final String MODID = "lqdfxspmf";

    /* -----------------------------------------------------------
     * Register Debug Logger Method
     * ----------------------------------------------------------- */
    public static final Logger LOGGER = LogUtils.getLogger();

    public static void debugInfo(String msg, Object... args) {
        LOGGER.info(msg, args);
    }
    public static boolean debugDev() { return false; }


    public lqdfxspmf(IEventBus modEventBus, ModContainer modContainer) {

        modEventBus.addListener(this::commonSetup);
        NeoForge.EVENT_BUS.register(this);

        /* -----------------------------------------------------------
         * Register Stuff and Things
         * ----------------------------------------------------------- */
        ModCreativeModeTabs.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModLootModifiers.register(modEventBus);

        // Register the item to a creative tab
        //modEventBus.addListener(this::addCreative);


    }

    private void commonSetup(final FMLCommonSetupEvent event) {

    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {

    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }

    /* -----------------------------------------------------------
     * Tick Scheduler
     *  - MCreator Code made to work with mod
     * ----------------------------------------------------------- */
    private static final class ScheduledWork {
        private final Runnable action;
        private int ticksLeft;

        private ScheduledWork(Runnable action, int ticksLeft) {
            this.action = action;
            this.ticksLeft = ticksLeft;
        }
    }

    private static final Collection<ScheduledWork> workQueue = new ConcurrentLinkedQueue<>();

    public static void queueServerWork(int ticks, Runnable action) {
        if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) {
            workQueue.add(new ScheduledWork(action, ticks));
        }
    }

    @SubscribeEvent
    public void tick(ServerTickEvent.Post event) {

        List<ScheduledWork> ready = new ArrayList<>();

        workQueue.forEach(work -> {
            work.ticksLeft--;
            if (work.ticksLeft <= 0) {
                ready.add(work);
            }
        });

        // Remove first, then run: anything a task queues while running waits for the next tick
        workQueue.removeAll(ready);
        ready.forEach(work -> work.action.run());
    }
}
