package fr.frostbreker.twentysix.client.particle;

import net.minecraft.client.particle.ParticleBreaking;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.init.Items;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** A quarter of the sprite, as the slime ball particles. */
@SideOnly(Side.CLIENT)
public class SulfurCubeGooParticle extends ParticleBreaking {
    public SulfurCubeGooParticle(World level, double x, double y, double z, TextureAtlasSprite[] sprites) {
        super(level, x, y, z, Items.SLIME_BALL, 0);
        if (sprites.length > 0) {
            this.setParticleTexture(sprites[this.rand.nextInt(sprites.length)]);
        }
    }
}
