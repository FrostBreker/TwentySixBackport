package fr.frostbreker.twentysix.tinytakeover.client.baby;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.twentysix.client.model.Part;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.BeeEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.util.math.MathHelper;

import java.util.Arrays;
import java.util.Objects;

/**
 * Baby model used when the adult model class of this version cannot take the 26.x baby geometry (different part tree):
 * renders the 26.x parts with a simple head look, leg / arm swing and wing flap.
 */
public class BabyGenericModel<T extends Entity> extends EntityModel<T> {
    protected final Part root;
    private final Part head;
    private final Part[] rightLegs;
    private final Part[] leftLegs;
    private final Part[] wings;

    public BabyGenericModel(Part root) {
        this.root = root;
        Part h = root.find("head_parts");
        this.head = h != null ? h : root.find("head");
        this.rightLegs = parts(root, "right_front_leg", "left_hind_leg", "right_leg", "left_arm");
        this.leftLegs = parts(root, "left_front_leg", "right_hind_leg", "left_leg", "right_arm");
        this.wings = parts(root, "right_wing", "left_wing");
    }

    private static Part[] parts(Part root, String... names) {
        return Arrays.stream(names).map(root::find).filter(Objects::nonNull).toArray(Part[]::new);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.forEachPart(Part::resetPose);
        if (this.head != null) {
            this.head.yRot += netHeadYaw * ((float) Math.PI / 180.0F);
            this.head.xRot += headPitch * ((float) Math.PI / 180.0F);
        }
        float swing = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        for (ModelRenderer leg : this.rightLegs) {
            leg.xRot += swing;
        }
        for (ModelRenderer leg : this.leftLegs) {
            leg.xRot -= swing;
        }
        if (this.wings.length == 2) {
            float flap = 0.0F;
            if (entity instanceof ChickenEntity) {
                // The chicken renderer passes the flap angle here.
                flap = -ageInTicks;
            } else if (entity instanceof BeeEntity && !entity.isOnGround()) {
                flap = MathHelper.cos(ageInTicks * 2.1F) * (float) Math.PI * 0.15F;
            }
            this.wings[0].zRot += flap;
            this.wings[1].zRot -= flap;
        }
    }

    @Override
    public void renderToBuffer(MatrixStack poseStack, IVertexBuilder buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
    }
}
