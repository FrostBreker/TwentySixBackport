package fr.frostbreker.twentysix.deepfreeze.block;

import com.mojang.serialization.MapCodec;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Brittle ice (26.4): cracks when a living entity stands on it, breaks after the fourth crack
 * without drop and without water. It extends IceBlock so that lily pads can be placed on it,
 * like in 26.4 (#supports_lily_pad); everything that would turn it into water is overridden.
 */
public class BrittleIceBlock extends IceBlock {
    public static final MapCodec<BrittleIceBlock> CODEC = simpleCodec(BrittleIceBlock::new);
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    public static final int MAX_AGE = 3;
    private static final int TICK_DELAY = 24;

    public BrittleIceBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    public MapCodec<? extends IceBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level instanceof ServerLevel serverLevel
                && this.shouldEntityIncreaseCracking(entity, pos, serverLevel)
                && !serverLevel.getBlockTicks().hasScheduledTick(pos, this)) {
            if (this.slightlyMelt(state, serverLevel, pos)) {
                this.propagateMelting(serverLevel, pos);
            }
            // The scheduled tick does nothing: it only delays the next crack.
            serverLevel.scheduleTick(pos, this, TICK_DELAY);
        }
        super.stepOn(level, pos, state, entity);
    }

    protected boolean shouldEntityIncreaseCracking(Entity entity, BlockPos pos, ServerLevel level) {
        if (!(entity instanceof LivingEntity) || entity.getType().is(ModTags.EntityTypes.DOES_NOT_BREAK_BRITTLE_ICE)) {
            return false;
        }
        if (entity instanceof Player player) {
            return !level.getServer().isUnderSpawnProtection(level, pos, player);
        }
        return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    /** Neighbours of a block that just broke take one crack (no cascade). */
    protected void propagateMelting(ServerLevel level, BlockPos pos) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (Direction direction : Direction.values()) {
            cursor.setWithOffset(pos, direction);
            BlockState neighbour = level.getBlockState(cursor);
            if (neighbour.is(this) && !this.slightlyMelt(neighbour, level, cursor)) {
                level.scheduleTick(cursor, this, TICK_DELAY);
            }
        }
    }

    /** Adds one crack; returns true when the block broke instead. */
    protected boolean slightlyMelt(BlockState state, ServerLevel level, BlockPos pos) {
        int age = state.getValue(AGE);
        if (age < MAX_AGE) {
            level.setBlock(pos, state.setValue(AGE, age + 1), Block.UPDATE_CLIENTS);
            level.playSound(null, pos, ModSounds.BLOCK_BRITTLE_ICE_CRACK.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            if (age == 0) {
                // 26.4 level event 2014 (does not exist in 1.21.1): block particles without the break sound.
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                        pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 20, 0.25D, 0.25D, 0.25D, 0.0D);
            }
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
            return false;
        }
        this.melt(state, level, pos);
        return true;
    }

    @Override
    protected void melt(BlockState state, Level level, BlockPos pos) {
        level.destroyBlock(pos, false);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Delay only (see stepOn).
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Brittle ice never melts from light.
    }

    /** Block.playerDestroy: brittle ice never turns into water when broken. */
    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool) {
        player.awardStat(Stats.BLOCK_MINED.get(this));
        player.causeFoodExhaustion(0.005F);
        dropResources(state, level, pos, blockEntity, player, tool);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        AmbientIceSounds.playAmbientIceSounds(level, pos, random);
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbour, Direction direction) {
        return neighbour.is(ModTags.Blocks.FACE_OCCLUDING_ICE_BLOCKS) || super.skipRendering(state, neighbour, direction);
    }
}
