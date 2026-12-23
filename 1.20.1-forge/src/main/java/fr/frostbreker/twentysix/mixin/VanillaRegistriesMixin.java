package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.deepfreeze.worldgen.IceCavesPlacement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.registries.VanillaRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The built-in (code) registries hold only the vanilla biomes: the Ice Caves climate point must not be added
 * while they are built (startup validation), or the unknown biome key fails the build.
 */
@Mixin(VanillaRegistries.class)
public abstract class VanillaRegistriesMixin {
    @Inject(method = "createLookup", at = @At("HEAD"))
    private static void twentysix$enterBuiltIn(CallbackInfoReturnable<HolderLookup.Provider> cir) {
        IceCavesPlacement.BUILT_IN_REGISTRIES.set(Boolean.TRUE);
    }

    @Inject(method = "createLookup", at = @At("RETURN"))
    private static void twentysix$leaveBuiltIn(CallbackInfoReturnable<HolderLookup.Provider> cir) {
        IceCavesPlacement.BUILT_IN_REGISTRIES.remove();
    }
}
