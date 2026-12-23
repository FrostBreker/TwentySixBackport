package fr.frostbreker.twentysix.common.client.particle;

import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.world.ClientWorld;

/** A particle with its own friction, like every particle since 1.17. */
public abstract class FrictionParticle extends SpriteTexturedParticle {
    protected float friction = 0.98F;
    protected boolean speedUpWhenYMotionIsBlocked;

    protected FrictionParticle(ClientWorld level, double x, double y, double z) {
        super(level, x, y, z);
    }

    protected FrictionParticle(ClientWorld level, double x, double y, double z, double xd, double yd, double zd) {
        super(level, x, y, z, xd, yd, zd);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        this.yd -= 0.04D * this.gravity;
        this.move(this.xd, this.yd, this.zd);
        if (this.speedUpWhenYMotionIsBlocked && this.y == this.yo) {
            this.xd *= 1.1D;
            this.zd *= 1.1D;
        }
        this.xd *= this.friction;
        this.yd *= this.friction;
        this.zd *= this.friction;
        if (this.onGround) {
            this.xd *= 0.7D;
            this.zd *= 0.7D;
        }
    }
}
