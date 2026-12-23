package fr.frostbreker.twentysix.common.compat;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.vector.Vector3d;
import javax.annotation.Nullable;

/** Small helpers for calls that 1.21.1 has and older versions do not. */
public final class Compat {
    private Compat() {
    }

    /** ItemStack.consume(1, entity): players with infinite materials keep the item. */
    public static void consume(ItemStack stack, @Nullable LivingEntity entity) {
        if (!(entity instanceof PlayerEntity player) || !player.abilities.instabuild) {
            stack.shrink(1);
        }
    }

    /** Whether a collision shape stands between two points (clip without an entity). */
    public static boolean isBlocked(World level, Vector3d from, Vector3d to) {
        return level.clip(new net.minecraft.util.math.RayTraceContext(from, to, net.minecraft.util.math.RayTraceContext.BlockMode.COLLIDER,
                net.minecraft.util.math.RayTraceContext.FluidMode.NONE, null)).getType() != net.minecraft.util.math.RayTraceResult.Type.MISS;
    }

    public static ItemStack copyWithCount(ItemStack stack, int count) {
        ItemStack copy = stack.copy();
        copy.setCount(count);
        return copy;
    }

    /** Mob.removeAllGoals(predicate). */
    public static void removeGoals(net.minecraft.entity.ai.goal.GoalSelector selector,
                                   java.util.function.Predicate<net.minecraft.entity.ai.goal.Goal> predicate) {
        for (var goal : new java.util.ArrayList<>(selector.availableGoals)) {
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

    public static boolean isWaterSource(net.minecraft.fluid.FluidState state) {
        return state.isSource() && state.getType() == net.minecraft.fluid.Fluids.WATER;
    }

    public static boolean is(ItemStack stack, net.minecraft.item.Item item) {
        return stack.getItem() == item;
    }

    public static boolean is(ItemStack stack, net.minecraft.tags.ITag<net.minecraft.item.Item> tag) {
        return stack.getItem().is(tag);
    }

    /** A block or item of the Caves and Cliffs backport, or null without that mod. */
    public static @Nullable net.minecraft.item.Item optionalItem(String id) {
        net.minecraft.util.ResourceLocation key = new net.minecraft.util.ResourceLocation(id);
        return net.minecraftforge.registries.ForgeRegistries.ITEMS.containsKey(key)
                ? net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(key) : null;
    }
}
