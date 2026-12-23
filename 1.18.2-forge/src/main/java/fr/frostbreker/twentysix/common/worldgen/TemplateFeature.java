package fr.frostbreker.twentysix.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import java.util.Random;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.List;

/**
 * 26.x "template" feature: places a random structure template, random rotation, centred on the origin in X and Z.
 * (26.x optional processors are not used by the mod's features and are left out.)
 */
public class TemplateFeature extends Feature<TemplateFeature.Config> {
    /** The names of the vanilla codec of later versions. */
    private static final Codec<Rotation> ROTATION_CODEC = Codec.STRING.xmap(name -> switch (name) {
        case "clockwise_90" -> Rotation.CLOCKWISE_90;
        case "180" -> Rotation.CLOCKWISE_180;
        case "counterclockwise_90" -> Rotation.COUNTERCLOCKWISE_90;
        default -> Rotation.NONE;
    }, rotation -> switch (rotation) {
        case CLOCKWISE_90 -> "clockwise_90";
        case CLOCKWISE_180 -> "180";
        case COUNTERCLOCKWISE_90 -> "counterclockwise_90";
        case NONE -> "none";
    });

    public TemplateFeature() {
        super(Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        WorldGenLevel level = context.level();
        Random random = context.random();
        Entry entry = context.config().templates().getRandomValue(random).orElse(null);
        if (entry == null) {
            return false;
        }
        Rotation rotation = Util.getRandom(entry.rotations(), random);
        StructureTemplate template = level.getLevel().getServer().getStructureManager().getOrCreate(entry.template());
        BlockPos pos = context.origin().offset(rotatedOffset(rotation, Direction.Axis.X, template))
                .offset(rotatedOffset(rotation, Direction.Axis.Z, template));
        StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(rotation).setRandom(random);
        return template.placeInWorld(level, pos, pos, settings, random, 3);
    }

    private static Vec3i rotatedOffset(Rotation rotation, Direction.Axis axis, StructureTemplate template) {
        Direction negative = Direction.get(Direction.AxisDirection.NEGATIVE, axis);
        return rotation.rotate(negative).getNormal().multiply(template.getSize().get(axis) / 2);
    }

    public record Entry(ResourceLocation template, List<Rotation> rotations) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceLocation.CODEC.fieldOf("id").forGetter(Entry::template),
                ROTATION_CODEC.listOf().optionalFieldOf("rotations", List.of(Rotation.values())).forGetter(Entry::rotations)
        ).apply(i, Entry::new));
    }

    /** 26.x WeightedList ({data, weight}) is the 1.21.1 SimpleWeightedRandomList format. */
    public record Config(SimpleWeightedRandomList<Entry> templates) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
                SimpleWeightedRandomList.wrappedCodec(Entry.CODEC).fieldOf("templates").forGetter(Config::templates)
        ).apply(i, Config::new));
    }
}
