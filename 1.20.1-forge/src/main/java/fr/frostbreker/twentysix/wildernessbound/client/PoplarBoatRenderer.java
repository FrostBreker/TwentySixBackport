package fr.frostbreker.twentysix.wildernessbound.client;

import com.mojang.datafixers.util.Pair;
import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;

/** Vanilla boat model with the poplar textures. */
public class PoplarBoatRenderer extends BoatRenderer {
    private final Pair<ResourceLocation, ListModel<Boat>> model;

    public PoplarBoatRenderer(EntityRendererProvider.Context context, boolean chest) {
        super(context, chest);
        ListModel<Boat> boat = chest ? new ChestBoatModel(context.bakeLayer(ModelLayers.createChestBoatModelName(Boat.Type.OAK)))
                : new BoatModel(context.bakeLayer(ModelLayers.createBoatModelName(Boat.Type.OAK)));
        this.model = Pair.of(TwentySixMod.id("textures/entity/" + (chest ? "chest_boat" : "boat") + "/poplar.png"), boat);
    }

    @Override
    public Pair<ResourceLocation, ListModel<Boat>> getModelWithLocation(Boat boat) {
        return this.model;
    }
}
