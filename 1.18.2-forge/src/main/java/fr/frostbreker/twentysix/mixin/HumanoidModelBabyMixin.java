package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.tinytakeover.client.baby.BabyModels;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tiny Takeover 04: HumanoidModel.setupAnim places the head, body, arms and legs at absolute adult positions; on a
 * 26.x baby model those positions are moved by the offset between the baby rest pose and the adult one.
 */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelBabyMixin {
    @Shadow
    @Final
    public ModelPart head;
    @Shadow
    @Final
    public ModelPart hat;
    @Shadow
    @Final
    public ModelPart body;
    @Shadow
    @Final
    public ModelPart rightArm;
    @Shadow
    @Final
    public ModelPart leftArm;
    @Shadow
    @Final
    public ModelPart rightLeg;
    @Shadow
    @Final
    public ModelPart leftLeg;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void twentysix$babyOffsets(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                                       float headPitch, CallbackInfo ci) {
        if (!BabyModels.isBabyModel(this)) {
            return;
        }
        twentysix$shift(head, 0.0F, 0.0F, Float.NaN);
        twentysix$shift(body, 0.0F, 0.0F, Float.NaN);
        twentysix$shift(rightArm, -5.0F, 2.0F, 0.0F);
        twentysix$shift(leftArm, 5.0F, 2.0F, 0.0F);
        twentysix$shift(rightLeg, Float.NaN, 12.0F, 0.0F);
        twentysix$shift(leftLeg, Float.NaN, 12.0F, 0.0F);
        hat.copyFrom(head);
    }

    /** Adds the offset between the part's baby rest pose and the given adult rest values (NaN: axis left alone). */
    @Unique
    private static void twentysix$shift(ModelPart part, float adultX, float adultY, float adultZ) {
        PartPose rest = fr.frostbreker.twentysix.tinytakeover.client.baby.BabyGenericModel.restPose(part);
        if (!Float.isNaN(adultX)) {
            part.x += rest.x - adultX;
        }
        part.y += rest.y - adultY;
        if (!Float.isNaN(adultZ)) {
            part.z += rest.z - adultZ;
        }
    }
}
