package fr.frostbreker.twentysix.common.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Small helpers for calls that 1.21.1 has and older versions do not. */
public final class Compat {
    private Compat() {
    }

    /** ItemStack.consume(1, entity): players with infinite materials keep the item. */
    public static void consume(ItemStack stack, @Nullable LivingEntity entity) {
        if (!(entity instanceof Player player) || !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }

    /** Whether a collision shape stands between two points (clip without an entity). */
    public static boolean isBlocked(Level level, Vec3 from, Vec3 to) {
        return BlockGetter.traverseBlocks(from, to, level, (BlockGetter l, BlockPos p) -> {
            BlockState state = l.getBlockState(p);
            return state.getCollisionShape(l, p).clip(from, to, p) != null ? Boolean.TRUE : null;
        }, l -> Boolean.FALSE);
    }

    public static ItemStack copyWithCount(ItemStack stack, int count) {
        ItemStack copy = stack.copy();
        copy.setCount(count);
        return copy;
    }

    /** Mob.removeAllGoals(predicate). */
    public static void removeGoals(net.minecraft.world.entity.ai.goal.GoalSelector selector,
                                   java.util.function.Predicate<net.minecraft.world.entity.ai.goal.Goal> predicate) {
        for (var goal : new java.util.ArrayList<>(selector.getAvailableGoals())) {
            if (predicate.test(goal.getGoal())) {
                selector.removeGoal(goal.getGoal());
            }
        }
    }

    /** Direction.allShuffled and the like. */
    public static <T> java.util.List<T> shuffled(java.util.Collection<T> values, java.util.Random random) {
        java.util.List<T> list = new java.util.ArrayList<>(values);
        java.util.Collections.shuffle(list, random);
        return list;
    }
}
