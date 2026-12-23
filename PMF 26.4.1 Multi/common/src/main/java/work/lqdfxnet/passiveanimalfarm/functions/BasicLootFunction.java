package work.lqdfxnet.passiveanimalfarm.functions;

import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import work.lqdfxnet.passiveanimalfarm.block.entity.PassiveFarmBlockEntity;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Default main-cycle function: counts nearby animals of the active FarmType,
 * resolves each processed animal's own vanilla loot table (respecting the
 * tool's enchantments and any tool-conditional loot table entries added by
 * other mods via the standard "match_tool" style conditions), inserts the
 * results into the output inventory, then damages the tool and shrinks the
 * breeding item.

 * The Filter Item slot doubles as an output blacklist here: whatever
 * item(s) are found there (directly, or inside a Bundle) get filtered
 * out of the rolled loot before insertion. See FilterItemUtil for the
 * direct-vs-bundle resolution logic.

 * This is evaluated once, as a single snapshot, when the 6000-tick cycle
 * fires - there is no partial progress or mid-cycle re-check.
 */
public class BasicLootFunction implements FarmFunction {

    private static final int SECOND_HEARTS_DELAY = 20;

    @Override
    public void run(Level level, BlockPos pos, BlockState state, PassiveFarmBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        FarmType farmType = be.getActiveFarmType();
        if (farmType == null) {
            return;
        }

        AABB aoe = be.getAreaOfEffect();

        List<Animal> nearby = level.getEntitiesOfClass(Animal.class, aoe,
                animal -> animal.getType().equals(farmType.getEntityType()) && !animal.isBaby());

        int minCount = be.getMinEntityCount();
        int maxCount = be.getMaxEntityCount();

        if (nearby.size() < minCount) {
            // "Fail" - exit, no further processing, no side effects at all.
            return;
        }

        int effectiveCount = Math.min(nearby.size(), maxCount);
        List<Animal> processed = nearby.subList(0, effectiveCount);

        // Breeding item is only validated now, after the min-count check has
        // already passed, so there's always a live entity instance on hand
        // to ask via Animal#isFood(ItemStack).
        ItemStack breedingItem = be.getBreedingItemStack();
        Animal sample = processed.getFirst();
        if (!sample.isFood(breedingItem)) {
            return;
        }

        ItemStack tool = be.getToolStack();

        ItemStack filterItems = be.getFilterItemStack();
        Set<Item> blacklist = FilterItemUtil.getBlacklist(filterItems);

        int pairs = effectiveCount / 2;

        for (int i = 0; i < pairs; i++) {
            Animal animal = processed.get(i * 2);
            for (ItemStack drop : rollLootFor(serverLevel, animal, tool)) {
                if (!blacklist.contains(drop.getItem())) {
                    be.insertIntoOutput(drop);
                }
            }
        }

        be.damageTool(tool, level);
        be.shrinkBreedingItem(breedingItem);
        sendHearts(serverLevel, pos);
        be.scheduleHearts(SECOND_HEARTS_DELAY);
    }

    /** Also called by the block entity when the delay passed to scheduleHearts runs out. */
    public static void sendHearts(ServerLevel level, BlockPos pos) {
        level.sendParticles(ParticleTypes.HEART, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 4, 1, 1.5, 1, 0.0);
    }

    private List<ItemStack> rollLootFor(ServerLevel level, Animal animal, ItemStack tool) {
        Optional<ResourceKey<LootTable>> lootTableKey = animal.getLootTable();
        if (lootTableKey.isEmpty()) {
            return List.of(); // no loot table assigned to this entity - nothing to roll
        }

        LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(lootTableKey.get());

        ServerPlayer farmer = FarmPlatform.INSTANCE.getFakePlayer(level);
        ItemStack previousMainHand = farmer.getMainHandItem();
        farmer.setItemInHand(InteractionHand.MAIN_HAND, tool);
        try {
            LootParams params = new LootParams.Builder(level)
                    .withParameter(LootContextParams.THIS_ENTITY, animal)
                    .withParameter(LootContextParams.ORIGIN, animal.position())
                    .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().playerAttack(farmer))
                    .withParameter(LootContextParams.ATTACKING_ENTITY, farmer)
                    .withParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, farmer)
                    .create(LootContextParamSets.ENTITY);

            return lootTable.getRandomItems(params, RandomSource.create());
        } finally {
            // The fake player is shared per level - never leave our tool in its hand
            farmer.setItemInHand(InteractionHand.MAIN_HAND, previousMainHand);
        }
    }
}
