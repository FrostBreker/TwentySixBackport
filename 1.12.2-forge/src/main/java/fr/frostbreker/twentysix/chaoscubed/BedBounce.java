package fr.frostbreker.twentysix.chaoscubed;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Map;
import java.util.WeakHashMap;

/** Beds bounce higher: 0.75 of the falling speed instead of 0.66. */
public final class BedBounce {
    /** The bounce of 26.x minus the vanilla one, after the air drag of the tick of the landing. */
    private static final double ADDED = (0.75D - 0.66D) * 0.98D;
    private static final Map<EntityLivingBase, Double> SERVER = new WeakHashMap<>();
    private static final Map<EntityLivingBase, Double> CLIENT = new WeakHashMap<>();

    private BedBounce() {
    }

    /** The speed turned around since the last tick, on a bed: the bounce is made stronger. */
    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        Map<EntityLivingBase, Double> speeds = entity.world.isRemote ? CLIENT : SERVER;
        if (entity.motionY < -0.2D) {
            speeds.put(entity, entity.motionY);
            return;
        }
        Double before = speeds.remove(entity);
        if (before != null && entity.motionY > 0.0D && TwentySixConfig.get(TwentySixConfig.CC_ENABLE_BED_BOUNCE_CHANGE, true)) {
            Block block = entity.world.getBlockState(new BlockPos(entity.posX, entity.posY - 0.2D, entity.posZ)).getBlock();
            if (block == Blocks.BED) {
                entity.motionY -= before * ADDED;
            }
        }
    }
}
