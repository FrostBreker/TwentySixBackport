package fr.frostbreker.twentysix.chaoscubed.item;

import fr.frostbreker.twentysix.chaoscubed.entity.SulfurCube;
import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.INBT;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.stats.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceResult;

import java.util.List;

/**
 * Bucket of Sulfur Cube: 26.x MobBucketItem with Fluids.EMPTY. In 1.21.1 a BucketItem without content picks fluids up,
 * so {@link #use} is rewritten to only release the cube (no water) at the targeted block.
 */
public class SulfurCubeBucketItem extends net.minecraft.item.Item {
    private final java.util.function.Supplier<? extends EntityType<?>> type;

    public SulfurCubeBucketItem(java.util.function.Supplier<? extends EntityType<?>> type, Properties properties) {
        super(properties);
        this.type = type;
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockRayTraceResult hit = getPlayerPOVHitResult(level, player, RayTraceContext.FluidMode.NONE);
        if (hit.getType() != RayTraceResult.Type.BLOCK) {
            return ActionResult.pass(stack);
        }
        BlockPos pos = hit.getBlockPos();
        Direction direction = hit.getDirection();
        BlockPos target = level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() ? pos : pos.relative(direction);
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(target, direction, stack)) {
            return ActionResult.fail(stack);
        }
        if (level instanceof net.minecraft.world.server.ServerWorld serverLevel) {
            net.minecraft.entity.Entity entity = this.type.get().spawn(serverLevel, stack, null, target, net.minecraft.entity.SpawnReason.BUCKET, true, false);
            if (entity instanceof SulfurCube cube) {
                cube.loadFromBucketTag(stack.getOrCreateTag());
                cube.setFromBucket(true);
            }
        }
        level.playSound(player, target, CCSounds.ITEM_BUCKET_EMPTY_SULFUR_CUBE.get(), net.minecraft.util.SoundCategory.NEUTRAL, 1.0F, 1.0F);
        player.awardStat(Stats.ITEM_USED.get(this));
        return ActionResult.sidedSuccess(player.abilities.instabuild ? stack : new ItemStack(net.minecraft.item.Items.BUCKET), level.isClientSide());
    }

    /** 26.x tooltip of the sulfur_cube_content component: "Contains: <block>". */
    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, @javax.annotation.Nullable World level, List<ITextComponent> tooltip, ITooltipFlag flag) {
        CompoundNBT tag = stack.getTag();
        if (tag != null && tag.contains("body_item", 10)) {
            ItemStack body = ItemStack.of(tag.getCompound("body_item"));
            tooltip.add(new net.minecraft.util.text.TranslationTextComponent("entity.twentysix.sulfur_cube.content", body.getHoverName())
                            .withStyle(TextFormatting.GRAY));
        }
    }
}
