package fr.frostbreker.twentysix.chaoscubed.client;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.twentysix.common.compat.Compat;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.IAnimatedSprite;
import fr.frostbreker.twentysix.common.client.particle.FrictionParticle;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.fluid.Fluids;

/**
 * Bubbles rising from potent sulfur under water (port of SulfurBubbleParticle 26.4.1).
 */
public class SulfurBubbleParticle extends FrictionParticle {
    private static final float SIZE_END = 0.15F;
    private final double yStart;
    private final double yEnd;
    private final float sizeStart;
    private double yPrev;

    private SulfurBubbleParticle(ClientWorld level, double x, double y, double z, double xa, double za) {
        super(level, x, y, z);
        this.gravity = -0.04F;
        this.friction = 0.85F;
        this.setSize(0.02F, 0.02F);
        this.xd = xa * 0.2F + (this.random.nextFloat() * 2.0F - 1.0F) * 0.02F;
        this.zd = za * 0.2F + (this.random.nextFloat() * 2.0F - 1.0F) * 0.02F;
        this.sizeStart = 0.02F + 0.02F * this.random.nextFloat();
        this.quadSize = this.sizeStart;
        this.lifetime = Integer.MAX_VALUE;
        this.yStart = this.yo;
        this.yEnd = this.yo + 4.0 - 1.0;
        this.yPrev = y;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.removed && !Compat.isWaterSource(level.getFluidState(new BlockPos(this.x, this.y, this.z)))) {
            this.remove();
        }
        if (!this.removed && this.y >= this.yEnd) {
            this.remove();
        }
        if (!this.removed && this.y <= this.yPrev) {
            this.remove();
        }
        this.xd += this.randomHorizontalWiggling();
        this.zd += this.randomHorizontalWiggling();
        this.move(this.xd, 0.0, this.zd);
        float progress = (float) ((this.y - this.yStart) / (this.yEnd - this.yStart));
        this.quadSize = this.sizeStart + progress * (SIZE_END - this.sizeStart);
        this.yPrev = this.y;
    }

    private double randomHorizontalWiggling() {
        return this.random.nextFloat() * 0.003F * (this.random.nextBoolean() ? 1 : -1) * 0.5;
    }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Desugar
    public record Provider(IAnimatedSprite sprites) implements IParticleFactory<BasicParticleType> {
        @Override
        public Particle createParticle(BasicParticleType type, ClientWorld level, double x, double y, double z, double xa, double ya, double za) {
            SulfurBubbleParticle particle = new SulfurBubbleParticle(level, x, y, z, xa, ya);
            particle.pickSprite(this.sprites);
            return particle;
        }
    }
}
