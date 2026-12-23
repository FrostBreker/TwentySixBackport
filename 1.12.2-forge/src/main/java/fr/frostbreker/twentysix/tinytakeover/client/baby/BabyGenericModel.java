package fr.frostbreker.twentysix.tinytakeover.client.baby;

import fr.frostbreker.twentysix.client.model.Part;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Arrays;
import java.util.Objects;
import javax.annotation.Nullable;

/** Any baby of 26.x: legs that swing, a head that turns, wings that flap. */
@SideOnly(Side.CLIENT)
public class BabyGenericModel extends ModelBase {
    private final Part root;
    private final @Nullable Part head;
    private final Part[] rightLegs;
    private final Part[] leftLegs;
    private final Part[] wings;

    public BabyGenericModel(Part root) {
        this.root = root;
        Part parts = root.find("head_parts");
        this.head = parts != null ? parts : root.find("head");
        this.rightLegs = parts(root, "right_front_leg", "left_hind_leg", "right_leg", "left_arm");
        this.leftLegs = parts(root, "left_front_leg", "right_hind_leg", "left_leg", "right_arm");
        this.wings = parts(root, "right_wing", "left_wing");
    }

    private static Part[] parts(Part root, String... names) {
        return Arrays.stream(names).map(root::find).filter(Objects::nonNull).toArray(Part[]::new);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float yaw, float pitch, float scale, Entity entity) {
        this.root.forEachPart(Part::resetPose);
        if (this.head != null) {
            this.head.rotateAngleY += yaw * ((float) Math.PI / 180.0F);
            this.head.rotateAngleX += pitch * ((float) Math.PI / 180.0F);
        }
        float swing = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        for (Part leg : this.rightLegs) {
            leg.rotateAngleX += swing;
        }
        for (Part leg : this.leftLegs) {
            leg.rotateAngleX -= swing;
        }
        if (this.wings.length == 2 && entity instanceof EntityChicken) {
            // The renderer passes the flap angle as the age.
            this.wings[0].rotateAngleZ -= age;
            this.wings[1].rotateAngleZ += age;
        }
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, age, yaw, pitch, scale, entity);
        this.root.render(scale);
    }
}
