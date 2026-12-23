package fr.frostbreker.twentysix.wildernessbound.worldgen;

import com.mojang.serialization.Codec;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * The 26.4.1 abandoned_camp random_spread (spacing 37, separation 8, linear), with the spacing and separation read
 * from the config (04 §5.2) and no camp at all when the camps are disabled.
 */
public class CampSpreadPlacement extends RandomSpreadStructurePlacement {
    public static final Codec<CampSpreadPlacement> CODEC = Codec.INT.fieldOf("salt").xmap(CampSpreadPlacement::new, (CampSpreadPlacement p) -> p.salt()).codec();
    public static Supplier<StructurePlacementType<CampSpreadPlacement>> type;

    public CampSpreadPlacement(int salt) {
        super(Vec3i.ZERO, FrequencyReductionMethod.DEFAULT, 1.0F, salt, Optional.empty(), 37, 8, RandomSpreadType.LINEAR);
    }

    @Override
    public int spacing() {
        return TwentySixConfig.get(TwentySixConfig.WB_ABANDONED_CAMP_SPACING, 37);
    }

    @Override
    public int separation() {
        return Math.min(TwentySixConfig.get(TwentySixConfig.WB_ABANDONED_CAMP_SEPARATION, 8), this.spacing() - 1);
    }

    @Override
    public ChunkPos getPotentialStructureChunk(long seed, int chunkX, int chunkZ) {
        int spacing = this.spacing();
        int gx = Math.floorDiv(chunkX, spacing);
        int gz = Math.floorDiv(chunkZ, spacing);
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
        random.setLargeFeatureWithSalt(seed, gx, gz, this.salt());
        int range = spacing - this.separation();
        int x = RandomSpreadType.LINEAR.evaluate(random, range);
        int z = RandomSpreadType.LINEAR.evaluate(random, range);
        return new ChunkPos(gx * spacing + x, gz * spacing + z);
    }

    @Override
    public boolean isStructureChunk(ChunkGenerator generator, RandomState randomState, long seed, int chunkX, int chunkZ) {
        return TwentySixConfig.get(TwentySixConfig.WB_ENABLED, true) && TwentySixConfig.get(TwentySixConfig.WB_ENABLE_ABANDONED_CAMPS, true)
                && super.isStructureChunk(generator, randomState, seed, chunkX, chunkZ);
    }

    @Override
    public StructurePlacementType<?> type() {
        return type.get();
    }
}
