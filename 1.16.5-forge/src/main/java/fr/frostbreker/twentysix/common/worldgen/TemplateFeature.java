package fr.frostbreker.twentysix.common.worldgen;

import com.github.bsideup.jabel.Desugar;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.common.gen.FeaturePlaceContext;
import fr.frostbreker.twentysix.common.gen.Gen;
import fr.frostbreker.twentysix.common.gen.GenFeature;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.feature.template.PlacementSettings;
import net.minecraft.world.gen.feature.template.Template;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 26.x "template" feature: places a random structure template, random rotation, centred on the origin in X and Z.
 * (26.x optional processors are not used by the mod's features and are left out.)
 */
public class TemplateFeature extends GenFeature<TemplateFeature.Config> {
    @Desugar
    public record Entry(ResourceLocation template, List<Rotation> rotations, int weight) {
    }

    @Desugar
    public record Config(List<Entry> templates) {
        static Config parse(JsonObject o) {
            List<Entry> entries = new ArrayList<>();
            for (JsonElement element : o.getAsJsonArray("templates")) {
                JsonObject weighted = element.getAsJsonObject();
                JsonObject data = weighted.getAsJsonObject("data");
                List<Rotation> rotations = new ArrayList<>();
                if (data.has("rotations")) {
                    JsonArray names = data.getAsJsonArray("rotations");
                    names.forEach(name -> rotations.add(rotation(name.getAsString())));
                } else {
                    java.util.Collections.addAll(rotations, Rotation.values());
                }
                entries.add(new Entry(new ResourceLocation(data.get("id").getAsString()), rotations, Gen.getInt(weighted, "weight", 1)));
            }
            return new Config(entries);
        }
    }

    public TemplateFeature() {
        super(Config::parse);
    }

    private static Rotation rotation(String name) {
        return switch (name) {
            case "clockwise_90" -> Rotation.CLOCKWISE_90;
            case "180" -> Rotation.CLOCKWISE_180;
            case "counterclockwise_90" -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        ISeedReader level = context.level();
        Random random = context.random();
        int total = context.config().templates().stream().mapToInt(Entry::weight).sum();
        if (total <= 0) {
            return false;
        }
        int roll = random.nextInt(total);
        Entry entry = null;
        for (Entry candidate : context.config().templates()) {
            roll -= candidate.weight();
            if (roll < 0) {
                entry = candidate;
                break;
            }
        }
        Rotation rotation = entry.rotations().get(random.nextInt(entry.rotations().size()));
        Template template = level.getLevel().getServer().getStructureManager().getOrCreate(entry.template());
        BlockPos size = template.getSize();
        BlockPos pos = context.origin().relative(rotation.rotate(Direction.WEST), size.getX() / 2)
                .relative(rotation.rotate(Direction.NORTH), size.getZ() / 2);
        // Only the chunks around the generated one may be written.
        int chunkX = context.origin().getX() >> 4;
        int chunkZ = context.origin().getZ() >> 4;
        PlacementSettings settings = new PlacementSettings().setRotation(rotation).setRandom(random).setBoundingBox(new MutableBoundingBox(
                (chunkX - 1) * 16, 0, (chunkZ - 1) * 16, (chunkX + 1) * 16 + 15, 255, (chunkZ + 1) * 16 + 15));
        return template.placeInWorld(level, pos, pos, settings, random, 3);
    }
}
