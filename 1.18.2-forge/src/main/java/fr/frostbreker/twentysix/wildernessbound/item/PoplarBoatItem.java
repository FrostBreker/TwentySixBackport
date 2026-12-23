package fr.frostbreker.twentysix.wildernessbound.item;

import fr.frostbreker.twentysix.common.compat.Compat;
import fr.frostbreker.twentysix.wildernessbound.entity.PoplarBoat;
import fr.frostbreker.twentysix.wildernessbound.entity.PoplarChestBoat;
import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Places the poplar boat entities like the vanilla boat item. */
public class PoplarBoatItem extends Item {
    private final boolean chest;

    public PoplarBoatItem(boolean chest, Properties properties) {
        super(properties);
        this.chest = chest;
    }

    private Boat createBoat(Level level, double x, double y, double z) {
        return this.chest ? new PoplarChestBoat(level, x, y, z) : new PoplarBoat(level, x, y, z);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        HitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        Vec3 eye = player.getEyePosition();
        for (Entity entity : level.getEntities(player, player.getBoundingBox().expandTowards(player.getViewVector(1.0F).scale(5.0D)).inflate(1.0D),
                EntitySelector.NO_SPECTATORS.and(Entity::isPickable))) {
            if (entity.getBoundingBox().inflate(entity.getPickRadius()).contains(eye)) {
                return InteractionResultHolder.pass(stack);
            }
        }
        Boat boat = this.createBoat(level, hit.getLocation().x, hit.getLocation().y, hit.getLocation().z);
        boat.setYRot(player.getYRot());
        if (!level.noCollision(boat, boat.getBoundingBox())) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            level.addFreshEntity(boat);
            level.gameEvent(player, GameEvent.ENTITY_PLACE, new BlockPos(hit.getLocation()));
            Compat.consume(stack, player);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    public static void registerDispenseBehaviors() {
        for (PoplarBoatItem item : new PoplarBoatItem[]{WBItems.POPLAR_BOAT.get(), WBItems.POPLAR_CHEST_BOAT.get()}) {
            DispenserBlock.registerBehavior(item, new DefaultDispenseItemBehavior() {
                @Override
                protected ItemStack execute(BlockSource source, ItemStack stack) {
                    Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
                    Level level = source.getLevel();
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
                    Boat boat = item.createBoat(level, x, y + offset, z);
                    boat.setYRot(direction.toYRot());
                    level.addFreshEntity(boat);
                    stack.shrink(1);
                    return stack;
                }
            });
        }
    }
}
