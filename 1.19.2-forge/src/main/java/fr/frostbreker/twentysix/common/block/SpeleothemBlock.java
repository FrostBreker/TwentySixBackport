package fr.frostbreker.twentysix.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

/**
 * 26.x speleothem: the pointed dripstone logic generalized to any block that grows on a support block
 * (icicle on packed ice in Deep Freeze, sulfur spike in Chaos Cubed). Rewritten for 1.21.1 from the
 * behaviour of PointedDripstoneBlock; vanilla dripstone itself stays unchanged.
 * The state uses the 1.21.1 dripstone properties (vertical_direction, thickness), whose values are
 * the same as the 26.x speleothem ones.
 */
public abstract class SpeleothemBlock extends Block implements SimpleWaterloggedBlock, Fallable {
    public static final DirectionProperty TIP_DIRECTION = BlockStateProperties.VERTICAL_DIRECTION;
    public static final EnumProperty<DripstoneThickness> THICKNESS = BlockStateProperties.DRIPSTONE_THICKNESS;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final int DELAY_BEFORE_FALLING = 2;
    private static final double MIN_TRIDENT_VELOCITY_TO_BREAK = 0.6D;
    private static final float STALACTITE_DAMAGE_PER_FALL_DISTANCE_AND_SIZE = 1.0F;
    private static final int STALACTITE_MAX_DAMAGE = 40;
    private static final int MAX_STALACTITE_HEIGHT_FOR_DAMAGE_CALCULATION = 6;
    private static final float GROWTH_PROBABILITY_PER_RANDOM_TICK = 0.011377778F;
    private static final int MAX_STALAGMITE_SEARCH_RANGE_WHEN_GROWING = 10;
    private static final float STALAGMITE_FALL_DISTANCE_OFFSET = 2.5F;
    private static final float STALAGMITE_FALL_DAMAGE_MODIFIER = 2.0F;

    private static final VoxelShape SHAPE_TIP_MERGE = column(6.0D, 0.0D, 16.0D);
    private static final VoxelShape SHAPE_TIP_UP = column(6.0D, 0.0D, 11.0D);
    protected static final VoxelShape SHAPE_TIP_DOWN = column(6.0D, 5.0D, 16.0D);
    private static final VoxelShape SHAPE_FRUSTUM = column(8.0D, 0.0D, 16.0D);
    private static final VoxelShape SHAPE_MIDDLE = column(10.0D, 0.0D, 16.0D);
    private static final VoxelShape SHAPE_BASE = column(12.0D, 0.0D, 16.0D);
    private static final double STALACTITE_DRIP_START_PIXEL = 5.0D / 16.0D;
    private static final float MAX_HORIZONTAL_OFFSET = 2.0F / 16.0F;

    protected final BlockState blockToGrowOn;

    protected SpeleothemBlock(BlockState blockToGrowOn, BlockBehaviour.Properties properties) {
        super(properties);
        this.blockToGrowOn = blockToGrowOn;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(TIP_DIRECTION, Direction.UP)
                .setValue(THICKNESS, DripstoneThickness.TIP)
                .setValue(WATERLOGGED, false));
    }

    /** Block.column of 26.x: a centered column of the given width (pixels), from yMin to yMax. */
    protected static VoxelShape column(double width, double yMin, double yMax) {
        double half = width / 2.0D;
        return Block.box(8.0D - half, yMin, 8.0D - half, 8.0D + half, yMax, 8.0D + half);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TIP_DIRECTION, THICKNESS, WATERLOGGED);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return this.isValidSpeleothemPlacement(level, pos, state.getValue(TIP_DIRECTION));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction directionToNeighbour, BlockState neighbourState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (directionToNeighbour != Direction.UP && directionToNeighbour != Direction.DOWN) {
            return state;
        }
        Direction direction = state.getValue(TIP_DIRECTION);
        if (direction == Direction.DOWN && level.getBlockTicks().hasScheduledTick(pos, this)) {
            return state;
        }
        if (directionToNeighbour == direction.getOpposite() && !this.canSurvive(state, level, pos)) {
            level.scheduleTick(pos, this, direction == Direction.DOWN ? DELAY_BEFORE_FALLING : 1);
            return state;
        }
        boolean merged = state.getValue(THICKNESS) == DripstoneThickness.TIP_MERGE;
        return state.setValue(THICKNESS, this.calculateThickness(level, pos, direction, merged));
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        LevelAccessor level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction wanted = context.getNearestLookingVerticalDirection().getOpposite();
        Direction direction = this.calculateTipDirection(level, pos, wanted);
        if (direction == null) {
            return null;
        }
        boolean mergeOpposingTips = !context.isSecondaryUseActive();
        return this.defaultBlockState()
                .setValue(TIP_DIRECTION, direction)
                .setValue(THICKNESS, this.calculateThickness(level, pos, direction, mergeOpposingTips))
                .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
    }

    private @Nullable Direction calculateTipDirection(LevelReader level, BlockPos pos, Direction defaultTipDirection) {
        if (this.isValidSpeleothemPlacement(level, pos, defaultTipDirection)) {
            return defaultTipDirection;
        }
        return this.isValidSpeleothemPlacement(level, pos, defaultTipDirection.getOpposite()) ? defaultTipDirection.getOpposite() : null;
    }

    private DripstoneThickness calculateThickness(LevelReader level, BlockPos pos, Direction tipDirection, boolean mergeOpposingTips) {
        Direction baseDirection = tipDirection.getOpposite();
        BlockState tipSide = level.getBlockState(pos.relative(tipDirection));
        if (isSpeleothemWithDirection(tipSide, baseDirection) && tipSide.is(this)) {
            return !mergeOpposingTips && tipSide.getValue(THICKNESS) != DripstoneThickness.TIP_MERGE
                    ? DripstoneThickness.TIP : DripstoneThickness.TIP_MERGE;
        }
        if (!isSpeleothemWithDirection(tipSide, tipDirection)) {
            return DripstoneThickness.TIP;
        }
        DripstoneThickness next = tipSide.getValue(THICKNESS);
        if (next != DripstoneThickness.TIP && next != DripstoneThickness.TIP_MERGE) {
            BlockState baseSide = level.getBlockState(pos.relative(baseDirection));
            return !isSpeleothemWithDirection(baseSide, tipDirection) ? DripstoneThickness.BASE : DripstoneThickness.MIDDLE;
        }
        return DripstoneThickness.FRUSTUM;
    }

    private boolean isValidSpeleothemPlacement(LevelReader level, BlockPos pos, Direction tipDirection) {
        BlockPos supportPos = pos.relative(tipDirection.getOpposite());
        BlockState support = level.getBlockState(supportPos);
        return support.isFaceSturdy(level, supportPos, tipDirection) || isSpeleothemWithDirection(support, tipDirection) && support.is(this);
    }

    protected static boolean isSpeleothemWithDirection(BlockState state, Direction tipDirection) {
        return state.getBlock() instanceof SpeleothemBlock && state.getValue(TIP_DIRECTION) == tipDirection;
    }

    /**
     * 26.4 Projectile.ownerCanBreakBlock (06 §5.3): no owner → the server default game mode is not Adventure;
     * player → that player is not in Adventure; mob → mob griefing.
     */
    protected static boolean ownerCanBreakBlock(Level level, Projectile projectile) {
        Entity owner = projectile.getOwner();
        if (owner instanceof net.minecraft.server.level.ServerPlayer player) {
            return player.gameMode.getGameModeForPlayer() != net.minecraft.world.level.GameType.ADVENTURE;
        }
        if (owner == null) {
            return level.getServer() == null || level.getServer().getDefaultGameType() != net.minecraft.world.level.GameType.ADVENTURE;
        }
        return net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(level, owner);
    }

    @Override
    public void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (!level.isClientSide) {
            BlockPos pos = hit.getBlockPos();
            if (projectile.mayInteract(level, pos) && projectile.getType().is(net.minecraft.tags.EntityTypeTags.IMPACT_PROJECTILES) && ownerCanBreakBlock(level, projectile)
                    && projectile instanceof ThrownTrident && projectile.getDeltaMovement().length() > MIN_TRIDENT_VELOCITY_TO_BREAK) {
                level.destroyBlock(pos, true);
            }
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (isStalagmite(state) && !this.canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        } else {
            spawnFallingStalactite(state, level, pos);
        }
    }

    protected static void spawnFallingStalactite(BlockState state, ServerLevel level, BlockPos pos) {
        BlockPos.MutableBlockPos cursor = pos.mutable();
        for (BlockState current = state; isStalactite(current); current = level.getBlockState(cursor)) {
            FallingBlockEntity falling = FallingBlockEntity.fall(level, cursor, current);
            if (isTip(current, true)) {
                int size = Math.max(1 + pos.getY() - cursor.getY(), MAX_STALACTITE_HEIGHT_FOR_DAMAGE_CALCULATION);
                falling.setHurtsEntities(STALACTITE_DAMAGE_PER_FALL_DISTANCE_AND_SIZE * size, STALACTITE_MAX_DAMAGE);
                break;
            }
            cursor.move(Direction.DOWN);
        }
    }

    protected static boolean isStalagmite(BlockState state) {
        return isSpeleothemWithDirection(state, Direction.UP);
    }

    protected static boolean isStalactite(BlockState state) {
        return isSpeleothemWithDirection(state, Direction.DOWN);
    }

    protected static boolean isTip(BlockState state, boolean includeMergedTip) {
        if (!(state.getBlock() instanceof SpeleothemBlock)) {
            return false;
        }
        DripstoneThickness thickness = state.getValue(THICKNESS);
        return thickness == DripstoneThickness.TIP || includeMergedTip && thickness == DripstoneThickness.TIP_MERGE;
    }

    @Override
    public void onBrokenAfterFall(Level level, BlockPos pos, FallingBlockEntity entity) {
        if (!entity.isSilent()) {
            // 26.x plays a dedicated level event; 1.21.1 has none for modded speleothems: same sound, same values.
            level.playSound(null, pos, this.getStalactiteLandingSound(), SoundSource.BLOCKS, 2.0F,
                    level.getRandom().nextFloat() * 0.1F + 0.9F);
        }
    }

    protected abstract SoundEvent getStalactiteLandingSound();

    @Override
    public DamageSource getFallDamageSource() {
        return net.minecraft.world.damagesource.DamageSource.FALLING_STALACTITE;
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = switch (state.getValue(THICKNESS)) {
            case TIP_MERGE -> SHAPE_TIP_MERGE;
            case TIP -> state.getValue(TIP_DIRECTION) == Direction.DOWN ? SHAPE_TIP_DOWN : SHAPE_TIP_UP;
            case FRUSTUM -> SHAPE_FRUSTUM;
            case MIDDLE -> SHAPE_MIDDLE;
            case BASE -> SHAPE_BASE;
        };
        Vec3 offset = state.getOffset(level, pos);
        return shape.move(offset.x, 0.0D, offset.z);
    }

    @Override
    public boolean isCollisionShapeFullBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return false;
    }

    @Override
    public float getMaxHorizontalOffset() {
        return MAX_HORIZONTAL_OFFSET;
    }

    @Override
    public boolean isPathfindable(BlockState state, net.minecraft.world.level.BlockGetter pathLevel, net.minecraft.core.BlockPos pathPos, PathComputationType type) {
        return false;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextFloat() < GROWTH_PROBABILITY_PER_RANDOM_TICK && isStalactiteStartPos(state, level, pos)) {
            this.growStalactiteOrStalagmiteIfPossible(state, level, pos, random);
        }
    }

    protected static boolean isStalactiteStartPos(BlockState state, LevelReader level, BlockPos pos) {
        return isStalactite(state) && !level.getBlockState(pos.above()).is(state.getBlock());
    }

    protected static boolean isStalagmiteStartPos(BlockState state, LevelReader level, BlockPos pos) {
        return isStalagmite(state) && !level.getBlockState(pos.below()).is(state.getBlock());
    }

    public void growStalactiteOrStalagmiteIfPossible(BlockState startState, ServerLevel level, BlockPos startPos, RandomSource random) {
        if (!this.canGrow(level, startPos)) {
            return;
        }
        BlockPos tipPos = findTip(startState, level, startPos, this.getMaxGrowthLength(), false);
        if (tipPos == null) {
            return;
        }
        BlockState tip = level.getBlockState(tipPos);
        if (isFreeHangingStalactite(tip) && this.canTipGrow(tip, level, tipPos)) {
            List<Direction> directions = this.getNaturalGrowthDirections();
            Direction direction = directions.isEmpty() ? null : directions.get(random.nextInt(directions.size()));
            if (direction == Direction.DOWN) {
                this.grow(level, tipPos, Direction.DOWN);
            } else if (direction == Direction.UP) {
                this.growStalagmiteBelow(level, tipPos);
            }
        }
    }

    protected List<Direction> getNaturalGrowthDirections() {
        return List.of(Direction.UP, Direction.DOWN);
    }

    protected boolean canGrow(LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.above()).is(this.blockToGrowOn.getBlock());
    }

    protected static @Nullable BlockPos findTip(BlockState state, LevelAccessor level, BlockPos pos, int maxSearchLength, boolean includeMergedTip) {
        if (isTip(state, includeMergedTip)) {
            return pos;
        }
        Direction direction = state.getValue(TIP_DIRECTION);
        BiPredicate<BlockPos, BlockState> path = (p, s) -> s.is(state.getBlock()) && s.getValue(TIP_DIRECTION) == direction;
        return findBlockVertical(level, pos, direction.getAxisDirection(), path, s -> isTip(s, includeMergedTip), maxSearchLength).orElse(null);
    }

    protected static Optional<BlockPos> findBlockVertical(LevelAccessor level, BlockPos pos, Direction.AxisDirection axisDirection,
                                                          BiPredicate<BlockPos, BlockState> pathPredicate,
                                                          Predicate<BlockState> targetPredicate, int maxSteps) {
        Direction direction = Direction.get(axisDirection, Direction.Axis.Y);
        BlockPos.MutableBlockPos cursor = pos.mutable();
        for (int i = 1; i < maxSteps; i++) {
            cursor.move(direction);
            BlockState state = level.getBlockState(cursor);
            if (targetPredicate.test(state)) {
                return Optional.of(cursor.immutable());
            }
            if (level.isOutsideBuildHeight(cursor.getY()) || !pathPredicate.test(cursor, state)) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    private boolean canTipGrow(BlockState tip, ServerLevel level, BlockPos tipPos) {
        Direction direction = tip.getValue(TIP_DIRECTION);
        BlockState next = level.getBlockState(tipPos.relative(direction));
        if (!next.getFluidState().isEmpty()) {
            return false;
        }
        return next.isAir() || this.isUnmergedTipWithDirection(next, direction.getOpposite());
    }

    private boolean isUnmergedTipWithDirection(BlockState state, Direction tipDirection) {
        return isTip(state, false) && state.getValue(TIP_DIRECTION) == tipDirection && state.is(this);
    }

    private void grow(ServerLevel level, BlockPos growFromPos, Direction growToDirection) {
        BlockPos target = growFromPos.relative(growToDirection);
        BlockState state = level.getBlockState(target);
        if (this.isUnmergedTipWithDirection(state, growToDirection.getOpposite()) && this.shouldMergeTips()) {
            this.createMergedTips(state, level, target);
        } else if (state.isAir() || state.is(Blocks.WATER)) {
            this.createSpeleothem(level, target, growToDirection, DripstoneThickness.TIP);
        }
    }

    protected boolean shouldMergeTips() {
        return true;
    }

    private void createSpeleothem(LevelAccessor level, BlockPos pos, Direction direction, DripstoneThickness thickness) {
        level.setBlock(pos, this.defaultBlockState()
                .setValue(TIP_DIRECTION, direction)
                .setValue(THICKNESS, thickness)
                .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER), Block.UPDATE_ALL);
    }

    private void createMergedTips(BlockState tip, LevelAccessor level, BlockPos tipPos) {
        BlockPos upper;
        BlockPos lower;
        if (tip.getValue(TIP_DIRECTION) == Direction.UP) {
            lower = tipPos;
            upper = tipPos.above();
        } else {
            upper = tipPos;
            lower = tipPos.below();
        }
        this.createSpeleothem(level, upper, Direction.DOWN, DripstoneThickness.TIP_MERGE);
        this.createSpeleothem(level, lower, Direction.UP, DripstoneThickness.TIP_MERGE);
    }

    private void growStalagmiteBelow(ServerLevel level, BlockPos posAboveStalagmite) {
        BlockPos.MutableBlockPos cursor = posAboveStalagmite.mutable();
        for (int i = 0; i < MAX_STALAGMITE_SEARCH_RANGE_WHEN_GROWING; i++) {
            cursor.move(Direction.DOWN);
            BlockState state = level.getBlockState(cursor);
            if (!state.getFluidState().isEmpty()) {
                return;
            }
            if (this.isUnmergedTipWithDirection(state, Direction.UP) && this.canTipGrow(state, level, cursor)) {
                this.grow(level, cursor, Direction.UP);
                return;
            }
            if (this.isValidSpeleothemPlacement(level, cursor, Direction.UP) && !level.isWaterAt(cursor.below())) {
                this.grow(level, cursor.below(), Direction.UP);
                return;
            }
            if (this.blocksStalagmiteScan(level, cursor, state)) {
                return;
            }
        }
    }

    protected boolean blocksStalagmiteScan(LevelReader level, BlockPos pos, BlockState state) {
        return false;
    }

    protected static boolean isFreeHangingStalactite(BlockState state) {
        return isStalactite(state) && state.getValue(THICKNESS) == DripstoneThickness.TIP && !state.getValue(WATERLOGGED);
    }

    protected int getMaxGrowthLength() {
        return 7;
    }

    protected void spawnDripParticle(Level level, BlockPos tipPos, BlockState tipState, BlockPos posAbove, @Nullable Fluid fluidAbove) {
        ParticleOptions particle = this.getDripParticle(level, fluidAbove, posAbove);
        if (particle != null) {
            Vec3 offset = tipState.getOffset(level, tipPos);
            double x = tipPos.getX() + 0.5D + offset.x;
            double y = tipPos.getY() + STALACTITE_DRIP_START_PIXEL - 0.0625D;
            double z = tipPos.getZ() + 0.5D + offset.z;
            level.addParticle(particle, x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }

    protected @Nullable ParticleOptions getDripParticle(Level level, @Nullable Fluid fluidAbove, BlockPos posAbove) {
        return null;
    }

    /** Stalagmite tip: fall damage ×2 with a 2.5 block offset; anything else: normal fall. */
    protected void fallOnDamage(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        if (state.getValue(TIP_DIRECTION) == Direction.UP && state.getValue(THICKNESS) == DripstoneThickness.TIP) {
            entity.causeFallDamage(fallDistance + STALAGMITE_FALL_DISTANCE_OFFSET, STALAGMITE_FALL_DAMAGE_MODIFIER, net.minecraft.world.damagesource.DamageSource.STALAGMITE);
        } else {
            super.fallOn(level, state, pos, entity, fallDistance);
        }
    }
}
