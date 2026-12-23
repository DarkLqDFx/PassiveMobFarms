package work.lqdfxnet.lqdfxspmf.datagen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;
import work.lqdfxnet.lqdfxspmf.item.ModItems;
import work.lqdfxnet.lqdfxspmf.loot.AddItemStackModifier;
import work.lqdfxnet.lqdfxspmf.lqdfxspmf;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class ModGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public ModGlobalLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, lqdfxspmf.MODID);
    }

    @Override
    protected void start() {
        add("totem_to_chicken", totemDrop("entities/chicken", ModItems.CHICKEN_TOTEM.get()));
        add("totem_to_cow",     totemDrop("entities/cow",     ModItems.COW_TOTEM.get()));
        add("totem_to_pig",     totemDrop("entities/pig",     ModItems.PIG_TOTEM.get()));
        add("totem_to_sheep",   totemDrop("entities/sheep",   ModItems.SHEEP_TOTEM.get()));
    }

    /**
     * 20% chance to add the totem when the given vanilla entity loot table is rolled.
     *
     * 26.3: a GLM no longer takes a LootItemCondition[] array. It takes ONE Optional<Holder<LootItemCondition>>,
     * so several conditions are combined with AllOfCondition.allOf(...) (takes condition *builders*, no .build()
     * on each one) and the result is wrapped with Holder.direct(...).
     */
    private static AddItemStackModifier totemDrop(String vanillaLootTable, Item totem) {
        return new AddItemStackModifier(
                Optional.of(Holder.direct(AllOfCondition.allOf(
                        LootTableIdCondition.builder(Identifier.withDefaultNamespace(vanillaLootTable)),
                        LootItemRandomChanceCondition.randomChance(0.2f)
                ).build())),
                new ItemStackTemplate(totem));
    }
}
