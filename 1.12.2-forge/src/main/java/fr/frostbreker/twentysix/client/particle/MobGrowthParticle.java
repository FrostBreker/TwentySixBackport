package fr.frostbreker.twentysix.client.particle;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class MobGrowthParticle extends ModParticle {
    public MobGrowthParticle(World level, double x, double y, double z, double xa, double ya, double za, boolean upwards, TextureAtlasSprite[] sprites) {
        super(level, x, y, z, xa, ya, za, sprites);
        this.motionX = xa;
        this.motionY = ya + (upwards ? 0.03 : -0.03);
        this.motionZ = za;
        this.particleScale *= this.rand.nextFloat() * 0.6F + 0.5F;
        this.particleMaxAge = 8;
    }
}
