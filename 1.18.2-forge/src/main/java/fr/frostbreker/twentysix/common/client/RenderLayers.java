package fr.frostbreker.twentysix.common.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Render layers of the blocks: the models cannot name them in this version, so tools/downport.py collects them in a file. */
public final class RenderLayers {
    private RenderLayers() {
    }

    public static void register() {
        try (InputStream in = RenderLayers.class.getResourceAsStream("/assets/twentysix/render_layers.json")) {
            JsonObject json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
                Block block = ForgeRegistries.BLOCKS.getValue(TwentySixMod.id(entry.getKey()));
                RenderType type = switch (entry.getValue().getAsString()) {
                    case "translucent" -> RenderType.translucent();
                    case "cutout_mipped" -> RenderType.cutoutMipped();
                    default -> RenderType.cutout();
                };
                ItemBlockRenderTypes.setRenderLayer(block, type);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the render layers", e);
        }
    }
}
