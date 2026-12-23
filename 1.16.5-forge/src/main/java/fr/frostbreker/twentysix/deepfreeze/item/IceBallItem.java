package fr.frostbreker.twentysix.deepfreeze.item;

import fr.frostbreker.twentysix.common.compat.Compat;
import fr.frostbreker.twentysix.deepfreeze.entity.IceBall;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import net.minecraft.util.Direction;
import net.minecraft.dispenser.IPosition;
import net.minecraft.util.SoundCategory;
import net.minecraft.stats.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class IceBallItem extends Item {
    public static final float PROJECTILE_SHOOT_POWER = 1.5F;

    public IceBallItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.ENTITY_ICE_BALL_THROW.get(), SoundCategory.PLAYERS,
                0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        if (!level.isClientSide) {
            IceBall ball = new IceBall(level, player, stack);
            ball.shootFromRotation(player, player.xRot, player.yRot, 0.0F, PROJECTILE_SHOOT_POWER, 1.0F);
            level.addFreshEntity(ball);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        fr.frostbreker.twentysix.common.compat.Compat.consume(stack, player);
        return ActionResult.sidedSuccess(stack, level.isClientSide());
    }
}
