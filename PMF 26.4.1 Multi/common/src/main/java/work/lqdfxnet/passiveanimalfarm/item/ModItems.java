package work.lqdfxnet.passiveanimalfarm.item;

import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistrar;
import net.blay09.mods.balm.world.item.BalmItemRegistrar;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import work.lqdfxnet.passiveanimalfarm.PassiveAnimalFarm;
import work.lqdfxnet.passiveanimalfarm.block.ModBlocks;

import static work.lqdfxnet.passiveanimalfarm.PassiveAnimalFarm.id;

public class ModItems {
    public static DeferredItem chickenTotem;
    public static DeferredItem cowTotem;
    public static DeferredItem pigTotem;
    public static DeferredItem sheepTotem;

    public static void initialize(BalmItemRegistrar items) {
        chickenTotem = items.register("chicken_totem", TotemItem::new).asDeferredItem();
        cowTotem = items.register("cow_totem", TotemItem::new).asDeferredItem();
        pigTotem = items.register("pig_totem", TotemItem::new).asDeferredItem();
        sheepTotem = items.register("sheep_totem", TotemItem::new).asDeferredItem();
    }

    public static void initialize(BalmCreativeModeTabRegistrar creativeModeTabs) {
        creativeModeTabs.register(PassiveAnimalFarm.MOD_ID, builder ->
                builder.title(Component.translatable(id(PassiveAnimalFarm.MOD_ID).toLanguageKey("itemGroup")))
                        .icon(() -> new ItemStack(ModBlocks.passiveFarmBlock.asItem()))
                        .displayItems((displayParameters, output) -> {
                            output.accept(ModBlocks.passiveFarmBlock);
                            output.accept(chickenTotem);
                            output.accept(cowTotem);
                            output.accept(pigTotem);
                            output.accept(sheepTotem);
                        })
        );
    }

}
