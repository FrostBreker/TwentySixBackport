package fr.frostbreker.twentysix.wildernessbound.item;

import fr.frostbreker.twentysix.common.compat.Compat;
import fr.frostbreker.twentysix.wildernessbound.entity.Cushion;
import fr.frostbreker.twentysix.wildernessbound.init.WBEntities;
import fr.frostbreker.twentysix.wildernessbound.init.WBSounds;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundCategory;
import net.minecraft.tags.ITag;
import net.minecraft.util.ActionResultType;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemUseContext;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.vector.Vector3d;

import fr.frostbreker.twentysix.TwentySixMod;

/**
 * Cushion item (03 §2, 26.4.1 CushionItem): lays a cushion of its color on the top face of a block, at the height of
 * the click.
 */
public class CushionItem extends Item {
    public static final ITag.INamedTag<Block> CUSHION_USES_COLLISION_SHAPE = net.minecraft.tags.BlockTags.createOptional(TwentySixMod.id("cushion_uses_collision_shape"));
    private static final double COLLISION_SHAPE_RAYCAST_EPSILON = 0.001D;
    private final DyeColor color;

    public CushionItem(DyeColor color, Properties properties) {
        super(properties);
        this.color = color;
    }

    public DyeColor getColor() {
        return this.color;
    }

    @Override
    public ActionResultType useOn(ItemUseContext context) {
        ItemUseContext recalculated = recalculateContextForSpecialCollisionShapes(context);
        World level = context.getLevel();
        if (recalculated.getClickedFace() != Direction.UP) {
            return ActionResultType.FAIL;
        }
        BlockItemUseContext placeContext = new BlockItemUseContext(recalculated);
        BlockPos blockPos = placeContext.getClickedPos();
        Vector3d entityPos = new Vector3d(blockPos.getX() + 0.5D, recalculated.getClickLocation().y, blockPos.getZ() + 0.5D);
        EntityType<Cushion> type = WBEntities.CUSHION.get();
        AxisAlignedBB spawnBox = type.getDimensions().makeBoundingBox(entityPos);
        if (!Cushion.canBePlacedAt(level, spawnBox)) {
            return ActionResultType.FAIL;
        }
        ItemStack stack = context.getItemInHand();
        if (level instanceof ServerWorld serverLevel) {
            if (!serverLevel.getEntitiesOfClass(Cushion.class, spawnBox).isEmpty()) {
                return ActionResultType.FAIL;
            }
            Cushion cushion = type.create(serverLevel, stack.getTag(), stack.hasCustomHoverName() ? stack.getHoverName() : null, context.getPlayer(),
                    blockPos, SpawnReason.SPAWN_EGG, true, true);
            if (cushion == null) {
                return ActionResultType.FAIL;
            }
            cushion.setColor(this.color);
            cushion.moveTo(entityPos.x, entityPos.y, entityPos.z, Direction.fromYRot(placeContext.getRotation()).toYRot(), 0.0F);
            serverLevel.addFreshEntity(cushion);
            cushion.destroyIfInFire(serverLevel);
            if (!cushion.isSilent()) {
                level.playSound(null, cushion.getX(), cushion.getY(), cushion.getZ(), WBSounds.ENTITY_CUSHION_PLACE.get(),
                        SoundCategory.BLOCKS, 0.75F, 0.8F);
            }
            fr.frostbreker.twentysix.common.compat.Compat.consume(stack, placeContext.getPlayer());
        }
        return ActionResultType.sidedSuccess(level.isClientSide);
    }

    /** Cauldrons: the click is cast again against the collision shape, so the cushion goes inside, on the bottom. */
    private static ItemUseContext recalculateContextForSpecialCollisionShapes(ItemUseContext context) {
        PlayerEntity player = context.getPlayer();
        if (player == null) {
            return context;
        }
        World level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        BlockState state = level.getBlockState(clickedPos);
        if (!state.is(CUSHION_USES_COLLISION_SHAPE)) {
            return context;
        }
        Vector3d from = player.getEyePosition(1.0F);
        Vector3d ray = context.getClickLocation().subtract(from);
        Vector3d to = context.getClickLocation().add(ray.normalize().scale(COLLISION_SHAPE_RAYCAST_EPSILON));
        BlockRayTraceResult hit = state.getCollisionShape(level, clickedPos).clip(from, to, clickedPos);
        return hit == null ? context : new ItemUseContext(player, context.getHand(), hit);
    }
}
