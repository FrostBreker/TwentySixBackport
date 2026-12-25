package fr.frostbreker.twentysix.wildernessbound.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.client.model.CubeListBuilder;
import fr.frostbreker.twentysix.client.model.LayerDefinition;
import fr.frostbreker.twentysix.client.model.MeshDefinition;
import fr.frostbreker.twentysix.client.model.Part;
import fr.frostbreker.twentysix.client.model.PartDefinition;
import fr.frostbreker.twentysix.client.model.PartPose;
import fr.frostbreker.twentysix.wildernessbound.sign.CeilingHangingSignBlock;
import fr.frostbreker.twentysix.wildernessbound.sign.HangingSignBlockEntity;
import fr.frostbreker.twentysix.wildernessbound.sign.WallHangingSignBlock;
import net.minecraft.block.BlockState;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.model.Model;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3f;

public class HangingSignRenderer extends TileEntityRenderer<HangingSignBlockEntity> {
    private static final ResourceLocation TEXTURE = TwentySixMod.id("textures/entity/signs/hanging/poplar.png");

    private final HangingSignModel model;

    public HangingSignRenderer(net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher dispatcher) {
        super(dispatcher);
        this.model = new HangingSignModel(createLayer().bakeRoot());
    }

    @Override
    public void render(HangingSignBlockEntity blockEntity, float partialTick, MatrixStack poseStack,
                       IRenderTypeBuffer bufferSource, int packedLight, int packedOverlay) {
        BlockState state = blockEntity.getBlockState();

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.9375D, 0.5D);

        float yRot;
        boolean isWall = state.getBlock() instanceof WallHangingSignBlock;
        boolean isAttached = !isWall && state.hasProperty(CeilingHangingSignBlock.ATTACHED) && state.getValue(CeilingHangingSignBlock.ATTACHED);
        if (isWall) {
            yRot = -state.getValue(WallHangingSignBlock.FACING).toYRot();
        } else {
            yRot = -((float) (state.getValue(CeilingHangingSignBlock.ROTATION) * 360) / 16.0F);
        }
        poseStack.mulPose(Vector3f.YP.rotationDegrees(yRot));
        poseStack.translate(0.0D, -0.3125D, 0.0D);

        poseStack.pushPose();
        poseStack.scale(1.0F, -1.0F, -1.0F);
        this.model.plank.visible = isWall;
        this.model.vChains.visible = isAttached;
        this.model.normalChains.visible = !isAttached;
        IVertexBuilder consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.model.renderToBuffer(poseStack, consumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();

        // Render sign text on both front and back faces
        renderSignText(blockEntity, poseStack, bufferSource, packedLight, true);
        renderSignText(blockEntity, poseStack, bufferSource, packedLight, false);

        poseStack.popPose();
    }

    private void renderSignText(HangingSignBlockEntity blockEntity, MatrixStack poseStack,
                                IRenderTypeBuffer bufferSource, int packedLight, boolean front) {
        poseStack.pushPose();
        if (!front) {
            poseStack.mulPose(Vector3f.YP.rotationDegrees(180.0F));
        }
        poseStack.translate(0.0D, -0.32D, 0.073D);
        poseStack.scale(0.0140625F, -0.0140625F, 0.0140625F);
        SignText.render(blockEntity, front, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("board", CubeListBuilder.create().texOffs(0, 12).addBox(-7.0F, 0.0F, -1.0F, 14.0F, 10.0F, 2.0F), PartPose.ZERO);
        root.addOrReplaceChild("plank", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -6.0F, -2.0F, 16.0F, 2.0F, 4.0F), PartPose.ZERO);

        PartDefinition normalChains = root.addOrReplaceChild("normalChains", CubeListBuilder.create(), PartPose.ZERO);
        normalChains.addOrReplaceChild("chainL1", CubeListBuilder.create().texOffs(0, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F), PartPose.offsetAndRotation(-5.0F, -6.0F, 0.0F, 0.0F, (float) (-Math.PI / 4.0D), 0.0F));
        normalChains.addOrReplaceChild("chainL2", CubeListBuilder.create().texOffs(6, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F), PartPose.offsetAndRotation(-5.0F, -6.0F, 0.0F, 0.0F, (float) (Math.PI / 4.0D), 0.0F));
        normalChains.addOrReplaceChild("chainR1", CubeListBuilder.create().texOffs(0, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F), PartPose.offsetAndRotation(5.0F, -6.0F, 0.0F, 0.0F, (float) (-Math.PI / 4.0D), 0.0F));
        normalChains.addOrReplaceChild("chainR2", CubeListBuilder.create().texOffs(6, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F), PartPose.offsetAndRotation(5.0F, -6.0F, 0.0F, 0.0F, (float) (Math.PI / 4.0D), 0.0F));

        root.addOrReplaceChild("vChains", CubeListBuilder.create().texOffs(14, 6).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 6.0F, 0.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static class HangingSignModel extends Model {
        public final Part root;
        public final Part plank;
        public final Part vChains;
        public final Part normalChains;

        public HangingSignModel(Part root) {
            super(RenderType::entityCutoutNoCull);
            this.root = root;
            this.plank = root.getChild("plank");
            this.normalChains = root.getChild("normalChains");
            this.vChains = root.getChild("vChains");
        }

        @Override
        public void renderToBuffer(MatrixStack poseStack, IVertexBuilder buffer, int packedLight, int packedOverlay,
                                   float red, float green, float blue, float alpha) {
            this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        }
    }
}
