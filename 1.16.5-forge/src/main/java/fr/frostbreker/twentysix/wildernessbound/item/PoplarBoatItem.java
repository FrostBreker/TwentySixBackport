package fr.frostbreker.twentysix.wildernessbound.item;

import fr.frostbreker.twentysix.common.compat.Compat;
import fr.frostbreker.twentysix.wildernessbound.entity.PoplarBoat;
import fr.frostbreker.twentysix.wildernessbound.entity.PoplarChestBoat;
import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import net.minecraft.util.math.BlockPos;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.util.Direction;
import net.minecraft.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.util.EntityPredicates;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.world.World;
import net.minecraft.block.DispenserBlock;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;

/** Places the poplar boat entities like the vanilla boat item. */
public class PoplarBoatItem extends Item {
    private final boolean chest;

    public PoplarBoatItem(boolean chest, Properties properties) {
        super(properties);
        this.chest = chest;
    }

    private BoatEntity createBoat(World level, double x, double y, double z) {
        return this.chest ? new PoplarChestBoat(level, x, y, z) : new PoplarBoat(level, x, y, z);
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        RayTraceResult hit = getPlayerPOVHitResult(level, player, RayTraceContext.FluidMode.ANY);
        if (hit.getType() != RayTraceResult.Type.BLOCK) {
            return ActionResult.pass(stack);
        }
        Vector3d eye = player.getEyePosition(1.0F);
        for (Entity entity : level.getEntities(player, player.getBoundingBox().expandTowards(player.getViewVector(1.0F).scale(5.0D)).inflate(1.0D),
                EntityPredicates.NO_SPECTATORS.and(Entity::isPickable))) {
            if (entity.getBoundingBox().inflate(entity.getPickRadius()).contains(eye)) {
                return ActionResult.pass(stack);
            }
        }
        BoatEntity boat = this.createBoat(level, hit.getLocation().x, hit.getLocation().y, hit.getLocation().z);
        boat.yRot = player.yRot;
        if (!level.noCollision(boat, boat.getBoundingBox())) {
            return ActionResult.fail(stack);
        }
        if (!level.isClientSide) {
            level.addFreshEntity(boat);
            Compat.consume(stack, player);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return ActionResult.sidedSuccess(stack, level.isClientSide());
    }

    public static void registerDispenseBehaviors() {
        for (PoplarBoatItem item : new PoplarBoatItem[]{WBItems.POPLAR_BOAT.get(), WBItems.POPLAR_CHEST_BOAT.get()}) {
            DispenserBlock.registerBehavior(item, new DefaultDispenseItemBehavior() {
                @Override
                protected ItemStack execute(IBlockSource source, ItemStack stack) {
                    Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
                    World level = source.getLevel();
                    double distance = 0.5625D + 1.375D / 2.0D;
                    double x = source.x() + direction.getStepX() * distance;
                    double y = source.y() + direction.getStepY() * 1.125F;
                    double z = source.z() + direction.getStepZ() * distance;
                    BlockPos front = source.getPos().relative(direction);
                    double offset;
                    if (level.getFluidState(front).is(FluidTags.WATER)) {
                        offset = 1.0D;
                    } else if (level.getBlockState(front).isAir() && level.getFluidState(front.below()).is(FluidTags.WATER)) {
                        offset = 0.0D;
                    } else {
                        return super.execute(source, stack);
                    }
                    BoatEntity boat = item.createBoat(level, x, y + offset, z);
                    boat.yRot = direction.toYRot();
                    level.addFreshEntity(boat);
                    stack.shrink(1);
                    return stack;
                }
            });
        }
    }
}
