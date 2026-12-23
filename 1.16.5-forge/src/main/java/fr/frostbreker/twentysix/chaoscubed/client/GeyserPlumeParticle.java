package fr.frostbreker.twentysix.chaoscubed.client;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.twentysix.chaoscubed.particle.GeyserParticleOptions;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.IAnimatedSprite;
import fr.frostbreker.twentysix.common.client.particle.FrictionParticle;
import net.minecraft.util.math.MathHelper;
import java.util.Random;

/**
 * Water column of a geyser (port of GeyserPlumeParticle 26.4.1).
 */
public class GeyserPlumeParticle extends FrictionParticle {
    private final IAnimatedSprite sprites;
    private final double startY;
    private final double maxY;
    private final float initialPropulsion;
    private final float horizontalSprayX;
    private final float horizontalSprayZ;
    private final float minSize;
    private final float maxSize;
    private boolean done;

    private GeyserPlumeParticle(ClientWorld level, double x, double y, double z, double xa, double ya, double za,
                                GeyserParticleOptions options, IAnimatedSprite sprites) {
        super(level, x, y, z, xa, ya, za);
        int plumeHeight = 5 * Math.max(1, options.waterBlocks());
        this.hasPhysics = true;
        this.speedUpWhenYMotionIsBlocked = true;
        this.lifetime = plumeHeight * 5;
        this.yd = 0.0;
        this.startY = y;
        this.maxY = this.startY + plumeHeight - 1.0;
        this.horizontalSprayX = (level.getRandom().nextFloat() - 0.5F) * 0.2F;
        this.horizontalSprayZ = (level.getRandom().nextFloat() - 0.5F) * 0.2F;
        this.friction = 1.0F;
        this.initialPropulsion = (options.waterBlocks() == 1 ? 1.5F : 1.0F) * plumeHeight * 1.45F;
        this.gravity = -this.initialPropulsion;
        float randomized = this.quadSize * 0.75F;
        this.minSize = randomized * (2.0F + plumeHeight / 8.0F);
        this.maxSize = randomized * (3.0F + plumeHeight / 8.0F);
        this.quadSize = this.minSize;
        this.sprites = sprites;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.done && (this.yd < 0.0 || this.y > this.maxY || this.y == this.yo)) {
            this.lifetime = Math.min(this.lifetime, this.age + 5);
            this.friction = 0.0F;
            this.done = true;
        }
        double linear = MathHelper.clamp((this.y - this.startY) / (this.maxY - this.startY), 0.0, 1.0);
        double exponential = Math.pow(linear, 3.0);
        this.gravity = this.initialPropulsion * (float) exponential * 0.12F;
        this.xd = linear * this.horizontalSprayX;
        this.zd = linear * this.horizontalSprayZ;
        this.setSpriteFromAge(this.sprites);
        this.quadSize = this.minSize + (float) (linear * (this.maxSize - this.minSize));
    }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Desugar
    public record Provider(IAnimatedSprite sprites) implements IParticleFactory<GeyserParticleOptions> {
        @Override
        public Particle createParticle(GeyserParticleOptions options, ClientWorld level, double x, double y, double z, double xa, double ya, double za) {
            Random random = level.getRandom();
            double rx = x + (random.nextFloat() - 0.5F) * 0.2F;
            double ry = y + random.nextFloat();
            double rz = z + (random.nextFloat() - 0.5F) * 0.2F;
            return new GeyserPlumeParticle(level, rx, ry, rz, xa, ya, za, options, this.sprites);
        }
    }
}
