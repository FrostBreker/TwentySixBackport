package fr.frostbreker.twentysix.chaoscubed.block;

import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import fr.frostbreker.twentysix.chaoscubed.init.CCTags;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.compat.FluidState;
import fr.frostbreker.twentysix.common.compat.Props;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** Under water it gives noxious gas; with magma or lava below, a geyser. */
public class PotentSulfurBlock extends BlockContainer implements Props.HasProps {
    public static final int ALLOWED_WATER_BLOCKS_ABOVE = 4;
    public static final PropertyEnum<PotentSulfurState> STATE = PropertyEnum.create("potent_sulfur_state", PotentSulfurState.class);
    private final Props props;

    public PotentSulfurBlock(Props props) {
        super(props.material, props.color);
        this.props = props;
        props.apply(this);
        this.setSoundType(props.sound);
        this.setDefaultState(this.blockState.getBaseState().withProperty(STATE, PotentSulfurState.DRY));
    }

    @Override
    public Props props() {
        return this.props;
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, STATE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(STATE, PotentSulfurState.values()[Math.min(meta, 4)]);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(STATE).ordinal();
    }

    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }

    @Override
    public TileEntity createNewTileEntity(World level, int meta) {
        return new PotentSulfurBlockEntity();
    }

    @Override
    public void neighborChanged(IBlockState state, World level, BlockPos pos, Block block, BlockPos from) {
        if (!level.isRemote) {
            setState(level, pos, state, validBlockState(state, level, pos));
        }
    }

    @Override
    public void onBlockAdded(World level, BlockPos pos, IBlockState state) {
        super.onBlockAdded(level, pos, state);
        if (!level.isRemote) {
            setState(level, pos, state, validBlockState(state, level, pos));
        }
    }

    /** Changes the state; the start of an eruption has a sound and tells the clients the time. */
    static void setState(World level, BlockPos pos, IBlockState old, IBlockState state) {
        if (old == state) {
            return;
        }
        level.setBlockState(pos, state, 3);
        PotentSulfurState s = state.getValue(STATE);
        if (s == PotentSulfurState.ERUPTING || s == PotentSulfurState.CONTINUOUS) {
            level.addBlockEvent(pos, state.getBlock(), 0, 0);
            level.playSound(null, pos, s == PotentSulfurState.CONTINUOUS ? CCSounds.BLOCK_POTENT_SULFUR_GEYSER_CONTINUOUS_ERUPTION.get()
                    : CCSounds.BLOCK_POTENT_SULFUR_GEYSER_ERUPTION.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    static boolean geysersEnabled() {
        return TwentySixConfig.get(TwentySixConfig.CC_ENABLE_GEYSERS, true);
    }

    private static IBlockState validBlockState(IBlockState state, World level, BlockPos pos) {
        if (!C.isWaterSource(level, pos.up())) {
            return state.withProperty(STATE, PotentSulfurState.DRY);
        }
        IBlockState below = level.getBlockState(pos.down());
        if (geysersEnabled() && CCTags.CAUSES_CONTINUOUS_GEYSER_ERUPTIONS.contains(below) && isSourceIfFluid(below)) {
            return state.withProperty(STATE, PotentSulfurState.CONTINUOUS);
        }
        if (geysersEnabled() && CCTags.CAUSES_PERIODIC_GEYSER_ERUPTIONS.contains(below) && isSourceIfFluid(below)) {
            boolean isGeyser = state.getValue(STATE) == PotentSulfurState.ERUPTING || state.getValue(STATE) == PotentSulfurState.DORMANT;
            if (!isGeyser && level.getTileEntity(pos) instanceof PotentSulfurBlockEntity entity) {
                entity.resetCountdown();
            }
            return state.getValue(STATE) == PotentSulfurState.ERUPTING ? state : state.withProperty(STATE, PotentSulfurState.DORMANT);
        }
        return state.withProperty(STATE, PotentSulfurState.WET);
    }

    private static boolean isSourceIfFluid(IBlockState below) {
        FluidState fluid = FluidState.of(below);
        return fluid.isEmpty() || fluid.isSource();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World level, BlockPos pos, Random random) {
        if (state.getValue(STATE) == PotentSulfurState.DRY || !C.isWaterSource(level, pos.up())) {
            return;
        }
        for (int i = 0; i < 2; i++) {
            C.addParticle(level, CCParticles.SULFUR_BUBBLES, pos.getX() + random.nextFloat(), pos.getY() + 1 + random.nextFloat(),
                    pos.getZ() + random.nextFloat(), 0.0D, 0.0D, 0.0D);
        }
        if (random.nextInt(10) == 0) {
            level.playSound(pos.getX(), pos.getY(), pos.getZ(), CCSounds.BLOCK_POTENT_SULFUR_NOXIOUS_GAS.get(), SoundCategory.AMBIENT, 1.0F, 1.0F, false);
        }
    }

    @Override
    public boolean eventReceived(IBlockState state, World level, BlockPos pos, int id, int param) {
        if (level.getTileEntity(pos) instanceof PotentSulfurBlockEntity entity) {
            entity.eruptionTick = level.getTotalWorldTime();
        }
        return true;
    }
}
