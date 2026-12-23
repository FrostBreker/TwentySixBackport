package fr.frostbreker.twentysix.chaoscubed.client;

import fr.frostbreker.twentysix.chaoscubed.entity.SulfurCube;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.RenderType;

/**
 * SulfurCubeModel and SmallSulfurCubeModel of 26.2: one translucent cube per layer (outer shell and inner core,
 * adult 128×128 and baby 64×64 textures).
 */
public class SulfurCubeModel extends HierarchicalModel<SulfurCube> {
    private final ModelPart root;

    public SulfurCubeModel(ModelPart root) {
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
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(SulfurCube entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }
}
