package fr.frostbreker.twentysix.client.particle;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Draws nothing: it only makes other particles during its life. */
@SideOnly(Side.CLIENT)
public abstract class MetaParticle extends Particle {
    protected MetaParticle(World level, double x, double y, double z) {
        super(level, x, y, z);
        this.particleMaxAge = 20;
    }

    @Override
    public void renderParticle(BufferBuilder buffer, Entity camera, float partialTicks, float rotationX, float rotationZ, float rotationYZ,
                               float rotationXY, float rotationXZ) {
    }
}
