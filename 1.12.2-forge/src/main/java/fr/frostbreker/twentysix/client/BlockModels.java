package fr.frostbreker.twentysix.client;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMap;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;

/** Registers the models: the block states follow the variants that their file names, the items have the model of their name. */
@SideOnly(Side.CLIENT)
public final class BlockModels {
    private BlockModels() {
    }

    @SubscribeEvent
    public static void onModels(ModelRegistryEvent event) {
        for (Item item : ForgeRegistries.ITEMS) {
            ResourceLocation id = item.getRegistryName();
            if (id != null && id.getNamespace().equals(TwentySixMod.MOD_ID)) {
                ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(id, "inventory"));
            }
        }
        for (Block block : ForgeRegistries.BLOCKS) {
            ResourceLocation id = block.getRegistryName();
            if (id != null && id.getNamespace().equals(TwentySixMod.MOD_ID)) {
                Set<String> used = usedProperties(id);
                if (used != null) {
                    IProperty<?>[] ignored = block.getBlockState().getProperties().stream().filter(property -> !used.contains(property.getName()))
                            .toArray(IProperty[]::new);
                    if (ignored.length > 0) {
                        ModelLoader.setCustomStateMapper(block, new StateMap.Builder().ignore(ignored).build());
                    }
                }
            }
        }
    }

    /** The properties named by the variants of the block state file; null for a multipart file. */
    private static @Nullable Set<String> usedProperties(ResourceLocation id) {
        String path = "/assets/" + id.getNamespace() + "/blockstates/" + id.getPath() + ".json";
        try (InputStream stream = BlockModels.class.getResourceAsStream(path)) {
            if (stream == null) {
                TwentySixMod.LOGGER.warn("No block state file for {}", id);
                return null;
            }
            JsonObject json = new JsonParser().parse(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            if (!json.has("variants")) {
                return null;
            }
            Set<String> names = new HashSet<>();
            json.getAsJsonObject("variants").entrySet().forEach(variant -> {
                for (String part : variant.getKey().split(",")) {
                    if (part.indexOf('=') > 0) {
                        names.add(part.substring(0, part.indexOf('=')));
                    }
                }
            });
            return names;
        } catch (IOException e) {
            return null;
        }
    }
}
