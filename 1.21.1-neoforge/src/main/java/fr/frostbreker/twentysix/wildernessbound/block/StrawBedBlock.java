package fr.frostbreker.twentysix.wildernessbound.block;

import com.mojang.serialization.MapCodec;
import fr.frostbreker.twentysix.wildernessbound.init.WBSounds;
import fr.frostbreker.twentysix.wildernessbound.init.WBStats;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Straw bed (02 §5, 26.4.1 StrawBedBlock and AbstractBedBlock): a bed without block entity, drawn by block models. It
 * never sets the respawn point (WildernessBoundEvents), breaks without exploding where beds do not work, breaks when
 * the sleeper gets up, and counts its own statistic.
 */
public class StrawBedBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<StrawBedBlock> CODEC = simpleCodec(StrawBedBlock::new);
    public static final EnumProperty<BedPart> PART = BlockStateProperties.BED_PART;
    public static final BooleanProperty OCCUPIED = BlockStateProperties.OCCUPIED;
    /** Foot: 16 x 4 px; head: foot and the pillow box(0, 0, 0, 16, 5, 8), turned toward the connected half. */
    private static final Map<Direction, VoxelShape> FOOT_SHAPES = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape> HEAD_SHAPES = new EnumMap<>(Direction.class);

    static {
        VoxelShape base = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 4.0D, 16.0D);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            FOOT_SHAPES.put(d, base);
            VoxelShape pillow = switch (d) {
                case EAST -> Block.box(8.0D, 0.0D, 0.0D, 16.0D, 5.0D, 16.0D);
                case SOUTH -> Block.box(0.0D, 0.0D, 8.0D, 16.0D, 5.0D, 16.0D);
                case WEST -> Block.box(0.0D, 0.0D, 0.0D, 8.0D, 5.0D, 16.0D);
                default -> Block.box(0.0D, 0.0D, 0.0D, 16.0D, 5.0D, 8.0D);
            };
            HEAD_SHAPES.put(d, Shapes.or(base, pillow));
        }
    }

    public StrawBedBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(PART, BedPart.FOOT).setValue(OCCUPIED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    public static Direction getConnectedDirection(BlockState state) {
        Direction facing = state.getValue(FACING);
        return state.getValue(PART) == BedPart.HEAD ? facing.getOpposite() : facing;
    }

    private static Direction getNeighbourDirection(BedPart part, Direction facing) {
        return part == BedPart.FOOT ? facing : facing.getOpposite();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Map<Direction, VoxelShape> shapes = state.getValue(PART) == BedPart.HEAD ? HEAD_SHAPES : FOOT_SHAPES;
        return shapes.get(getConnectedDirection(state).getOpposite());
    }

    /** destroyBed: break_leave sound, then air without drops; the other half follows through updateShape. */
    public static void destroyBed(Level level, BlockPos pos) {
        level.playSound(null, pos, WBSounds.BLOCK_STRAW_BED_BREAK_LEAVE.get(), SoundSource.BLOCKS);
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.CONSUME;
        }
        BedPart part = state.getValue(PART);
        BlockState other = level.getBlockState(pos.relative(getNeighbourDirection(part, state.getValue(FACING))));
        if (!other.is(this) || other.getValue(PART) == part) {
            return InteractionResult.CONSUME;
        }
        if (part != BedPart.HEAD) {
            pos = pos.relative(state.getValue(FACING));
            state = level.getBlockState(pos);
        }
        // straw_bed_rule: Nether and End destroy the bed on use (vanilla 1.21.1 BedBlock.canSetSpawn: bedWorks).
        if (!level.dimensionType().bedWorks()) {
            destroyBed(level, pos);
            return InteractionResult.SUCCESS;
        }
        if (state.getValue(OCCUPIED)) {
            if (!this.kickVillagerOutOfBed(level, pos)) {
                player.displayClientMessage(Component.translatable("block.minecraft.bed.occupied"), true);
            }
            return InteractionResult.SUCCESS;
        }
        player.startSleepInBed(pos).ifLeft(problem -> {
            if (problem.getMessage() != null) {
                player.displayClientMessage(problem.getMessage(), true);
            }
        }).ifRight(unit -> player.awardStat(WBStats.SLEEP_IN_STRAW_BED.get()));
        return InteractionResult.SUCCESS;
    }

    private boolean kickVillagerOutOfBed(Level level, BlockPos pos) {
        List<Villager> villagers = level.getEntitiesOfClass(Villager.class, new AABB(pos), LivingEntity::isSleeping);
        if (villagers.isEmpty()) {
            return false;
        }
        villagers.get(0).stopSleeping();
        return true;
    }

    @Override
    public boolean isBed(BlockState state, BlockGetter level, BlockPos pos, @Nullable LivingEntity sleeper) {
        return true;
    }

    /** straw_bed_rule destroy_on_leave: break the bed one tick later, once stopSleeping has placed the sleeper. */
    @Override
    public void setBedOccupied(BlockState state, Level level, BlockPos pos, LivingEntity sleeper, boolean occupied) {
        super.setBedOccupied(state, level, pos, sleeper, occupied);
        MinecraftServer server = level.getServer();
        if (!occupied && !level.isClientSide && server != null) {
            BlockPos head = pos.immutable();
            server.tell(new TickTask(server.getTickCount(), () -> {
                if (level.getBlockState(head).is(this)) {
                    destroyBed(level, head);
                }
            }));
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        if (direction == getNeighbourDirection(state.getValue(PART), state.getValue(FACING))) {
            return neighbour.is(this) && neighbour.getValue(PART) != state.getValue(PART)
                    ? state.setValue(OCCUPIED, neighbour.getValue(OCCUPIED)) : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative()) {
            BedPart part = state.getValue(PART);
            if (part == BedPart.FOOT) {
                BlockPos headPos = pos.relative(getNeighbourDirection(part, state.getValue(FACING)));
                BlockState headState = level.getBlockState(headPos);
                if (headState.is(this) && headState.getValue(PART) == BedPart.HEAD) {
                    level.setBlock(headPos, Blocks.AIR.defaultBlockState(), 35);
                    level.levelEvent(player, 2001, headPos, Block.getId(headState));
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection();
        BlockPos relative = context.getClickedPos().relative(facing);
        Level level = context.getLevel();
        return level.getBlockState(relative).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(relative)
                ? this.defaultBlockState().setValue(FACING, facing) : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            BlockPos head = pos.relative(state.getValue(FACING));
            level.setBlock(head, state.setValue(PART, BedPart.HEAD), 3);
            level.blockUpdated(pos, Blocks.AIR);
            state.updateNeighbourShapes(level, pos, 3);
        }
    }

    @Override
    protected long getSeed(BlockState state, BlockPos pos) {
        BlockPos source = pos.relative(state.getValue(FACING), state.getValue(PART) == BedPart.HEAD ? 0 : 1);
        return Mth.getSeed(source.getX(), pos.getY(), source.getZ());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, OCCUPIED);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
