package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.wildernessbound.worldgen.CampSpreadPlacement;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** No abandoned camp when they are disabled in the config. */
@Mixin(RandomSpreadStructurePlacement.class)
public abstract class RandomSpreadPlacementMixin {
    @Shadow
    @Final
    private int salt;

    @Inject(method = "isFeatureChunk", at = @At("HEAD"), cancellable = true)
    private void twentysix$campsDisabled(ChunkGenerator generator, long seed, int x, int z, CallbackInfoReturnable<Boolean> cir) {
        if (this.salt == CampSpreadPlacement.SALT && !CampSpreadPlacement.enabled()) {
            cir.setReturnValue(false);
        }
    }
}
