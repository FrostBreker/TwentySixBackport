package fr.frostbreker.twentysix.deepfreeze.item;

import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.deepfreeze.entity.IceBall;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

/** Thrown like a snowball. */
public class IceBallItem extends Item {
    public static final float PROJECTILE_SHOOT_POWER = 1.5F;

    public IceBallItem() {
        this.setMaxStackSize(16);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World level, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        level.playSound(null, player.posX, player.posY, player.posZ, ModSounds.ENTITY_ICE_BALL_THROW.get(), SoundCategory.PLAYERS,
                0.5F, 0.4F / (level.rand.nextFloat() * 0.4F + 0.8F));
        if (!level.isRemote) {
            IceBall ball = new IceBall(level, player);
            ball.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F, PROJECTILE_SHOOT_POWER, 1.0F);
            level.spawnEntity(ball);
        }
        player.addStat(StatList.getObjectUseStats(this));
        C.consume(stack, player);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
