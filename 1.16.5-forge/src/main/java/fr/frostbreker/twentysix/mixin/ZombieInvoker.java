package fr.frostbreker.twentysix.mixin;

import net.minecraft.entity.monster.ZombieEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Reason: freezing conversions (zombie to frostbite, husk/drowned to zombie) apply the same attribute
 * randomization as vanilla conversions; ZombieEntity.handleAttributes is protected (04 §2).
 */
@Mixin(ZombieEntity.class)
public interface ZombieInvoker {
    @Invoker("handleAttributes")
    void twentysix$handleAttributes(float specialMultiplier);
}
