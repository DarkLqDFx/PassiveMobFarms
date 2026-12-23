package work.lqdfxnet.lqdfxspmf.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;
import work.lqdfxnet.lqdfxspmf.item.ModItems;
import work.lqdfxnet.lqdfxspmf.loot.AddItemStackModifier;
import work.lqdfxnet.lqdfxspmf.lqdfxspmf;

import java.util.concurrent.CompletableFuture;

public class ModGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public ModGlobalLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, lqdfxspmf.MODID);
    }

    @Override
    protected void start() {

        add("totem_to_chicken",
                new AddItemStackModifier(new LootItemCondition[]{
                        new LootTableIdCondition.Builder(Identifier.withDefaultNamespace("entities/chicken")).build(),
                        LootItemRandomChanceCondition.randomChance(0.2f).build() },
                        new ItemStackTemplate(ModItems.CHICKEN_TOTEM.get())
                ));

        add("totem_to_cow",
                new AddItemStackModifier(new LootItemCondition[]{
                        new LootTableIdCondition.Builder(Identifier.withDefaultNamespace("entities/cow")).build(),
                        LootItemRandomChanceCondition.randomChance(0.2f).build() },
                        new ItemStackTemplate(ModItems.COW_TOTEM.get())));

        add("totem_to_pig",
                new AddItemStackModifier(new LootItemCondition[]{
                        new LootTableIdCondition.Builder(Identifier.withDefaultNamespace("entities/pig")).build(),
                        LootItemRandomChanceCondition.randomChance(0.2f).build() },
                        new ItemStackTemplate(ModItems.PIG_TOTEM.get())));

        add("totem_to_sheep",
                new AddItemStackModifier(new LootItemCondition[]{
                        new LootTableIdCondition.Builder(Identifier.withDefaultNamespace("entities/sheep")).build(),
                        LootItemRandomChanceCondition.randomChance(0.2f).build() },
                        new ItemStackTemplate(ModItems.SHEEP_TOTEM.get())));

    }
}
