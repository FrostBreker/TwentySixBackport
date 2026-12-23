package fr.frostbreker.twentysix.common.block;

import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.compat.J8;
import fr.frostbreker.twentysix.common.compat.Props;
import net.minecraft.block.Block;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import javax.annotation.Nullable;

/** Stalactites and stalagmites: the common part of the icicle and the sulfur spike. */
public abstract class SpeleothemBlock extends ModBlock implements C.Survives {
    public static final PropertyDirection TIP_DIRECTION = DripstoneThickness.VERTICAL_DIRECTION;
    public static final PropertyEnum<DripstoneThickness> THICKNESS = DripstoneThickness.PROPERTY;
    private static final int DELAY_BEFORE_FALLING = 2;
    private static final int STALACTITE_MAX_DAMAGE = 40;
    private static final int MAX_STALACTITE_HEIGHT_FOR_DAMAGE_CALCULATION = 6;
    private static final float GROWTH_PROBABILITY_PER_RANDOM_TICK = 0.011377778F;
    private static final int MAX_STALAGMITE_SEARCH_RANGE_WHEN_GROWING = 10;
    private static final float STALAGMITE_FALL_DISTANCE_OFFSET = 2.5F;
    private static final float STALAGMITE_FALL_DAMAGE_MODIFIER = 2.0F;
    private static final AxisAlignedBB SHAPE_TIP_MERGE = column(6.0D, 0.0D, 16.0D);
    private static final AxisAlignedBB SHAPE_TIP_UP = column(6.0D, 0.0D, 11.0D);
    private static final AxisAlignedBB SHAPE_TIP_DOWN = column(6.0D, 5.0D, 16.0D);
    private static final AxisAlignedBB SHAPE_FRUSTUM = column(8.0D, 0.0D, 16.0D);
    private static final AxisAlignedBB SHAPE_MIDDLE = column(10.0D, 0.0D, 16.0D);
    private static final AxisAlignedBB SHAPE_BASE = column(12.0D, 0.0D, 16.0D);

    protected final IBlockState blockToGrowOn;

    protected SpeleothemBlock(IBlockState blockToGrowOn, Props props) {
        super(props);
        this.blockToGrowOn = blockToGrowOn;
        this.setDefaultState(this.blockState.getBaseState().withProperty(TIP_DIRECTION, EnumFacing.UP).withProperty(THICKNESS, DripstoneThickness.TIP));
    }

    private static AxisAlignedBB column(double width, double yMin, double yMax) {
        double half = width / 2.0D;
        return new AxisAlignedBB((8.0D - half) / 16.0D, yMin / 16.0D, (8.0D - half) / 16.0D, (8.0D + half) / 16.0D, yMax / 16.0D, (8.0D + half) / 16.0D);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, TIP_DIRECTION, THICKNESS);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(TIP_DIRECTION, (meta & 8) == 0 ? EnumFacing.UP : EnumFacing.DOWN)
                .withProperty(THICKNESS, DripstoneThickness.values()[Math.min(meta & 7, 4)]);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(THICKNESS).ordinal() | (state.getValue(TIP_DIRECTION) == EnumFacing.DOWN ? 8 : 0);
    }

    @Override
    public boolean canSurvive(IBlockState state, World level, BlockPos pos) {
        return this.isValidSpeleothemPlacement(level, pos, state.getValue(TIP_DIRECTION));
    }

    @Override
    public boolean canPlaceBlockAt(World level, BlockPos pos) {
        return super.canPlaceBlockAt(level, pos) && this.calculateTipDirection(level, pos, EnumFacing.DOWN) != null;
    }

    @Override
    public void neighborChanged(IBlockState state, World level, BlockPos pos, Block block, BlockPos from) {
        if (from.getX() != pos.getX() || from.getZ() != pos.getZ()) {
            return;
        }
        EnumFacing direction = state.getValue(TIP_DIRECTION);
        if (direction == EnumFacing.DOWN && level.isUpdateScheduled(pos, this)) {
            return;
        }
        if (from.equals(pos.offset(direction.getOpposite())) && !this.canSurvive(state, level, pos)) {
            level.scheduleUpdate(pos, this, direction == EnumFacing.DOWN ? DELAY_BEFORE_FALLING : 1);
            return;
        }
        this.updateThickness(state, level, pos);
    }

    @Override
    public void onBlockAdded(World level, BlockPos pos, IBlockState state) {
        this.updateThickness(state, level, pos);
    }

    private void updateThickness(IBlockState state, World level, BlockPos pos) {
        boolean merged = state.getValue(THICKNESS) == DripstoneThickness.TIP_MERGE;
        DripstoneThickness thickness = this.calculateThickness(level, pos, state.getValue(TIP_DIRECTION), merged);
        if (!level.isRemote && thickness != state.getValue(THICKNESS)) {
            level.setBlockState(pos, state.withProperty(THICKNESS, thickness), 3);
        }
    }

    @Override
    public IBlockState getStateForPlacement(World level, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta,
                                            EntityLivingBase placer) {
        EnumFacing wanted = placer != null && placer.rotationPitch < 0.0F ? EnumFacing.DOWN : EnumFacing.UP;
        EnumFacing direction = this.calculateTipDirection(level, pos, wanted);
        if (direction == null) {
            direction = wanted;
        }
        return this.getDefaultState().withProperty(TIP_DIRECTION, direction)
                .withProperty(THICKNESS, this.calculateThickness(level, pos, direction, placer == null || !placer.isSneaking()));
    }

    @Override
    public void updateTick(World level, BlockPos pos, IBlockState state, Random random) {
        if (level.isRemote) {
            return;
        }
        if (!this.canSurvive(state, level, pos)) {
            if (isStalagmite(state)) {
                level.destroyBlock(pos, true);
            } else {
                spawnFallingStalactite(state, level, pos);
            }
        }
    }

    @Override
    public void randomTick(World level, BlockPos pos, IBlockState state, Random random) {
        if (random.nextFloat() < GROWTH_PROBABILITY_PER_RANDOM_TICK && isStalactiteStartPos(state, level, pos)) {
            this.growStalactiteOrStalagmiteIfPossible(state, level, pos, random);
        }
    }

    protected static void spawnFallingStalactite(IBlockState state, World level, BlockPos pos) {
        BlockPos cursor = pos;
        for (IBlockState current = state; isStalactite(current); current = level.getBlockState(cursor)) {
            FallingSpeleothemEntity falling = new FallingSpeleothemEntity(level, cursor, current);
            level.spawnEntity(falling);
            if (isTip(current, true)) {
                falling.setDamage(Math.max(1 + pos.getY() - cursor.getY(), MAX_STALACTITE_HEIGHT_FOR_DAMAGE_CALCULATION), STALACTITE_MAX_DAMAGE);
                break;
            }
            cursor = cursor.down();
        }
    }

    protected abstract SoundEvent getStalactiteLandingSound();

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
        AxisAlignedBB shape = switch (state.getValue(THICKNESS)) {
            case TIP_MERGE -> SHAPE_TIP_MERGE;
            case TIP -> state.getValue(TIP_DIRECTION) == EnumFacing.DOWN ? SHAPE_TIP_DOWN : SHAPE_TIP_UP;
            case FRUSTUM -> SHAPE_FRUSTUM;
            case MIDDLE -> SHAPE_MIDDLE;
            case BASE -> SHAPE_BASE;
        };
        Vec3d offset = state.getOffset(level, pos);
        return shape.offset(offset.x, 0.0D, offset.z);
    }

    /** A stalagmite tip hurts more than the ground. */
    @Override
    public void onFallenUpon(World level, BlockPos pos, Entity entity, float fallDistance) {
        IBlockState state = level.getBlockState(pos);
        if (isStalagmite(state) && state.getValue(THICKNESS) == DripstoneThickness.TIP) {
            entity.fall(fallDistance + STALAGMITE_FALL_DISTANCE_OFFSET, STALAGMITE_FALL_DAMAGE_MODIFIER);
        } else {
            super.onFallenUpon(level, pos, entity, fallDistance);
        }
    }

    private @Nullable EnumFacing calculateTipDirection(World level, BlockPos pos, EnumFacing defaultTipDirection) {
        if (this.isValidSpeleothemPlacement(level, pos, defaultTipDirection)) {
            return defaultTipDirection;
        }
        return this.isValidSpeleothemPlacement(level, pos, defaultTipDirection.getOpposite()) ? defaultTipDirection.getOpposite() : null;
    }

    protected DripstoneThickness calculateThickness(World level, BlockPos pos, EnumFacing tipDirection, boolean mergeOpposingTips) {
        EnumFacing baseDirection = tipDirection.getOpposite();
        IBlockState tipSide = level.getBlockState(pos.offset(tipDirection));
        if (isSpeleothemWithDirection(tipSide, baseDirection) && C.is(tipSide, this)) {
            return !mergeOpposingTips && tipSide.getValue(THICKNESS) != DripstoneThickness.TIP_MERGE
                    ? DripstoneThickness.TIP : DripstoneThickness.TIP_MERGE;
        }
        if (!isSpeleothemWithDirection(tipSide, tipDirection)) {
            return DripstoneThickness.TIP;
        }
        DripstoneThickness next = tipSide.getValue(THICKNESS);
        if (next != DripstoneThickness.TIP && next != DripstoneThickness.TIP_MERGE) {
            IBlockState baseSide = level.getBlockState(pos.offset(baseDirection));
            return !isSpeleothemWithDirection(baseSide, tipDirection) ? DripstoneThickness.BASE : DripstoneThickness.MIDDLE;
        }
        return DripstoneThickness.FRUSTUM;
    }

    private boolean isValidSpeleothemPlacement(World level, BlockPos pos, EnumFacing tipDirection) {
        BlockPos supportPos = pos.offset(tipDirection.getOpposite());
        IBlockState support = level.getBlockState(supportPos);
        return C.isFaceSturdy(support, level, supportPos, tipDirection) || isSpeleothemWithDirection(support, tipDirection) && C.is(support, this);
    }

    protected static boolean isSpeleothemWithDirection(IBlockState state, EnumFacing tipDirection) {
        return state.getBlock() instanceof SpeleothemBlock && state.getValue(TIP_DIRECTION) == tipDirection;
    }

    protected static boolean isStalagmite(IBlockState state) {
        return isSpeleothemWithDirection(state, EnumFacing.UP);
    }

    protected static boolean isStalactite(IBlockState state) {
        return isSpeleothemWithDirection(state, EnumFacing.DOWN);
    }

    protected static boolean isTip(IBlockState state, boolean includeMergedTip) {
        if (!(state.getBlock() instanceof SpeleothemBlock)) {
            return false;
        }
        DripstoneThickness thickness = state.getValue(THICKNESS);
        return thickness == DripstoneThickness.TIP || includeMergedTip && thickness == DripstoneThickness.TIP_MERGE;
    }

    protected static boolean isStalactiteStartPos(IBlockState state, World level, BlockPos pos) {
        return isStalactite(state) && !C.is(level.getBlockState(pos.up()), state.getBlock());
    }

    protected static boolean isStalagmiteStartPos(IBlockState state, World level, BlockPos pos) {
        return isStalagmite(state) && !C.is(level.getBlockState(pos.down()), state.getBlock());
    }

    public void growStalactiteOrStalagmiteIfPossible(IBlockState startState, World level, BlockPos startPos, Random random) {
        if (!this.canGrow(level, startPos)) {
            return;
        }
        BlockPos tipPos = findTip(startState, level, startPos, this.getMaxGrowthLength(), false);
        if (tipPos == null) {
            return;
        }
        IBlockState tip = level.getBlockState(tipPos);
        if (isFreeHangingStalactite(tip) && this.canTipGrow(tip, level, tipPos)) {
            List<EnumFacing> directions = this.getNaturalGrowthDirections();
            EnumFacing direction = directions.isEmpty() ? null : directions.get(random.nextInt(directions.size()));
            if (direction == EnumFacing.DOWN) {
                this.grow(level, tipPos, EnumFacing.DOWN);
            } else if (direction == EnumFacing.UP) {
                this.growStalagmiteBelow(level, tipPos);
            }
        }
    }

    protected List<EnumFacing> getNaturalGrowthDirections() {
        return J8.listOf(EnumFacing.UP, EnumFacing.DOWN);
    }

    protected boolean canGrow(World level, BlockPos pos) {
        return C.is(level.getBlockState(pos.up()), this.blockToGrowOn.getBlock());
    }

    protected static @Nullable BlockPos findTip(IBlockState state, World level, BlockPos pos, int maxSearchLength, boolean includeMergedTip) {
        if (isTip(state, includeMergedTip)) {
            return pos;
        }
        EnumFacing direction = state.getValue(TIP_DIRECTION);
        BiPredicate<BlockPos, IBlockState> path = (p, s) -> C.is(s, state.getBlock()) && s.getValue(TIP_DIRECTION) == direction;
        return findBlockVertical(level, pos, direction.getAxisDirection(), path, s -> isTip(s, includeMergedTip), maxSearchLength).orElse(null);
    }

    protected static Optional<BlockPos> findBlockVertical(World level, BlockPos pos, EnumFacing.AxisDirection axisDirection,
                                                          BiPredicate<BlockPos, IBlockState> pathPredicate,
                                                          Predicate<IBlockState> targetPredicate, int maxSteps) {
        EnumFacing direction = EnumFacing.getFacingFromAxis(axisDirection, EnumFacing.Axis.Y);
        BlockPos.MutableBlockPos cursor = C.mutable(pos);
        for (int i = 1; i < maxSteps; i++) {
            cursor.move(direction);
            IBlockState state = level.getBlockState(cursor);
            if (targetPredicate.test(state)) {
                return Optional.of(cursor.toImmutable());
            }
            if (level.isOutsideBuildHeight(cursor) || !pathPredicate.test(cursor, state)) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    private boolean canTipGrow(IBlockState tip, World level, BlockPos tipPos) {
        EnumFacing direction = tip.getValue(TIP_DIRECTION);
        IBlockState next = level.getBlockState(tipPos.offset(direction));
        if (next.getMaterial().isLiquid()) {
            return false;
        }
        return C.isAir(next) || this.isUnmergedTipWithDirection(next, direction.getOpposite());
    }

    private boolean isUnmergedTipWithDirection(IBlockState state, EnumFacing tipDirection) {
        return isTip(state, false) && state.getValue(TIP_DIRECTION) == tipDirection && C.is(state, this);
    }

    private void grow(World level, BlockPos growFromPos, EnumFacing growToDirection) {
        BlockPos target = growFromPos.offset(growToDirection);
        IBlockState state = level.getBlockState(target);
        if (this.isUnmergedTipWithDirection(state, growToDirection.getOpposite()) && this.shouldMergeTips()) {
            this.createMergedTips(state, level, target);
        } else if (C.isAir(state) || C.is(state, Blocks.WATER)) {
            this.createSpeleothem(level, target, growToDirection, DripstoneThickness.TIP);
        }
    }

    protected boolean shouldMergeTips() {
        return true;
    }

    private void createSpeleothem(World level, BlockPos pos, EnumFacing direction, DripstoneThickness thickness) {
        level.setBlockState(pos, this.getDefaultState()
                .withProperty(TIP_DIRECTION, direction)
                .withProperty(THICKNESS, thickness), 3);
    }

    private void createMergedTips(IBlockState tip, World level, BlockPos tipPos) {
        BlockPos upper;
        BlockPos lower;
        if (tip.getValue(TIP_DIRECTION) == EnumFacing.UP) {
            lower = tipPos;
            upper = tipPos.up();
        } else {
            upper = tipPos;
            lower = tipPos.down();
        }
        this.createSpeleothem(level, upper, EnumFacing.DOWN, DripstoneThickness.TIP_MERGE);
        this.createSpeleothem(level, lower, EnumFacing.UP, DripstoneThickness.TIP_MERGE);
    }

    private void growStalagmiteBelow(World level, BlockPos posAboveStalagmite) {
        BlockPos.MutableBlockPos cursor = C.mutable(posAboveStalagmite);
        for (int i = 0; i < MAX_STALAGMITE_SEARCH_RANGE_WHEN_GROWING; i++) {
            cursor.move(EnumFacing.DOWN);
            IBlockState state = level.getBlockState(cursor);
            if (state.getMaterial().isLiquid()) {
                return;
            }
            if (this.isUnmergedTipWithDirection(state, EnumFacing.UP) && this.canTipGrow(state, level, cursor)) {
                this.grow(level, cursor, EnumFacing.UP);
                return;
            }
            if (this.isValidSpeleothemPlacement(level, cursor, EnumFacing.UP) && !C.isWaterAt(level, cursor.down())) {
                this.grow(level, cursor.down(), EnumFacing.UP);
                return;
            }
            if (this.blocksStalagmiteScan(level, cursor, state)) {
                return;
            }
        }
    }

    protected boolean blocksStalagmiteScan(World level, BlockPos pos, IBlockState state) {
        return false;
    }

    protected static boolean isFreeHangingStalactite(IBlockState state) {
        return isStalactite(state) && state.getValue(THICKNESS) == DripstoneThickness.TIP;
    }

    protected int getMaxGrowthLength() {
        return 7;
    }
}
