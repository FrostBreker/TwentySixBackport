package fr.frostbreker.twentysix.mixin;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingRenderer.class)
public interface LivingEntityRendererInvoker {
    @Invoker("scale")
    void twentysix$scale(LivingEntity entity, MatrixStack poseStack, float partialTicks);
}
