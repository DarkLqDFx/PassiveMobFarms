package work.lqdfxnet.passiveanimalfarm.fabric.loot;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

import java.util.Map;

import static work.lqdfxnet.passiveanimalfarm.PassiveAnimalFarm.id;

/**
 * Adds a 20% totem drop to chickens, cows, pigs and sheep.
 * NeoForge does the same through data/passiveanimalfarm/loot_modifiers; keep the two in step.
 */
public final class TotemDrops {

    private static final float DROP_CHANCE = 0.2f;

    private static final Map<ResourceKey<LootTable>, Identifier> TOTEMS = Map.of(
            entityTable("chicken"), id("chicken_totem"),
            entityTable("cow"), id("cow_totem"),
            entityTable("pig"), id("pig_totem"),
            entityTable("sheep"), id("sheep_totem"));

    private TotemDrops() {
    }

    public static void register() {
        // Not limited to built-in tables, so the totems still drop when a data pack replaces an animal's loot.
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            final Identifier totemId = TOTEMS.get(key);
            if (totemId != null) {
                final Item totem = BuiltInRegistries.ITEM.getOptional(totemId).orElseThrow();
                tableBuilder.withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(DROP_CHANCE))
                        .add(LootItem.lootTableItem(totem)));
            }
        });
    }

    private static ResourceKey<LootTable> entityTable(String entity) {
        return ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("entities/" + entity));
    }
}
