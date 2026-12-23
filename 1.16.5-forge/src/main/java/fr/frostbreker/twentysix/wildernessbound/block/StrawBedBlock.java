package fr.frostbreker.twentysix.wildernessbound.block;

import com.mojang.serialization.Codec;
import fr.frostbreker.twentysix.wildernessbound.init.WBSounds;
import fr.frostbreker.twentysix.wildernessbound.init.WBStats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.concurrent.TickDelayedTask;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ActionResultType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BedPart;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.EnumProperty;
import net.minecraft.pathfinding.PathType;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import javax.annotation.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Straw bed (02 §5, 26.4.1 StrawBedBlock and AbstractBedBlock): a bed without block entity, drawn by block models. It
 * never sets the respawn point (WildernessBoundEvents), breaks without exploding where beds do not work, breaks when
 * the sleeper gets up, and counts its own statistic.
 */
public class StrawBedBlock extends HorizontalBlock {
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
            HEAD_SHAPES.put(d, VoxelShapes.or(base, pillow));
        }
    }

    public StrawBedBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(PART, BedPart.FOOT).setValue(OCCUPIED, false));
    }


    public static Direction getConnectedDirection(BlockState state) {
        Direction facing = state.getValue(FACING);
        return state.getValue(PART) == BedPart.HEAD ? facing.getOpposite() : facing;
    }

    private static Direction getNeighbourDirection(BedPart part, Direction facing) {
        return part == BedPart.FOOT ? facing : facing.getOpposite();
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        Map<Direction, VoxelShape> shapes = state.getValue(PART) == BedPart.HEAD ? HEAD_SHAPES : FOOT_SHAPES;
        return shapes.get(getConnectedDirection(state).getOpposite());
    }

    /** destroyBed: break_leave sound, then air without drops; the other half follows through updateShape. */
    public static void destroyBed(World level, BlockPos pos) {
        level.playSound(null, pos, WBSounds.BLOCK_STRAW_BED_BREAK_LEAVE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }

    @Override
    public ActionResultType use(BlockState state, World level, BlockPos pos, PlayerEntity player, net.minecraft.util.Hand hand,
                                 BlockRayTraceResult hit) {
        if (level.isClientSide) {
            return ActionResultType.CONSUME;
        }
        BedPart part = state.getValue(PART);
        BlockState other = level.getBlockState(pos.relative(getNeighbourDirection(part, state.getValue(FACING))));
        if (!other.is(this) || other.getValue(PART) == part) {
            return ActionResultType.CONSUME;
        }
        if (part != BedPart.HEAD) {
            pos = pos.relative(state.getValue(FACING));
            state = level.getBlockState(pos);
        }
        // straw_bed_rule: Nether and End destroy the bed on use (vanilla 1.21.1 BedBlock.canSetSpawn: bedWorks).
        if (!level.dimensionType().bedWorks()) {
            destroyBed(level, pos);
            return ActionResultType.SUCCESS;
        }
        if (state.getValue(OCCUPIED)) {
            if (!this.kickVillagerOutOfBed(level, pos)) {
                player.displayClientMessage(new net.minecraft.util.text.TranslationTextComponent("block.minecraft.bed.occupied"), true);
            }
            return ActionResultType.SUCCESS;
        }
        player.startSleepInBed(pos).ifLeft(problem -> {
            if (problem.getMessage() != null) {
                player.displayClientMessage(problem.getMessage(), true);
            }
        }).ifRight(unit -> player.awardStat(WBStats.SLEEP_IN_STRAW_BED.get()));
        return ActionResultType.SUCCESS;
    }

    private boolean kickVillagerOutOfBed(World level, BlockPos pos) {
        List<VillagerEntity> villagers = level.getEntitiesOfClass(VillagerEntity.class, new AxisAlignedBB(pos), LivingEntity::isSleeping);
        if (villagers.isEmpty()) {
            return false;
        }
        villagers.get(0).stopSleeping();
        return true;
    }

    @Override
    public boolean isBed(BlockState state, IBlockReader level, BlockPos pos, @Nullable net.minecraft.entity.Entity sleeper) {
        return true;
    }

    /** straw_bed_rule destroy_on_leave: break the bed one tick later, once stopSleeping has placed the sleeper. */
    @Override
    public void setBedOccupied(BlockState state, World level, BlockPos pos, LivingEntity sleeper, boolean occupied) {
        super.setBedOccupied(state, level, pos, sleeper, occupied);
        MinecraftServer server = level.getServer();
        if (!occupied && !level.isClientSide && server != null) {
            BlockPos head = pos.immutable();
            server.tell(new TickDelayedTask(server.getTickCount(), () -> {
                if (level.getBlockState(head).is(this)) {
                    destroyBed(level, head);
                }
            }));
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, IWorld level,
                                     BlockPos pos, BlockPos neighbourPos) {
        if (direction == getNeighbourDirection(state.getValue(PART), state.getValue(FACING))) {
            return neighbour.is(this) && neighbour.getValue(PART) != state.getValue(PART)
                    ? state.setValue(OCCUPIED, neighbour.getValue(OCCUPIED)) : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    public void playerWillDestroy(World level, BlockPos pos, BlockState state, PlayerEntity player) {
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
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockItemUseContext context) {
        Direction facing = context.getHorizontalDirection();
        BlockPos relative = context.getClickedPos().relative(facing);
        World level = context.getLevel();
        return level.getBlockState(relative).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(relative)
                ? this.defaultBlockState().setValue(FACING, facing) : null;
    }

    @Override
    public void setPlacedBy(World level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            BlockPos head = pos.relative(state.getValue(FACING));
            level.setBlock(head, state.setValue(PART, BedPart.HEAD), 3);
            level.blockUpdated(pos, Blocks.AIR);
            state.updateNeighbourShapes(level, pos, 3);
        }
    }

    @Override
    public long getSeed(BlockState state, BlockPos pos) {
        BlockPos source = pos.relative(state.getValue(FACING), state.getValue(PART) == BedPart.HEAD ? 0 : 1);
        return MathHelper.getSeed(source.getX(), pos.getY(), source.getZ());
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART, OCCUPIED);
    }

    @Override
    public boolean isPathfindable(BlockState state, net.minecraft.world.IBlockReader pathLevel, net.minecraft.util.math.BlockPos pathPos, PathType type) {
        return false;
    }
}
