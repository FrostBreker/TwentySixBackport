package fr.frostbreker.twentysix.client.particle;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class GeyserBaseParticle extends RisingParticle {
    /** The impulse grows with the water above the geyser. */
    public GeyserBaseParticle(World level, double x, double y, double z, double xa, double ya, double za, int waterBlocks, float impulseBase,
                              TextureAtlasSprite[] sprites) {
        super(level, x + (level.rand.nextFloat() - 0.5F) * 0.5F, y + (level.rand.nextFloat() - 0.5F) * 0.5F + 0.2F,
                z + (level.rand.nextFloat() - 0.5F) * 0.5F, impulseBase + 0.25F * waterBlocks, xa, ya, za, 3.0F + 0.125F * waterBlocks,
                sprites, 0.0F, 0, 0.0F);
        this.friction = 0.725F;
        this.setRBGColorF(1.0F, 1.0F, 1.0F);
        this.motionY = Math.abs(this.motionY);
        this.particleMaxAge = (int) (25.0F * (0.8F + 0.2F * this.rand.nextFloat()));
    }
}
