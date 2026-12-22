package fr.frostbreker.twentysix.mixin;

import net.minecraft.world.entity.animal.frog.Tadpole;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Tadpole age (02 §2.2: the golden dandelion restarts it at 0).
 */
@Mixin(Tadpole.class)
public interface TadpoleAccessor {
    @Accessor("age")
    void twentysix$setAgeField(int age);
}
