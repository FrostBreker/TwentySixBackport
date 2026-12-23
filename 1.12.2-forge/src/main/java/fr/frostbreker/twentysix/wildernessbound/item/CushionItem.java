package fr.frostbreker.twentysix.wildernessbound.item;

import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.compat.Tag;
import fr.frostbreker.twentysix.wildernessbound.entity.Cushion;
import fr.frostbreker.twentysix.wildernessbound.init.WBSounds;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;

public class CushionItem extends Item {
    public static final Tag<Block> CUSHION_USES_COLLISION_SHAPE = Tag.block("cushion_uses_collision_shape");
    private final EnumDyeColor color;

    public CushionItem(EnumDyeColor color) {
        this.color = color;
    }

    public EnumDyeColor getColor() {
        return this.color;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World level, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        IBlockState state = level.getBlockState(pos);
        double y = pos.getY() + hitY;
        BlockPos target = state.getBlock().isReplaceable(level, pos) ? pos : pos.offset(facing);
        if (C.is(state, CUSHION_USES_COLLISION_SHAPE)) {
            // Cauldrons: the cushion goes inside, on the bottom.
            Vec3d from = player.getPositionEyes(1.0F);
            Vec3d hit = new Vec3d(pos).add(hitX, hitY, hitZ);
            RayTraceResult inside = clipCollision(level, state, pos, from, hit.add(hit.subtract(from).normalize().scale(2.0D)));
            if (inside != null) {
                facing = inside.sideHit;
                y = inside.hitVec.y;
                target = pos;
            }
        }
        ItemStack stack = player.getHeldItem(hand);
        if (facing != EnumFacing.UP || !player.canPlayerEdit(target, facing, stack)) {
            return EnumActionResult.FAIL;
        }
        AxisAlignedBB box = Cushion.boxAt(target.getX() + 0.5D, y, target.getZ() + 0.5D);
        if (!Cushion.canBePlacedAt(level, box) || !level.getEntitiesWithinAABB(Cushion.class, box).isEmpty()) {
            return EnumActionResult.FAIL;
        }
        if (!level.isRemote) {
            Cushion cushion = new Cushion(level);
            cushion.setColor(this.color);
            if (stack.hasDisplayName()) {
                cushion.setCustomNameTag(stack.getDisplayName());
            }
            cushion.setLocationAndAngles(target.getX() + 0.5D, y, target.getZ() + 0.5D, player.getHorizontalFacing().getHorizontalAngle(), 0.0F);
            level.spawnEntity(cushion);
            cushion.destroyIfInFire();
            level.playSound(null, cushion.posX, cushion.posY, cushion.posZ, WBSounds.ENTITY_CUSHION_PLACE.get(), SoundCategory.BLOCKS, 0.75F, 0.8F);
        }
        C.consume(stack, player);
        return EnumActionResult.SUCCESS;
    }

    private static @Nullable RayTraceResult clipCollision(World level, IBlockState state, BlockPos pos, Vec3d from, Vec3d to) {
        List<AxisAlignedBB> boxes = new ArrayList<>();
        state.addCollisionBoxToList(level, pos, new AxisAlignedBB(pos), boxes, null, false);
        RayTraceResult closest = null;
        for (AxisAlignedBB box : boxes) {
            RayTraceResult hit = box.calculateIntercept(from, to);
            if (hit != null && (closest == null || hit.hitVec.squareDistanceTo(from) < closest.hitVec.squareDistanceTo(from))) {
                closest = hit;
            }
        }
        return closest;
    }
}
