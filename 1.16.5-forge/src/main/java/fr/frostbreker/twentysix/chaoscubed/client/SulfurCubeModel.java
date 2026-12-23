package fr.frostbreker.twentysix.chaoscubed.client;

import fr.frostbreker.twentysix.chaoscubed.entity.SulfurCube;
import net.minecraft.client.renderer.entity.model.EntityModel;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.model.ModelRenderer;
import fr.frostbreker.twentysix.client.model.PartPose;
import fr.frostbreker.twentysix.client.model.CubeListBuilder;
import fr.frostbreker.twentysix.client.model.LayerDefinition;
import fr.frostbreker.twentysix.client.model.MeshDefinition;
import net.minecraft.client.renderer.RenderType;

/**
 * SulfurCubeModel and SmallSulfurCubeModel of 26.2: one translucent cube per layer (outer shell and inner core,
 * adult 128×128 and baby 64×64 textures).
 */
public class SulfurCubeModel extends EntityModel<SulfurCube> {
    private final ModelRenderer root;

    public SulfurCubeModel(ModelRenderer root) {
        super(RenderType::entityTranslucent);
        this.root = root;
    }

    private static LayerDefinition cube(int v, float half, int texSize) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("cube", CubeListBuilder.create().texOffs(0, v)
                .addBox(-half, -half, -half, half * 2.0F, half * 2.0F, half * 2.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, texSize, texSize);
    }

    public static LayerDefinition createOuterBodyLayer() {
        return cube(0, 9.0F, 128);
    }

    public static LayerDefinition createInnerBodyLayer() {
        return cube(36, 8.0F, 128);
    }

    public static LayerDefinition createSmallOuterBodyLayer() {
        return cube(0, 5.0F, 64);
    }

    public static LayerDefinition createSmallInnerBodyLayer() {
        return cube(20, 4.0F, 64);
    }

    @Override
    public void renderToBuffer(MatrixStack poseStack, IVertexBuilder buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
    }

    public ModelRenderer root() {
        return this.root;
    }

    @Override
    public void setupAnim(SulfurCube entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }
}
