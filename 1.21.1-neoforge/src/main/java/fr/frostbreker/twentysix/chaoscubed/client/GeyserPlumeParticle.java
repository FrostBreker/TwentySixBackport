package fr.frostbreker.twentysix.chaoscubed.client;

import fr.frostbreker.twentysix.chaoscubed.particle.GeyserParticleOptions;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * Water column of a geyser (port of GeyserPlumeParticle 26.4.1).
 */
public class GeyserPlumeParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private final double startY;
    private final double maxY;
    private final float initialPropulsion;
    private final float horizontalSprayX;
    private final float horizontalSprayZ;
    private final float minSize;
    private final float maxSize;
    private boolean done;

    private GeyserPlumeParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za,
                                GeyserParticleOptions options, SpriteSet sprites) {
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
        double linear = Mth.clamp((this.y - this.startY) / (this.maxY - this.startY), 0.0, 1.0);
        double exponential = Math.pow(linear, 3.0);
        this.gravity = this.initialPropulsion * (float) exponential * 0.12F;
        this.xd = linear * this.horizontalSprayX;
        this.zd = linear * this.horizontalSprayZ;
        this.setSpriteFromAge(this.sprites);
        this.quadSize = this.minSize + (float) (linear * (this.maxSize - this.minSize));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<GeyserParticleOptions> {
        @Override
        public Particle createParticle(GeyserParticleOptions options, ClientLevel level, double x, double y, double z, double xa, double ya, double za) {
            RandomSource random = level.getRandom();
            double rx = x + (random.nextFloat() - 0.5F) * 0.2F;
            double ry = y + random.nextFloat();
            double rz = z + (random.nextFloat() - 0.5F) * 0.2F;
            return new GeyserPlumeParticle(level, rx, ry, rz, xa, ya, za, options, this.sprites);
        }
    }
}
