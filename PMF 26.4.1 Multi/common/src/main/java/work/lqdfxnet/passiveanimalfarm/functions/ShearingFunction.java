package work.lqdfxnet.passiveanimalfarm.functions;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import work.lqdfxnet.passiveanimalfarm.block.entity.PassiveFarmBlockEntity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Sheep-only main-cycle function. Replaces BasicLootFunction whenever the
 * tool slot holds Shears. Unlike BasicLootFunction (which processes pairs),
 * every eligible sheep in the AOE gets sheared individually - one wool roll
 * per sheep, not per-pair, since that's what actual shearing represents.

 * Each processed sheep is genuinely marked sheared (setSheared(true)) and
 * plays the real shear sound, so it visually goes bald and won't be
 * eligible again until its wool regrows naturally, exactly like being
 * sheared by hand. Damages the tool once per cycle (not per-sheep), and -
 * unlike BasicLootFunction - does NOT shrink the breeding item.
 */
public class ShearingFunction implements FarmFunction {

    @Override
    public void run(Level level, BlockPos pos, BlockState state, PassiveFarmBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        if (be.getActiveFarmType() != FarmType.SHEEP) {
            return; // safety guard - resolveFunction() should never route here otherwise
        }

        AABB aoe = be.getAreaOfEffect();
        List<Sheep> nearby = level.getEntitiesOfClass(Sheep.class, aoe,
                sheep -> !sheep.isBaby() && sheep.readyForShearing());

        int minCount = be.getMinEntityCount();
        int maxCount = be.getMaxEntityCount();

        if (nearby.size() < minCount) {
            return;
        }

        int effectiveCount = Math.min(nearby.size(), maxCount);
        List<Sheep> processed = nearby.subList(0, effectiveCount);

        ItemStack breedingItem = be.getBreedingItemStack();
        if (!processed.getFirst().isFood(breedingItem)) {
            return;
        }

        ItemStack shears = be.getToolStack();

        // Every eligible sheep gets sheared individually
        for (Sheep sheep : processed) {
            shearAndCollect(serverLevel, sheep, shears, be);
        }

        be.damageTool(shears, level);
    }

    private void shearAndCollect(ServerLevel level, Sheep sheep, ItemStack shears, PassiveFarmBlockEntity be) {
        AABB dropArea = sheep.getBoundingBox().inflate(1.0);

        // Items already lying here (a player's drops, for example) are not ours to take
        Set<ItemEntity> alreadyThere = new HashSet<>(level.getEntitiesOfClass(ItemEntity.class, dropArea));

        sheep.shear(level, SoundSource.NEUTRAL, shears);

        // Vacuum up whatever shear() just dropped in the world, same
        // pattern as EggFunction's egg collection.
        List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, dropArea,
                item -> item.isAlive() && !alreadyThere.contains(item));
        for (ItemEntity itemEntity : drops) {
            be.insertIntoOutput(itemEntity.getItem());
            itemEntity.discard();
        }
    }
}
