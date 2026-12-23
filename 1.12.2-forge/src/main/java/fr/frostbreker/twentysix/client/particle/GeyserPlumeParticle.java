package fr.frostbreker.twentysix.client.particle;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class GeyserPlumeParticle extends ModParticle {
    private final double startY;
    private final double maxY;
    private final float initialPropulsion;
    private final float horizontalSprayX;
    private final float horizontalSprayZ;
    private final float minSize;
    private final float maxSize;
    private boolean done;

    public GeyserPlumeParticle(World level, double x, double y, double z, double xa, double ya, double za, int waterBlocks, TextureAtlasSprite[] sprites) {
        super(level, x + (level.rand.nextFloat() - 0.5F) * 0.2F, y + level.rand.nextFloat(), z + (level.rand.nextFloat() - 0.5F) * 0.2F,
                xa, ya, za, sprites);
        int plumeHeight = 5 * Math.max(1, waterBlocks);
        this.speedUpWhenYMotionIsBlocked = true;
        this.particleMaxAge = plumeHeight * 5;
        this.motionY = 0.0;
        this.startY = this.posY;
        this.maxY = this.startY + plumeHeight - 1.0;
        this.horizontalSprayX = (this.rand.nextFloat() - 0.5F) * 0.2F;
        this.horizontalSprayZ = (this.rand.nextFloat() - 0.5F) * 0.2F;
        this.friction = 1.0F;
        this.initialPropulsion = (waterBlocks == 1 ? 1.5F : 1.0F) * plumeHeight * 1.45F;
        this.particleGravity = -this.initialPropulsion;
        float randomized = this.getQuadSize() * 0.75F;
        this.minSize = randomized * (2.0F + plumeHeight / 8.0F);
        this.maxSize = randomized * (3.0F + plumeHeight / 8.0F);
        this.setQuadSize(this.minSize);
        this.setSpriteFromAge();
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!this.done && (this.motionY < 0.0 || this.posY > this.maxY || this.posY == this.prevPosY)) {
            this.particleMaxAge = Math.min(this.particleMaxAge, this.particleAge + 5);
            this.friction = 0.0F;
            this.done = true;
        }
        double linear = MathHelper.clamp((this.posY - this.startY) / (this.maxY - this.startY), 0.0, 1.0);
        this.particleGravity = this.initialPropulsion * (float) Math.pow(linear, 3.0) * 0.12F;
        this.motionX = linear * this.horizontalSprayX;
        this.motionZ = linear * this.horizontalSprayZ;
        this.setSpriteFromAge();
        this.setQuadSize(this.minSize + (float) (linear * (this.maxSize - this.minSize)));
    }
}
