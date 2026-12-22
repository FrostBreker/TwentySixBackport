package fr.frostbreker.twentysix.chaoscubed.block;

import com.mojang.serialization.MapCodec;
import fr.frostbreker.twentysix.chaoscubed.init.CCBlockEntities;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import fr.frostbreker.twentysix.chaoscubed.init.CCTags;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

/**
 * Potent sulfur (26.2): under a water pool it releases noxious gas; with magma below it is a periodic geyser,
 * with lava below a continuous one (02 §3, port of PotentSulfurBlock 26.4.1).
 */
public class PotentSulfurBlock extends BaseEntityBlock {
    public static final MapCodec<PotentSulfurBlock> CODEC = simpleCodec(PotentSulfurBlock::new);
    public static final int ALLOWED_WATER_BLOCKS_ABOVE = 4;
    public static final EnumProperty<PotentSulfurState> STATE = EnumProperty.create("potent_sulfur_state", PotentSulfurState.class);

    public PotentSulfurBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(STATE, PotentSulfurState.DRY));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STATE);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PotentSulfurBlockEntity(pos, state);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        return validBlockState(state, level, pos);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return validBlockState(this.defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    /** enableGeysers off: a pool over magma or lava stays a plain noxious gas source. */
    static boolean geysersEnabled() {
        return TwentySixConfig.get(TwentySixConfig.CC_ENABLE_GEYSERS, true);
    }

    private static BlockState validBlockState(BlockState state, LevelReader level, BlockPos pos) {
        if (!level.getFluidState(pos.above()).isSourceOfType(Fluids.WATER)) {
            return state.setValue(STATE, PotentSulfurState.DRY);
        }
        BlockState below = level.getBlockState(pos.below());
        if (geysersEnabled() && below.is(CCTags.CAUSES_CONTINUOUS_GEYSER_ERUPTIONS) && isSourceIfFluid(below)) {
            return state.setValue(STATE, PotentSulfurState.CONTINUOUS);
        }
        if (geysersEnabled() && below.is(CCTags.CAUSES_PERIODIC_GEYSER_ERUPTIONS) && isSourceIfFluid(below)) {
            boolean isGeyser = state.getValue(STATE) == PotentSulfurState.ERUPTING || state.getValue(STATE) == PotentSulfurState.DORMANT;
            if (!isGeyser && level.getBlockEntity(pos) instanceof PotentSulfurBlockEntity entity) {
                entity.resetCountdown();
            }
            return state.getValue(STATE) == PotentSulfurState.ERUPTING ? state : state.setValue(STATE, PotentSulfurState.DORMANT);
        }
        return state.setValue(STATE, PotentSulfurState.WET);
    }

    private static boolean isSourceIfFluid(BlockState below) {
        FluidState fluid = below.getFluidState();
        return fluid.isEmpty() || fluid.isSource();
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        PotentSulfurState s = state.getValue(STATE);
        if (s == PotentSulfurState.ERUPTING || s == PotentSulfurState.CONTINUOUS) {
            level.blockEvent(pos, this, 0, 0);
            level.playSound((Player) null, pos, s == PotentSulfurState.CONTINUOUS
                    ? CCSounds.BLOCK_POTENT_SULFUR_GEYSER_CONTINUOUS_ERUPTION.get()
                    : CCSounds.BLOCK_POTENT_SULFUR_GEYSER_ERUPTION.get(), SoundSource.BLOCKS);
            level.gameEvent(GameEvent.BLOCK_ACTIVATE, pos, GameEvent.Context.of(state));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(STATE) == PotentSulfurState.DRY || !level.getFluidState(pos.above()).isSourceOfType(Fluids.WATER)) {
            return;
        }
        spawnBubbleParticlesAt(level, random, pos.getX(), pos.getY() + 1, pos.getZ());
        spawnBubbleParticlesAt(level, random, pos.getX(), pos.getY() + 1, pos.getZ());
        if (random.nextInt(10) == 0) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), CCSounds.BLOCK_POTENT_SULFUR_NOXIOUS_GAS.get(),
                    SoundSource.AMBIENT, 1.0F, 1.0F, false);
        }
    }

    private static void spawnBubbleParticlesAt(Level level, RandomSource random, double x, double y, double z) {
        level.addAlwaysVisibleParticle(CCParticles.SULFUR_BUBBLES.get(), x + random.nextFloat(), y + random.nextFloat(),
                z + random.nextFloat(), 0.0, 0.0, 0.0);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        if (level.getBlockEntity(pos) instanceof PotentSulfurBlockEntity entity) {
            entity.eruptionTick = level.getGameTime();
        }
        return true;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        boolean client = level.isClientSide();
        BlockEntityTicker<PotentSulfurBlockEntity> ticker = switch (state.getValue(STATE)) {
            case DRY -> null;
            case WET -> client ? PotentSulfurBlockEntity::clientNoxiousGasTick : PotentSulfurBlockEntity::serverNauseaTick;
            case DORMANT -> client ? PotentSulfurBlockEntity::clientNoxiousGasTick
                    : PotentSulfurBlockEntity.then(PotentSulfurBlockEntity::serverCountdownTick, PotentSulfurBlockEntity::serverNauseaTick);
            case ERUPTING -> client
                    ? PotentSulfurBlockEntity.then(PotentSulfurBlockEntity.clientGeyserPlume(CCSounds.BLOCK_POTENT_SULFUR_GEYSER_ERUPTION_ACTIVE),
                    PotentSulfurBlockEntity::launchEntitiesTick)
                    : PotentSulfurBlockEntity.then(PotentSulfurBlockEntity::launchEntitiesTick, PotentSulfurBlockEntity::serverCountdownTick);
            case CONTINUOUS -> client
                    ? PotentSulfurBlockEntity.then(PotentSulfurBlockEntity.clientGeyserPlume(CCSounds.BLOCK_POTENT_SULFUR_GEYSER_CONTINUOUS_ERUPTION_ACTIVE),
                    PotentSulfurBlockEntity::launchEntitiesTick)
                    : PotentSulfurBlockEntity::launchEntitiesTick;
        };
        return ticker == null ? null : createTickerHelper(type, CCBlockEntities.POTENT_SULFUR.get(), ticker);
    }
}
