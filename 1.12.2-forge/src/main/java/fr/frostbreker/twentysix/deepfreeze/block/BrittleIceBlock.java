package fr.frostbreker.twentysix.deepfreeze.block;

import fr.frostbreker.twentysix.common.block.ModBlock;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.compat.ParticleType;
import fr.frostbreker.twentysix.common.compat.Props;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import net.minecraft.block.Block;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityPolarBear;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** Ice that cracks under the feet of living entities and breaks after four steps. */
public class BrittleIceBlock extends ModBlock {
    public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 3);
    public static final int MAX_AGE = 3;
    private static final int TICK_DELAY = 24;

    public BrittleIceBlock(Props props) {
        super(props);
        this.setDefaultState(this.blockState.getBaseState().withProperty(AGE, 0));
        this.setLightOpacity(3);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, AGE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(AGE, meta & 3);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(AGE);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.TRANSLUCENT;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess level, IBlockState state, BlockPos pos, EnumFacing face) {
        return BlockFaceShape.SOLID;
    }

    @Override
    public void onEntityWalk(World level, BlockPos pos, Entity entity) {
        IBlockState state = level.getBlockState(pos);
        if (!level.isRemote && state.getBlock() == this && this.shouldEntityIncreaseCracking(entity, pos, level) && !level.isUpdateScheduled(pos, this)) {
            if (this.slightlyMelt(state, level, pos)) {
                this.propagateMelting(level, pos);
            } else {
                // The scheduled tick does nothing: it only delays the next crack.
                level.scheduleUpdate(pos, this, TICK_DELAY);
            }
        }
        super.onEntityWalk(level, pos, entity);
    }

    protected boolean shouldEntityIncreaseCracking(Entity entity, BlockPos pos, World level) {
        if (!(entity instanceof EntityLivingBase) || ModTags.EntityTypes.DOES_NOT_BREAK_BRITTLE_ICE.contains(entity)) {
            return false;
        }
        if (entity instanceof EntityPlayer player) {
            return !level.getMinecraftServer().isBlockProtected(level, pos, player);
        }
        return level.getGameRules().getBoolean("mobGriefing");
    }

    protected void propagateMelting(World level, BlockPos pos) {
        for (EnumFacing direction : EnumFacing.values()) {
            BlockPos next = pos.offset(direction);
            IBlockState neighbour = level.getBlockState(next);
            if (neighbour.getBlock() == this && !this.slightlyMelt(neighbour, level, next)) {
                level.scheduleUpdate(next, this, TICK_DELAY);
            }
        }
    }

    protected boolean slightlyMelt(IBlockState state, World level, BlockPos pos) {
        int age = state.getValue(AGE);
        if (age < MAX_AGE) {
            level.setBlockState(pos, state.withProperty(AGE, age + 1), 2);
            level.playSound(null, pos, ModSounds.BLOCK_BRITTLE_ICE_CRACK.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            if (age == 0) {
                C.sendParticles(level, ParticleType.of(EnumParticleTypes.BLOCK_CRACK, Block.getStateId(state)),
                        pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 20, 0.25D, 0.25D, 0.25D, 0.0D);
            }
            return false;
        }
        level.destroyBlock(pos, false);
        return true;
    }

    /** Delay only (see onEntityWalk): brittle ice never melts from light. */
    @Override
    public void updateTick(World level, BlockPos pos, IBlockState state, Random random) {
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    protected boolean canSilkHarvest() {
        return true;
    }

    @Override
    public boolean canSilkHarvest(World level, BlockPos pos, IBlockState state, EntityPlayer player) {
        return true;
    }

    @Override
    protected ItemStack getSilkTouchDrop(IBlockState state) {
        return new ItemStack(this);
    }

    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World level, BlockPos pos, Random random) {
        AmbientIceSounds.playAmbientIceSounds(level, pos, random);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockState state, IBlockAccess level, BlockPos pos, EnumFacing side) {
        IBlockState neighbour = level.getBlockState(pos.offset(side));
        return !ModTags.Blocks.FACE_OCCLUDING_ICE_BLOCKS.contains(neighbour) && neighbour.getBlock() != this
                && super.shouldSideBeRendered(state, level, pos, side);
    }

    @Override
    public boolean canEntitySpawn(IBlockState state, Entity entity) {
        return entity instanceof EntityPolarBear;
    }
}
