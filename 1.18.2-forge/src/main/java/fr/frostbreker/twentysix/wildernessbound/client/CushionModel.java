package fr.frostbreker.twentysix.wildernessbound.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.RenderType;

/**
 * Cushion model (03 §4, 26.4.1 CushionModel): one box, 64 x 64 texture.
 */
public class CushionModel extends Model {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(TwentySixMod.id("cushion"), "main");
    private final ModelPart root;

    public CushionModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.root = root;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("cushion", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-31.0F, -4.0F, -1.0F, 16.0F, 4.0F, 16.0F, new CubeDeformation(-0.005F)), PartPose.offset(23.0F, 4.0F, -7.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
    }
}
