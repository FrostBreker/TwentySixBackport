package fr.frostbreker.twentysix.mixin;

import com.mojang.datafixers.util.Pair;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.init.ModFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/**
 * Adds the Ice Caves climate point (26.4.1 OverworldBiomeBuilder.addUndergroundBiomes): coldest temperature,
 * ocean continentalness, positive weirdness, cave depth.
 */
@Mixin(OverworldBiomeBuilder.class)
public abstract class OverworldBiomeBuilderMixin {
    @Shadow
    @Final
    private ResourceKey<Biome>[][] MIDDLE_BIOMES_VARIANT;

    /** Wilderness Bound 04 §2.2: 26.4.1 MIDDLE_BIOMES_VARIANT[1][0] = DAPPLED_FOREST (null in 1.21.1). */
    @Inject(method = "<init>", at = @At("RETURN"))
    private void twentysix$addDappledForest(CallbackInfo ci) {
        if (fr.frostbreker.twentysix.wildernessbound.worldgen.DappledForest.shouldAdd()) {
            this.MIDDLE_BIOMES_VARIANT[1][0] = fr.frostbreker.twentysix.wildernessbound.worldgen.DappledForest.DAPPLED_FOREST;
        }
    }

    @Inject(method = "addUndergroundBiomes", at = @At("TAIL"))
    private void twentysix$addIceCaves(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer, CallbackInfo ci) {
        if (fr.frostbreker.twentysix.chaoscubed.worldgen.SulfurCaves.shouldAdd()) {
            consumer.accept(Pair.of(fr.frostbreker.twentysix.chaoscubed.worldgen.SulfurCaves.parameters(),
                    fr.frostbreker.twentysix.chaoscubed.worldgen.SulfurCaves.SULFUR_CAVES));
        }
        if (!fr.frostbreker.twentysix.deepfreeze.worldgen.IceCavesPlacement.shouldAdd()) {
            return;
        }
        consumer.accept(Pair.of(Climate.parameters(
                Climate.Parameter.span(-1.0F, -0.8F),
                Climate.Parameter.span(-1.0F, 0.7F),
                Climate.Parameter.span(-1.05F, -0.19F),
                Climate.Parameter.span(-1.0F, 1.0F),
                Climate.Parameter.span(0.2F, 0.9F),
                Climate.Parameter.span(0.5F, 1.1F),
                0.0F), ModFeatures.ICE_CAVES));
    }
}
