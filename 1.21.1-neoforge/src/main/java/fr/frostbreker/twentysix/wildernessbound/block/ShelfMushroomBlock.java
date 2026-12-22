package fr.frostbreker.twentysix.wildernessbound.block;

import com.mojang.serialization.MapCodec;
import fr.frostbreker.twentysix.wildernessbound.init.WBSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

/**
 * Shelf mushroom (02 §4, 26.4.1 ShelfMushroomBlock): grows on the side of a sturdy face, two sizes, bone meal always
 * works, entities bounce on it (restitution 0.75, half fall distance; no generic bounce system, 00 §5).
 */
public class ShelfMushroomBlock extends HorizontalDirectionalBlock implements BonemealableBlock {
    public static final MapCodec<ShelfMushroomBlock> CODEC = simpleCodec(ShelfMushroomBlock::new);
    public static final IntegerProperty AGE = BlockStateProperties.AGE_1;
    private static final float BOUNCE_RESTITUTION = 0.75F;
    private static final float FALL_DISTANCE_REDUCTION = 0.5F;
    /** SHAPES[age][facing]: the 26.4.1 shapes for NORTH (attached to the south face), turned around the block center. */
    private static final List2<Map<Direction, VoxelShape>> SHAPES = new List2<>(shapes(0), shapes(1));

    private record List2<T>(T age0, T age1) {
        T get(int age) {
            return age == 0 ? this.age0 : this.age1;
        }
    }

    public ShelfMushroomBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(AGE, 0));
    }

    /** Block.column(sx, sz, y0, y1) of 26.x moved by (0, dy, dz), in pixels. */
    private static double[] column(double sx, double sz, double y0, double y1, double dy, double dz) {
        return new double[]{8 - sx / 2, y0 + dy, 8 - sz / 2 + dz, 8 + sx / 2, y1 + dy, 8 + sz / 2 + dz};
    }

    private static Map<Direction, VoxelShape> shapes(int i) {
        double[] cap = column(10 + i * 4, 7 + i * 3, 1 + i, 3 + i * 2, 8 - i * 2, -(i * 1.5D - 4.5D));
        double[] stem = column(6 + i * 2, 4 + i * 2, 0, 1 + i, 8 - i * 2, -(i - 6));
        Map<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            map.put(d, Shapes.or(rotated(cap, d), rotated(stem, d)));
        }
        return map;
    }

    /** NORTH -> d, turning clockwise seen from above (x, z in pixels). */
    private static VoxelShape rotated(double[] b, Direction d) {
        double x0 = b[0], z0 = b[2], x1 = b[3], z1 = b[5];
        return switch (d) {
            case EAST -> Block.box(16 - z1, b[1], x0, 16 - z0, b[4], x1);
            case SOUTH -> Block.box(16 - x1, b[1], 16 - z1, 16 - x0, b[4], 16 - z0);
            case WEST -> Block.box(z0, b[1], 16 - x1, z1, b[4], 16 - x0);
            default -> Block.box(x0, b[1], z0, x1, b[4], z1);
        };
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos supportPos = pos.relative(facing.getOpposite());
        return level.getBlockState(supportPos).isFaceSturdy(level, supportPos, facing);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(AGE)).get(state.getValue(FACING));
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState();
        for (Direction direction : context.getNearestLookingDirections()) {
            if (direction.getAxis().isHorizontal()) {
                state = state.setValue(FACING, direction.getOpposite());
                if (state.canSurvive(context.getLevel(), context.getClickedPos())) {
                    return state;
                }
            }
        }
        return null;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        return direction == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos)
                ? Blocks.AIR.defaultBlockState() : super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        if (entity.isSuppressingBounce()) {
            super.fallOn(level, state, pos, entity, fallDistance);
        } else {
            entity.causeFallDamage(fallDistance * FALL_DISTANCE_REDUCTION, 1.0F, entity.damageSources().fall());
        }
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter getter, Entity entity) {
        if (entity.isSuppressingBounce()) {
            super.updateEntityAfterFallOn(getter, entity);
            return;
        }
        Vec3 motion = entity.getDeltaMovement();
        if (motion.y < 0.0D) {
            double factor = entity instanceof LivingEntity ? 1.0D : 0.8D;
            entity.setDeltaMovement(motion.x, -motion.y * BOUNCE_RESTITUTION * factor, motion.z);
            Level level = entity.level();
            if (!level.isClientSide && !(entity instanceof ItemEntity) && !(entity instanceof PrimedTnt)) {
                level.playSound(null, entity.getOnPos(), WBSounds.BLOCK_SHELF_MUSHROOM_BOUNCE.get(), SoundSource.BLOCKS);
            }
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return state.getValue(AGE) < 1;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), 2);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, AGE);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
