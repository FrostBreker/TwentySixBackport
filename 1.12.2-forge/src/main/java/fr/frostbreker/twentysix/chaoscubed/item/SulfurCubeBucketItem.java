package fr.frostbreker.twentysix.chaoscubed.item;

import fr.frostbreker.twentysix.chaoscubed.entity.SulfurCube;
import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import fr.frostbreker.twentysix.common.compat.C;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.StatList;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import javax.annotation.Nullable;

/** A bucket with a sulfur cube and the block inside of it. */
public class SulfurCubeBucketItem extends Item {
    public SulfurCubeBucketItem() {
        this.setMaxStackSize(1);
        this.setContainerItem(Items.BUCKET);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World level, BlockPos pos, EnumHand hand, EnumFacing facing, float x, float y, float z) {
        ItemStack stack = player.getHeldItem(hand);
        BlockPos target = C.isPassable(level, pos) ? pos : pos.offset(facing);
        if (!level.isBlockModifiable(player, pos) || !player.canPlayerEdit(target, facing, stack)) {
            return EnumActionResult.FAIL;
        }
        if (!level.isRemote) {
            SulfurCube cube = new SulfurCube(level);
            cube.setLocationAndAngles(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D, level.rand.nextFloat() * 360.0F, 0.0F);
            cube.onInitialSpawn(level.getDifficultyForLocation(target), null);
            if (stack.hasDisplayName()) {
                cube.setCustomNameTag(stack.getDisplayName());
            }
            NBTTagCompound tag = stack.getTagCompound();
            cube.loadFromBucketTag(tag == null ? new NBTTagCompound() : tag);
            cube.setFromBucket(true);
            level.spawnEntity(cube);
        }
        level.playSound(player, target, CCSounds.ITEM_BUCKET_EMPTY_SULFUR_CUBE.get(), SoundCategory.NEUTRAL, 1.0F, 1.0F);
        player.addStat(StatList.getObjectUseStats(this));
        if (!player.capabilities.isCreativeMode) {
            player.setHeldItem(hand, new ItemStack(Items.BUCKET));
        }
        return EnumActionResult.SUCCESS;
    }

    /** 26.x tooltip of the sulfur_cube_content component: "Contains: <block>". */
    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World level, List<String> tooltip, ITooltipFlag flag) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag != null && tag.hasKey("body_item", 10)) {
            ItemStack body = new ItemStack(tag.getCompoundTag("body_item"));
            tooltip.add(TextFormatting.GRAY + I18n.format("entity.twentysix.sulfur_cube.content", body.getDisplayName()));
        }
    }
}
