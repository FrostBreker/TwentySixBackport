package fr.frostbreker.twentysix.client.particle;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class NoxiousGasParticle extends RisingParticle {
    private final float fadeOutStart;

    public NoxiousGasParticle(World level, double x, double y, double z, double xa, double ya, double za, TextureAtlasSprite[] sprites) {
        super(level, x, y, z, 0.1F, xa, ya, za, 3.0F, sprites, 0.3F, 5, -0.02F);
        this.setRBGColorF(1.0F, 1.0F, 1.0F);
        this.particleMaxAge = (int) (6.0 / (this.rand.nextFloat() * 0.5 + 0.5) * 3.0F);
        this.fadeOutStart = this.particleMaxAge / 2.0F;
    }

    /** Drawn with the translucent particles. */
    @Override
    public boolean shouldDisableDepth() {
        return true;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.particleAge > this.fadeOutStart) {
            this.setAlphaF(MathHelper.clamp((this.particleMaxAge - (this.particleAge - this.fadeOutStart)) / this.particleMaxAge, 0.0F, 1.0F));
        }
    }
}
