package fr.frostbreker.twentysix.tinytakeover.client.baby;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * Baby model used when the 1.21.1 adult model class cannot take the 26.x baby geometry (different part tree):
 * renders the 26.x parts with a simple head look and leg / arm swing.
 */
public class BabyGenericModel<T extends Entity> extends HierarchicalModel<T> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart[] rightLegs;
    private final ModelPart[] leftLegs;

    public BabyGenericModel(ModelPart root) {
        this.root = root;
        ModelPart h = find(root, "head_parts");
        this.head = h != null ? h : find(root, "head");
        this.rightLegs = parts(root, "right_front_leg", "left_hind_leg", "right_leg", "left_arm");
        this.leftLegs = parts(root, "left_front_leg", "right_hind_leg", "left_leg", "right_arm");
    }

    private static ModelPart[] parts(ModelPart root, String... names) {
        return java.util.Arrays.stream(names).map(n -> find(root, n)).filter(java.util.Objects::nonNull).toArray(ModelPart[]::new);
    }

    static ModelPart find(ModelPart part, String name) {
        if (part.hasChild(name)) {
            return part.getChild(name);
        }
        for (ModelPart child : part.getAllParts().skip(1).toList()) {
            if (child.hasChild(name)) {
                return child.getChild(name);
            }
        }
        return null;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        if (head != null) {
            head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
            head.xRot += headPitch * Mth.DEG_TO_RAD;
        }
        float swing = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        for (ModelPart leg : rightLegs) {
            leg.xRot += swing;
        }
        for (ModelPart leg : leftLegs) {
            leg.xRot -= swing;
        }
    }
}
