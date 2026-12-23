package fr.frostbreker.twentysix.chaoscubed.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.entity.SulfurCube;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port of SulfurCubeRenderer and SulfurCubeInnerLayer (26.2), 03 §8. The renderer's own model is the inner core
 * (hidden when a block is swallowed); the swallowed block, then the translucent outer shell, are layers so that the
 * shell is drawn last (26.x orders the inner layer before the body).
 */
public class SulfurCubeRenderer extends MobRenderer<SulfurCube, SulfurCubeModel> {
    public static final ModelLayerLocation SULFUR_CUBE = layer("sulfur_cube");
    public static final ModelLayerLocation SULFUR_CUBE_SMALL = layer("sulfur_cube_small");
    public static final ModelLayerLocation SULFUR_CUBE_INNER = layer("sulfur_cube_inner");
    public static final ModelLayerLocation SULFUR_CUBE_SMALL_INNER = layer("sulfur_cube_small_inner");
    private static final ResourceLocation OUTER = TwentySixMod.id("textures/entity/sulfur_cube/sulfur_cube_outer.png");
    private static final ResourceLocation OUTER_SMALL = TwentySixMod.id("textures/entity/sulfur_cube/sulfur_cube_outer_small.png");
    private static final ResourceLocation INNER = TwentySixMod.id("textures/entity/sulfur_cube/sulfur_cube_inner.png");
    private static final ResourceLocation INNER_SMALL = TwentySixMod.id("textures/entity/sulfur_cube/sulfur_cube_inner_small.png");

    private final SulfurCubeModel innerModel;
    private final SulfurCubeModel smallInnerModel;

    public SulfurCubeRenderer(EntityRendererProvider.Context context) {
        super(context, new SulfurCubeModel(context.bakeLayer(SULFUR_CUBE_INNER)), 0.25F);
        this.innerModel = this.model;
        this.smallInnerModel = new SulfurCubeModel(context.bakeLayer(SULFUR_CUBE_SMALL_INNER));
        this.addLayer(new ContainedBlockLayer(this, net.minecraft.client.Minecraft.getInstance().getBlockRenderer()));
        this.addLayer(new OuterLayer(this, new SulfurCubeModel(context.bakeLayer(SULFUR_CUBE)),
                new SulfurCubeModel(context.bakeLayer(SULFUR_CUBE_SMALL))));
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(TwentySixMod.id(name), "main");
    }

    @Override
    public void render(SulfurCube entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light) {
        this.model = entity.isBaby() ? this.smallInnerModel : this.innerModel;
        this.model.root().visible = !hasBlock(entity);
        this.shadowRadius = 0.25F * entity.getSize();
        super.render(entity, yaw, partialTicks, poseStack, buffers, light);
        this.model.root().visible = true;
    }

    static boolean hasBlock(SulfurCube entity) {
        return !entity.getItemBySlot(SulfurCube.BODY_SLOT).isEmpty();
    }

    static float fuseRemaining(SulfurCube entity, float partialTicks) {
        return entity.isPrimed() ? entity.getFuse() - partialTicks + 1.0F : 0.0F;
    }

    /** TntRenderer: white flash every 5 ticks. */
    static boolean isLit(float fuse) {
        return fuse > 0.0F && (int) fuse / 5 % 2 == 0;
    }

    @Override
    protected float getWhiteOverlayProgress(SulfurCube entity, float partialTicks) {
        return isLit(fuseRemaining(entity, partialTicks)) ? 1.0F : 0.0F;
    }

    @Override
    protected void scale(SulfurCube entity, PoseStack poseStack, float partialTicks) {
        // downscaleSlightly, then AbstractCubeMobRenderer size and squish.
        poseStack.scale(0.999F, 0.999F, 0.999F);
        poseStack.translate(0.0F, 0.001F, 0.0F);
        float size = entity.getSize();
        float ss = hasBlock(entity) ? 0.0F : Mth.lerp(partialTicks, entity.oSquish, entity.squish) / (size * 0.5F + 1.0F);
        float w = 1.0F / (ss + 1.0F);
        poseStack.scale(w * size, 1.0F / w * size, w * size);
        float fuse = fuseRemaining(entity, partialTicks);
        if (fuse < 10.0F && fuse > 0.0F) {
            // TntRenderer swell.
            float swell = Mth.clamp(1.0F - fuse / 10.0F, 0.0F, 1.0F);
            swell *= swell;
            swell *= swell;
            float s = 1.0F + swell * 0.3F;
            poseStack.scale(s, s, s);
        }
        boolean baby = entity.isBaby();
        float vOffset = baby ? 1.24F : 0.98F;
        float extra = baby ? 1.0F : 0.5F;
        float pixel = (entity.isInvisible() ? 0.0F : 1.0F) / 16.0F;
        poseStack.scale(extra, extra, extra);
        poseStack.translate(0.0F, vOffset - pixel, 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(SulfurCube entity) {
        return entity.isBaby() ? INNER_SMALL : INNER;
    }

    private static class ContainedBlockLayer extends RenderLayer<SulfurCube, SulfurCubeModel> {
        private final BlockRenderDispatcher blocks;

        ContainedBlockLayer(RenderLayerParent<SulfurCube, SulfurCubeModel> parent, BlockRenderDispatcher blocks) {
            super(parent);
            this.blocks = blocks;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffers, int light, SulfurCube entity, float limbSwing,
                           float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            ItemStack stack = entity.getItemBySlot(SulfurCube.BODY_SLOT);
            if (!(stack.getItem() instanceof BlockItem blockItem)) {
                return;
            }
            BlockState state = blockItem.getBlock().defaultBlockState();
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, isLit(fuseRemaining(entity, partialTicks)) ? 1.0F : 0.0F);
            poseStack.pushPose();
            poseStack.mulPose(Vector3f.XP.rotationDegrees(180.0F));
            if (entity.isBaby()) {
                poseStack.scale(0.5F, 0.5F, 0.5F);
            }
            poseStack.translate(-0.5F, -0.518F, -0.5F);
            this.blocks.renderSingleBlock(state, poseStack, buffers, light, overlay);
            poseStack.popPose();
        }
    }

    private static class OuterLayer extends RenderLayer<SulfurCube, SulfurCubeModel> {
        private final SulfurCubeModel model;
        private final SulfurCubeModel smallModel;

        OuterLayer(RenderLayerParent<SulfurCube, SulfurCubeModel> parent, SulfurCubeModel model, SulfurCubeModel smallModel) {
            super(parent);
            this.model = model;
            this.smallModel = smallModel;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffers, int light, SulfurCube entity, float limbSwing,
                           float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            boolean glowingInvisible = Minecraft.getInstance().shouldEntityAppearGlowing(entity) && entity.isInvisible();
            if (entity.isInvisible() && !glowingInvisible) {
                return;
            }
            ResourceLocation texture = entity.isBaby() ? OUTER_SMALL : OUTER;
            RenderType type = glowingInvisible ? RenderType.outline(texture) : RenderType.entityTranslucent(texture);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, isLit(fuseRemaining(entity, partialTicks)) ? 1.0F : 0.0F);
            (entity.isBaby() ? this.smallModel : this.model).renderToBuffer(poseStack, buffers.getBuffer(type), light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
