package fr.frostbreker.twentysix.chaoscubed.client;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.particles.BasicParticleType;

/**
 * 26.x BreakingItemParticle.SulfurCubeProvider: a breaking-item style fragment of the sulfur_cube_goo sprite
 * (random quarter of the texture, half size, full gravity), like the slime's slime_ball particle.
 */
public class SulfurCubeGooParticle extends SpriteTexturedParticle {
    private final float uo;
    private final float vo;

    protected SulfurCubeGooParticle(ClientWorld level, double x, double y, double z, IAnimatedSprite sprites) {
        super(level, x, y, z, 0.0, 0.0, 0.0);
        this.setSprite(sprites.get(this.random));
        this.gravity = 1.0F;
        this.quadSize /= 2.0F;
        this.uo = this.random.nextFloat() * 3.0F;
        this.vo = this.random.nextFloat() * 3.0F;
    }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    protected float getU0() {
        return this.sprite.getU((this.uo + 1.0F) / 4.0F);
    }

    @Override
    protected float getU1() {
        return this.sprite.getU(this.uo / 4.0F);
    }

    @Override
    protected float getV0() {
        return this.sprite.getV(this.vo / 4.0F);
    }

    @Override
    protected float getV1() {
        return this.sprite.getV((this.vo + 1.0F) / 4.0F);
    }

    public static class Provider implements IParticleFactory<BasicParticleType> {
        private final IAnimatedSprite sprites;

        public Provider(IAnimatedSprite sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(BasicParticleType type, ClientWorld level, double x, double y, double z,
                                       double xa, double ya, double za) {
            return new SulfurCubeGooParticle(level, x, y, z, this.sprites);
        }
    }
}
