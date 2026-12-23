package fr.frostbreker.twentysix.mixin;

import net.minecraft.world.entity.monster.Skeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Reason: 26.4 leather armor stops the skeleton to stray conversion; the powder snow counter is private (04 §3).
 */
@Mixin(Skeleton.class)
public interface SkeletonAccessor {
    @Accessor("inPowderSnowTime")
    void twentysix$setInPowderSnowTime(int ticks);
}
