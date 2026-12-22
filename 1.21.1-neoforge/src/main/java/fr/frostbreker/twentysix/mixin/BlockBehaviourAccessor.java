package fr.frostbreker.twentysix.mixin;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Reason: 26.4 gives ice, packed ice, blue ice and frosted ice their own sound sets. The vanilla
 * blocks keep their IDs, so their final soundType field is replaced at common setup (02 §5).
 */
@Mixin(BlockBehaviour.class)
public interface BlockBehaviourAccessor {
    @Mutable
    @Accessor("soundType")
    void twentysix$setSoundType(SoundType soundType);

    @Accessor("soundType")
    SoundType twentysix$getSoundType();
}
