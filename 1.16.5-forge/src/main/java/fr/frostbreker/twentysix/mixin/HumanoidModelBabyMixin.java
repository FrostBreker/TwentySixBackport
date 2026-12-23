package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.tinytakeover.client.baby.BabyModels;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import fr.frostbreker.twentysix.client.model.PartPose;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tiny Takeover 04: BipedModel.setupAnim places the head, body, arms and legs at absolute adult positions; on a
 * 26.x baby model those positions are moved by the offset between the baby rest pose and the adult one.
 */
@Mixin(BipedModel.class)
public abstract class HumanoidModelBabyMixin {
    @Shadow
    public ModelRenderer head;
    @Shadow
    public ModelRenderer hat;
    @Shadow
    public ModelRenderer body;
    @Shadow
    public ModelRenderer rightArm;
    @Shadow
    public ModelRenderer leftArm;
    @Shadow
    public ModelRenderer rightLeg;
    @Shadow
    public ModelRenderer leftLeg;

    @Inject(method = "setupAnim(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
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
    private static void twentysix$shift(ModelRenderer part, float adultX, float adultY, float adultZ) {
        if (!(part instanceof fr.frostbreker.twentysix.client.model.Part baby)) {
            return;
        }
        PartPose rest = baby.restPose();
        if (!Float.isNaN(adultX)) {
            part.x += rest.x - adultX;
        }
        part.y += rest.y - adultY;
        if (!Float.isNaN(adultZ)) {
            part.z += rest.z - adultZ;
        }
    }
}
