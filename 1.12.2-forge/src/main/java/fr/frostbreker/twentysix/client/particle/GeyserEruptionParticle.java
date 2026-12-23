package fr.frostbreker.twentysix.client.particle;

import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.compat.ParticleType;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class GeyserEruptionParticle extends MetaParticle {
    private final int waterBlocks;
    private final Vec3d motion;

    public GeyserEruptionParticle(World level, double x, double y, double z, double xa, double ya, double za, int waterBlocks) {
        super(level, x, y, z);
        this.motion = new Vec3d(xa, ya, za);
        this.waterBlocks = waterBlocks;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.particleAge % 2 == 0) {
            this.emit(CCParticles.GEYSER_BASE.with(this.waterBlocks, 1.5F), 2);
        }
        this.emit(CCParticles.GEYSER_PLUME.with(this.waterBlocks), this.waterBlocks + 2);
        if (this.particleAge % 10 == 0) {
            this.emit(CCParticles.GEYSER_POOF.with(this.waterBlocks, 2.0F), 20);
        }
    }

    private void emit(ParticleType type, int count) {
        for (int i = 0; i < count; i++) {
            C.addParticle(this.world, type, this.posX, this.posY, this.posZ, this.motion.x, this.motion.y, this.motion.z);
        }
    }
}
