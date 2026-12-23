package fr.frostbreker.twentysix.tinytakeover.client.baby;

import fr.frostbreker.twentysix.client.model.Part;
import fr.frostbreker.twentysix.client.model.PartPose;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The parts of a 26.x baby with the movements of the vanilla zombie, arms forward. */
@SideOnly(Side.CLIENT)
public class BabyHumanoidModel extends ModelZombie {
    public BabyHumanoidModel(Part root) {
        super(0.0F, false);
        this.bipedHead = root.childOrEmpty("head");
        this.bipedHeadwear = root.childOrEmpty("hat");
        this.bipedBody = root.childOrEmpty("body");
        this.bipedRightArm = root.childOrEmpty("right_arm");
        this.bipedLeftArm = root.childOrEmpty("left_arm");
        this.bipedRightLeg = root.childOrEmpty("right_leg");
        this.bipedLeftLeg = root.childOrEmpty("left_leg");
    }

    /** The vanilla animation places the parts of an adult: they are moved to the place of the baby ones. */
    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float yaw, float pitch, float scale, Entity entity) {
        this.bipedHead.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.bipedBody.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.bipedRightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
        this.bipedLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
        this.bipedRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
        this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
        super.setRotationAngles(limbSwing, limbSwingAmount, age, yaw, pitch, scale, entity);
        shift(this.bipedHead, 0.0F, 0.0F);
        shift(this.bipedBody, 0.0F, 0.0F);
        shift(this.bipedRightArm, -5.0F, 2.0F);
        shift(this.bipedLeftArm, 5.0F, 2.0F);
        shift(this.bipedRightLeg, -1.9F, 12.0F);
        shift(this.bipedLeftLeg, 1.9F, 12.0F);
        copyModelAngles(this.bipedHead, this.bipedHeadwear);
    }

    private static void shift(ModelRenderer part, float adultX, float adultY) {
        PartPose rest = ((Part) part).restPose();
        part.rotationPointX += rest.x - adultX;
        part.rotationPointY += rest.y - adultY;
        part.rotationPointZ += rest.z;
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch, float scale) {
        // The size is already the one of a baby.
        this.isChild = false;
        super.render(entity, limbSwing, limbSwingAmount, age, yaw, pitch, scale);
    }
}
