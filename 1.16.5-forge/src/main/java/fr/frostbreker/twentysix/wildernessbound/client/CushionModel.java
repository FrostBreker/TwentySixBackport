package fr.frostbreker.twentysix.wildernessbound.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.client.renderer.model.Model;
import net.minecraft.client.renderer.model.ModelRenderer;
import fr.frostbreker.twentysix.client.model.PartPose;
import fr.frostbreker.twentysix.client.model.CubeDeformation;
import fr.frostbreker.twentysix.client.model.CubeListBuilder;
import fr.frostbreker.twentysix.client.model.LayerDefinition;
import fr.frostbreker.twentysix.client.model.MeshDefinition;
import net.minecraft.client.renderer.RenderType;

/**
 * Cushion model (03 §4, 26.4.1 CushionModel): one box, 64 x 64 texture.
 */
public class CushionModel extends Model {
    private final ModelRenderer root;

    public CushionModel(ModelRenderer root) {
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
    public void renderToBuffer(MatrixStack poseStack, IVertexBuilder buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
    }
}
