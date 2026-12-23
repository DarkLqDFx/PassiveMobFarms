package work.lqdfxnet.lqdfxspmf.item;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("lqdfxspmf");

    // Totem Items
    public static final DeferredItem<Item> CHICKEN_TOTEM = ITEMS.registerItem(
            "chicken_totem",
            ChickenTotemItem::new,
            properties -> properties.stacksTo(64));

    public static final DeferredItem<Item> COW_TOTEM = ITEMS.registerItem(
            "cow_totem",
            CowTotemItem::new,
            props -> props.stacksTo(64));

    public static final DeferredItem<Item> PIG_TOTEM = ITEMS.registerItem(
            "pig_totem",
            PigTotemItem::new,
            properties -> properties.stacksTo(64));

    public static final DeferredItem<Item> SHEEP_TOTEM = ITEMS.registerItem(
            "sheep_totem",
            SheepTotemItem::new,
            properties -> properties.stacksTo(64));
    /*
    public static final DeferredItem<Item> EGG_CARTON = ITEMS.registerSimpleItem(
            "egg_carton",
            properties -> properties.stacksTo(16));

    public static final DeferredItem<Item> VOID_EGG = ITEMS.registerSimpleItem(
            "void_egg",
            properties -> properties.stacksTo(16));

     */


    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
