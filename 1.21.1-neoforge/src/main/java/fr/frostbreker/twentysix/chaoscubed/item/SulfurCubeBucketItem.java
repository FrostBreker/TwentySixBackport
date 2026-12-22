package fr.frostbreker.twentysix.chaoscubed.item;

import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;

/**
 * Bucket of Sulfur Cube: 26.x MobBucketItem with Fluids.EMPTY. In 1.21.1 a BucketItem without content picks fluids up,
 * so {@link #use} is rewritten to only release the cube (no water) at the targeted block.
 */
public class SulfurCubeBucketItem extends MobBucketItem {
    public SulfurCubeBucketItem(EntityType<? extends Mob> type, Properties properties) {
        super(type, Fluids.EMPTY, CCSounds.ITEM_BUCKET_EMPTY_SULFUR_CUBE.get(), properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        BlockPos pos = hit.getBlockPos();
        Direction direction = hit.getDirection();
        BlockPos target = level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() ? pos : pos.relative(direction);
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(target, direction, stack)) {
            return InteractionResultHolder.fail(stack);
        }
        this.checkExtraContent(player, level, stack, target);
        this.playEmptySound(player, level, target);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(BucketItem.getEmptySuccessItem(stack, player), level.isClientSide());
    }

    /** 26.x tooltip of the sulfur_cube_content component: "Contains: <block>". */
    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CustomData data = stack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY);
        CompoundTag tag = data.getUnsafe();
        if (tag.contains("body_item", Tag.TAG_COMPOUND) && context.registries() != null) {
            ItemStack.parse(context.registries(), tag.getCompound("body_item")).ifPresent(body ->
                    tooltip.add(Component.translatable("entity.twentysix.sulfur_cube.content", body.getHoverName())
                            .withStyle(ChatFormatting.GRAY)));
        }
    }
}
