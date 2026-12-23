package fr.frostbreker.twentysix.common;

import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.common.gen.Gen;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;

/** Burn times of the mod's items (data/twentysix/vanilla_maps.json). */
public final class VanillaMaps {
    private static final Map<Item, Integer> FUELS = new HashMap<>();

    private VanillaMaps() {
    }

    public static void load() {
        JsonObject maps = Gen.json("/data/twentysix/vanilla_maps.json");
        maps.getAsJsonObject("furnace_fuels").entrySet().forEach(e -> {
            ResourceLocation id = new ResourceLocation(e.getKey());
            if (ForgeRegistries.ITEMS.containsKey(id)) {
                FUELS.put(ForgeRegistries.ITEMS.getValue(id), e.getValue().getAsInt());
            }
        });
    }

    @SubscribeEvent
    public static void onFuel(FurnaceFuelBurnTimeEvent event) {
        Integer time = FUELS.get(event.getItemStack().getItem());
        if (time != null) {
            event.setBurnTime(time);
        }
    }
}
