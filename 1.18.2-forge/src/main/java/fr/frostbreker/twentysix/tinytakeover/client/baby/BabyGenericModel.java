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

    /** Rest poses of the baked baby parts: the parts do not keep them in this version. */
    private static final java.util.Map<ModelPart, net.minecraft.client.model.geom.PartPose> REST = new java.util.WeakHashMap<>();

    /** Remembers the poses of a freshly baked tree. */
    public static ModelPart remember(ModelPart root) {
        root.getAllParts().forEach(part -> REST.put(part, part.storePose()));
        return root;
    }

    public static net.minecraft.client.model.geom.PartPose restPose(ModelPart part) {
        return REST.getOrDefault(part, net.minecraft.client.model.geom.PartPose.ZERO);
    }

    private static ModelPart child(ModelPart part, String name) {
        try {
            return part.getChild(name);
        } catch (java.util.NoSuchElementException e) {
            return null;
        }
    }

    static ModelPart find(ModelPart part, String name) {
        for (ModelPart parent : part.getAllParts().toList()) {
            ModelPart child = child(parent, name);
            if (child != null) {
                return child;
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
        this.root().getAllParts().forEach(part -> part.loadPose(restPose(part)));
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
