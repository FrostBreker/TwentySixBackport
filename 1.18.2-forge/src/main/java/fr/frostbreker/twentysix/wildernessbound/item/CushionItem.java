package fr.frostbreker.twentysix.wildernessbound.item;

import fr.frostbreker.twentysix.wildernessbound.entity.Cushion;
import fr.frostbreker.twentysix.wildernessbound.init.WBEntities;
import fr.frostbreker.twentysix.wildernessbound.init.WBSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import fr.frostbreker.twentysix.TwentySixMod;

/**
 * Cushion item (03 §2, 26.4.1 CushionItem): lays a cushion of its color on the top face of a block, at the height of
 * the click.
 */
public class CushionItem extends Item {
    public static final TagKey<Block> CUSHION_USES_COLLISION_SHAPE = TagKey.create(Registry.BLOCK_REGISTRY,
            TwentySixMod.id("cushion_uses_collision_shape"));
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
    public InteractionResult useOn(UseOnContext context) {
        UseOnContext recalculated = recalculateContextForSpecialCollisionShapes(context);
        Level level = context.getLevel();
        if (recalculated.getClickedFace() != Direction.UP) {
            return InteractionResult.FAIL;
        }
        BlockPlaceContext placeContext = new BlockPlaceContext(recalculated);
        BlockPos blockPos = placeContext.getClickedPos();
        Vec3 entityPos = new Vec3(blockPos.getX() + 0.5D, recalculated.getClickLocation().y, blockPos.getZ() + 0.5D);
        EntityType<Cushion> type = WBEntities.CUSHION.get();
        AABB spawnBox = type.getDimensions().makeBoundingBox(entityPos);
        if (!Cushion.canBePlacedAt(level, spawnBox)) {
            return InteractionResult.FAIL;
        }
        ItemStack stack = context.getItemInHand();
        if (level instanceof ServerLevel serverLevel) {
            if (!serverLevel.getEntitiesOfClass(Cushion.class, spawnBox).isEmpty()) {
                return InteractionResult.FAIL;
            }
            Cushion cushion = type.create(serverLevel, stack.getTag(), stack.hasCustomHoverName() ? stack.getHoverName() : null, context.getPlayer(),
                    blockPos, MobSpawnType.SPAWN_EGG, true, true);
            if (cushion == null) {
                return InteractionResult.FAIL;
            }
            cushion.setColor(this.color);
            cushion.moveTo(entityPos.x, entityPos.y, entityPos.z, Direction.fromYRot(placeContext.getRotation()).toYRot(), 0.0F);
            serverLevel.addFreshEntity(cushion);
            cushion.destroyIfInFire(serverLevel);
            if (!cushion.isSilent()) {
                level.playSound(null, cushion.getX(), cushion.getY(), cushion.getZ(), WBSounds.ENTITY_CUSHION_PLACE.get(),
                        SoundSource.BLOCKS, 0.75F, 0.8F);
            }
            cushion.gameEvent(GameEvent.ENTITY_PLACE, context.getPlayer());
            fr.frostbreker.twentysix.common.compat.Compat.consume(stack, placeContext.getPlayer());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Cauldrons: the click is cast again against the collision shape, so the cushion goes inside, on the bottom. */
    private static UseOnContext recalculateContextForSpecialCollisionShapes(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return context;
        }
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        BlockState state = level.getBlockState(clickedPos);
        if (!state.is(CUSHION_USES_COLLISION_SHAPE)) {
            return context;
        }
        Vec3 from = player.getEyePosition();
        Vec3 ray = context.getClickLocation().subtract(from);
        Vec3 to = context.getClickLocation().add(ray.normalize().scale(COLLISION_SHAPE_RAYCAST_EPSILON));
        BlockHitResult hit = state.getCollisionShape(level, clickedPos).clip(from, to, clickedPos);
        return hit == null ? context : new UseOnContext(player, context.getHand(), hit);
    }
}
