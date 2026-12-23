package fr.frostbreker.twentysix.chaoscubed.block;

import fr.frostbreker.twentysix.common.compat.Compat;
import com.mojang.serialization.Codec;
import fr.frostbreker.twentysix.chaoscubed.init.CCBlockEntities;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import fr.frostbreker.twentysix.chaoscubed.init.CCTags;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import java.util.Random;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.block.ContainerBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateContainer;
import net.minecraft.state.EnumProperty;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import javax.annotation.Nullable;

/**
 * Potent sulfur (26.2): under a water pool it releases noxious gas; with magma below it is a periodic geyser,
 * with lava below a continuous one (02 §3, port of PotentSulfurBlock 26.4.1).
 */
public class PotentSulfurBlock extends ContainerBlock {
    public static final int ALLOWED_WATER_BLOCKS_ABOVE = 4;
    public static final EnumProperty<PotentSulfurState> STATE = EnumProperty.create("potent_sulfur_state", PotentSulfurState.class);

    public PotentSulfurBlock(AbstractBlock.Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(STATE, PotentSulfurState.DRY));
    }


    @Override
    public BlockRenderType getRenderShape(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(STATE);
    }

    @Override
    public @Nullable TileEntity newBlockEntity(net.minecraft.world.IBlockReader level) {
        return new PotentSulfurBlockEntity();
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, IWorld level,
                                     BlockPos pos, BlockPos neighborPos) {
        return validBlockState(state, level, pos);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockItemUseContext context) {
        return validBlockState(this.defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    /** enableGeysers off: a pool over magma or lava stays a plain noxious gas source. */
    static boolean geysersEnabled() {
        return TwentySixConfig.get(TwentySixConfig.CC_ENABLE_GEYSERS, true);
    }

    private static BlockState validBlockState(BlockState state, IWorldReader level, BlockPos pos) {
        if (!Compat.isWaterSource(level.getFluidState(pos.above()))) {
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
    public void onPlace(BlockState state, World level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        PotentSulfurState s = state.getValue(STATE);
        if (s == PotentSulfurState.ERUPTING || s == PotentSulfurState.CONTINUOUS) {
            level.blockEvent(pos, this, 0, 0);
            level.playSound((PlayerEntity) null, pos, s == PotentSulfurState.CONTINUOUS
                    ? CCSounds.BLOCK_POTENT_SULFUR_GEYSER_CONTINUOUS_ERUPTION.get()
                    : CCSounds.BLOCK_POTENT_SULFUR_GEYSER_ERUPTION.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        if (state.getValue(STATE) == PotentSulfurState.DRY || !Compat.isWaterSource(level.getFluidState(pos.above()))) {
            return;
        }
        spawnBubbleParticlesAt(level, random, pos.getX(), pos.getY() + 1, pos.getZ());
        spawnBubbleParticlesAt(level, random, pos.getX(), pos.getY() + 1, pos.getZ());
        if (random.nextInt(10) == 0) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), CCSounds.BLOCK_POTENT_SULFUR_NOXIOUS_GAS.get(),
                    SoundCategory.AMBIENT, 1.0F, 1.0F, false);
        }
    }

    private static void spawnBubbleParticlesAt(World level, Random random, double x, double y, double z) {
        level.addAlwaysVisibleParticle(CCParticles.SULFUR_BUBBLES.get(), x + random.nextFloat(), y + random.nextFloat(),
                z + random.nextFloat(), 0.0, 0.0, 0.0);
    }

    @Override
    public boolean triggerEvent(BlockState state, World level, BlockPos pos, int id, int param) {
        if (level.getBlockEntity(pos) instanceof PotentSulfurBlockEntity entity) {
            entity.eruptionTick = level.getGameTime();
        }
        return true;
    }
}
