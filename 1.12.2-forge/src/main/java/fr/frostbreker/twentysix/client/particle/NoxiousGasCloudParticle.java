package fr.frostbreker.twentysix.client.particle;

import fr.frostbreker.twentysix.chaoscubed.block.PotentSulfurBlockEntity;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import fr.frostbreker.twentysix.common.compat.C;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class NoxiousGasCloudParticle extends MetaParticle {
    public NoxiousGasCloudParticle(World level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.particleAge % 2 == 0) {
            BlockPos source = new BlockPos(this.posX, this.posY, this.posZ);
            Vec3d direction = new Vec3d(this.rand.nextFloat() - 0.5F, 0.0, this.rand.nextFloat() - 0.5F).normalize();
            Vec3d pos = C.atCenterOf(source).add(direction.scale(this.rand.nextFloat() * 3.0F)).subtract(0.0, 0.25, 0.0);
            if (PotentSulfurBlockEntity.canBeReachedByNoxiousGas(this.world, source, pos)) {
                C.addAlwaysVisibleParticle(this.world, CCParticles.NOXIOUS_GAS, pos.x, pos.y, pos.z, 0.0, 0.0, 0.0);
            }
        }
    }
}
