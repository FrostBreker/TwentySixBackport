package fr.frostbreker.twentysix.wildernessbound.block;

import fr.frostbreker.twentysix.common.compat.Props;
import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import fr.frostbreker.twentysix.wildernessbound.init.WBSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;

/** A bed for one night: it breaks when the player gets up, and it does not set the spawn point. */
public class StrawBedBlock extends BlockBed {
    private static final AxisAlignedBB BASE = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 0.25D, 1.0D);
    private static final AxisAlignedBB HEAD = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 0.3125D, 1.0D);
    private final MapColor color;

    public StrawBedBlock(Props props) {
        this.color = props.color;
        props.apply(this);
        this.setSoundType(props.sound);
    }

    @Override
    public TileEntity createNewTileEntity(World level, int meta) {
        return null;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return false;
    }

    @Override
    public MapColor getMapColor(IBlockState state, IBlockAccess level, BlockPos pos) {
        return this.color;
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasCustomBreakingProgress(IBlockState state) {
        return false;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
        return state.getValue(PART) == EnumPartType.HEAD ? HEAD : BASE;
    }

    @Override
    public void addCollisionBoxToList(IBlockState state, World level, BlockPos pos, AxisAlignedBB entityBox, List<AxisAlignedBB> boxes,
                                      @Nullable Entity entity, boolean actual) {
        addCollisionBoxToList(pos, entityBox, boxes, BASE);
        if (state.getValue(PART) == EnumPartType.HEAD) {
            AxisAlignedBB pillow = switch (state.getValue(FACING)) {
                case EAST -> new AxisAlignedBB(0.5D, 0.0D, 0.0D, 1.0D, 0.3125D, 1.0D);
                case SOUTH -> new AxisAlignedBB(0.0D, 0.0D, 0.5D, 1.0D, 0.3125D, 1.0D);
                case WEST -> new AxisAlignedBB(0.0D, 0.0D, 0.0D, 0.5D, 0.3125D, 1.0D);
                default -> new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 0.3125D, 0.5D);
            };
            addCollisionBoxToList(pos, entityBox, boxes, pillow);
        }
    }

    public static void destroyBed(World level, BlockPos pos) {
        level.playSound(null, pos, WBSounds.BLOCK_STRAW_BED_BREAK_LEAVE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        level.setBlockToAir(pos);
    }

    /** Where the game would blow up a bed, this one only falls apart. */
    @Override
    public boolean onBlockActivated(World level, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float x, float y,
                                    float z) {
        if (!level.isRemote) {
            BlockPos head = state.getValue(PART) == EnumPartType.HEAD ? pos : pos.offset(state.getValue(FACING));
            if (level.provider.canSleepAt(player, head) == WorldProvider.WorldSleepResult.BED_EXPLODES) {
                destroyBed(level, head);
                return true;
            }
        }
        return super.onBlockActivated(level, pos, state, player, hand, facing, x, y, z);
    }

    @Override
    public boolean isBed(IBlockState state, IBlockAccess level, BlockPos pos, @Nullable Entity player) {
        return true;
    }

    @Override
    public void setBedOccupied(IBlockAccess level, BlockPos pos, EntityPlayer player, boolean occupied) {
        super.setBedOccupied(level, pos, player, occupied);
        if (!occupied && level instanceof World world && !world.isRemote) {
            // One tick later: the player still looks for the bed to get up.
            world.scheduleUpdate(pos, this, 1);
        }
    }

    @Override
    public void updateTick(World level, BlockPos pos, IBlockState state, Random random) {
        if (!level.isRemote && state.getValue(PART) == EnumPartType.HEAD && !state.getValue(OCCUPIED)) {
            destroyBed(level, pos);
        }
    }

    /** One half alone disappears; only a player or an explosion makes it drop. */
    @Override
    public void neighborChanged(IBlockState state, World level, BlockPos pos, Block block, BlockPos from) {
        EnumFacing facing = state.getValue(FACING);
        BlockPos other = pos.offset(state.getValue(PART) == EnumPartType.FOOT ? facing : facing.getOpposite());
        if (level.getBlockState(other).getBlock() != this) {
            level.setBlockToAir(pos);
        }
    }

    @Override
    public void onLanded(World level, Entity entity) {
        entity.motionY = 0.0D;
    }

    @Override
    public void onFallenUpon(World level, BlockPos pos, Entity entity, float fallDistance) {
        entity.fall(fallDistance, 1.0F);
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return WBItems.STRAW_BED.get();
    }

    @Override
    public void dropBlockAsItemWithChance(World level, BlockPos pos, IBlockState state, float chance, int fortune) {
        if (!level.isRemote && level.rand.nextFloat() <= chance) {
            spawnAsEntity(level, pos, new ItemStack(WBItems.STRAW_BED.get()));
        }
    }

    @Override
    public void harvestBlock(World level, EntityPlayer player, BlockPos pos, IBlockState state, @Nullable TileEntity entity, ItemStack tool) {
        player.addStat(net.minecraft.stats.StatList.getBlockStats(this));
        player.addExhaustion(0.005F);
        this.dropBlockAsItem(level, pos, state, 0);
    }

    @Override
    public ItemStack getItem(World level, BlockPos pos, IBlockState state) {
        return new ItemStack(WBItems.STRAW_BED.get());
    }
}
