package fr.frostbreker.twentysix.wildernessbound.block;

import com.github.bsideup.jabel.Desugar;
import com.mojang.serialization.Codec;
import fr.frostbreker.twentysix.wildernessbound.init.WBSounds;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundCategory;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.item.TNTEntity;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.IGrowable;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.IntegerProperty;
import net.minecraft.pathfinding.PathType;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import javax.annotation.Nullable;

import java.util.EnumMap;
import java.util.Map;

/**
 * Shelf mushroom (02 §4, 26.4.1 ShelfMushroomBlock): grows on the side of a sturdy face, two sizes, bone meal always
 * works, entities bounce on it (restitution 0.75, half fall distance; no generic bounce system, 00 §5).
 */
public class ShelfMushroomBlock extends HorizontalBlock implements IGrowable {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_1;
    private static final float BOUNCE_RESTITUTION = 0.75F;
    private static final float FALL_DISTANCE_REDUCTION = 0.5F;
    /** SHAPES[age][facing]: the 26.4.1 shapes for NORTH (attached to the south face), turned around the block center. */
    private static final List2<Map<Direction, VoxelShape>> SHAPES = new List2<>(shapes(0), shapes(1));

    @Desugar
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
            map.put(d, VoxelShapes.or(rotated(cap, d), rotated(stem, d)));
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
    public boolean canSurvive(BlockState state, IWorldReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos supportPos = pos.relative(facing.getOpposite());
        return level.getBlockState(supportPos).isFaceSturdy(level, supportPos, facing);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return SHAPES.get(state.getValue(AGE)).get(state.getValue(FACING));
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockItemUseContext context) {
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
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, IWorld level,
                                     BlockPos pos, BlockPos neighbourPos) {
        return direction == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos)
                ? Blocks.AIR.defaultBlockState() : super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    public void fallOn(World level, BlockPos pos, Entity entity, float fallDistance) {
        BlockState state = level.getBlockState(pos);
        if (entity.isSuppressingBounce()) {
            super.fallOn(level, pos, entity, fallDistance);
        } else {
            entity.causeFallDamage(fallDistance * FALL_DISTANCE_REDUCTION, 1.0F);
        }
    }

    @Override
    public void updateEntityAfterFallOn(IBlockReader getter, Entity entity) {
        if (entity.isSuppressingBounce()) {
            super.updateEntityAfterFallOn(getter, entity);
            return;
        }
        Vector3d motion = entity.getDeltaMovement();
        if (motion.y < 0.0D) {
            double factor = entity instanceof LivingEntity ? 1.0D : 0.8D;
            entity.setDeltaMovement(motion.x, -motion.y * BOUNCE_RESTITUTION * factor, motion.z);
            World level = entity.level;
            if (!level.isClientSide && !(entity instanceof ItemEntity) && !(entity instanceof TNTEntity)) {
                level.playSound(null, entity.getOnPos(), WBSounds.BLOCK_SHELF_MUSHROOM_BOUNCE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
        }
    }

    @Override
    public boolean isValidBonemealTarget(net.minecraft.world.IBlockReader level, BlockPos pos, BlockState state, boolean clientSide) {
        return state.getValue(AGE) < 1;
    }

    @Override
    public boolean isBonemealSuccess(World level, Random random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerWorld level, Random random, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), 2);
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(FACING, AGE);
    }

    @Override
    public boolean isPathfindable(BlockState state, net.minecraft.world.IBlockReader pathLevel, net.minecraft.util.math.BlockPos pathPos, PathType type) {
        return false;
    }
}
