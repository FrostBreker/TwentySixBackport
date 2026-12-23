package fr.frostbreker.twentysix.client.particle;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.compat.ParticleType;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;

/** Sprites and constructors of the particles of the mod. */
@SideOnly(Side.CLIENT)
public final class ParticleSprites {
    private static final TextureAtlasSprite[] NONE = new TextureAtlasSprite[0];
    private static final Map<String, List<ResourceLocation>> NAMES = new HashMap<>();
    private static final Map<String, TextureAtlasSprite[]> SPRITES = new HashMap<>();

    static {
        try (Reader reader = new InputStreamReader(ParticleSprites.class.getResourceAsStream("/data/twentysix/particles.json"), StandardCharsets.UTF_8)) {
            for (Map.Entry<String, JsonElement> entry : new JsonParser().parse(reader).getAsJsonObject().entrySet()) {
                List<ResourceLocation> names = new ArrayList<>();
                entry.getValue().getAsJsonArray().forEach(name -> {
                    ResourceLocation id = new ResourceLocation(name.getAsString());
                    names.add(new ResourceLocation(id.getNamespace(), "particle/" + id.getPath()));
                });
                NAMES.put(entry.getKey(), names);
            }
        } catch (IOException e) {
            TwentySixMod.LOGGER.error("Cannot read the particle sprites", e);
        }
    }

    private ParticleSprites() {
    }

    public static void stitch(TextureMap map) {
        NAMES.forEach((name, ids) -> SPRITES.put(name, ids.stream().map(map::registerSprite).toArray(TextureAtlasSprite[]::new)));
    }

    private static int water(ParticleType type) {
        return type.args.length > 0 ? (int) type.args[0] : 1;
    }

    private static float impulse(ParticleType type) {
        return type.args.length > 1 ? type.args[1] : 1.5F;
    }

    public static @Nullable Particle create(ParticleType type, World level, double x, double y, double z, double dx, double dy, double dz) {
        TextureAtlasSprite[] sprites = SPRITES.getOrDefault(type.name, NONE);
        return switch (type.name) {
            case "freezing" -> new FreezingParticle(level, x, y, z, sprites);
            case "sulfur_bubbles" -> new SulfurBubbleParticle(level, x, y, z, dx, dy, sprites);
            case "sulfur_cube_goo" -> new SulfurCubeGooParticle(level, x, y, z, sprites);
            case "noxious_gas" -> new NoxiousGasParticle(level, x, y, z, dx, dy, dz, sprites);
            case "noxious_gas_cloud" -> new NoxiousGasCloudParticle(level, x, y, z);
            case "geyser" -> new GeyserEruptionParticle(level, x, y, z, dx, dy, dz, water(type));
            case "geyser_plume" -> new GeyserPlumeParticle(level, x, y, z, dx, dy, dz, water(type), sprites);
            case "geyser_base", "geyser_poof" -> new GeyserBaseParticle(level, x, y, z, dx, dy, dz, water(type), impulse(type), sprites);
            case "red_poplar_leaves", "orange_poplar_leaves", "yellow_poplar_leaves" -> new PoplarLeafParticle(level, x, y, z, sprites);
            case "pause_mob_growth" -> new MobGrowthParticle(level, x, y, z, dx, dy, dz, false, sprites);
            case "reset_mob_growth" -> new MobGrowthParticle(level, x, y, z, dx, dy, dz, true, sprites);
            default -> null;
        };
    }
}
