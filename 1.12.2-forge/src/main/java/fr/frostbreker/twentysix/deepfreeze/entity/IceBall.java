package fr.frostbreker.twentysix.deepfreeze.entity;

import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.deepfreeze.init.ModItems;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** A thrown ice ball: its damage grows with its speed. */
public class IceBall extends EntityThrowable {
    private static final float BASE_DAMAGE = 1.3F;

    public IceBall(World level) {
        super(level);
    }

    public IceBall(World level, EntityLivingBase owner) {
        super(level, owner);
    }

    public IceBall(World level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleStatusUpdate(byte id) {
        if (id == 3) {
            for (int i = 0; i < 8; i++) {
                this.world.spawnParticle(EnumParticleTypes.ITEM_CRACK, this.posX, this.posY, this.posZ, 0.0D, 0.0D, 0.0D,
                        Item.getIdFromItem(ModItems.ICE_BALL.get()), 0);
            }
        }
    }

    @Override
    protected void onImpact(RayTraceResult hit) {
        if (hit.entityHit != null) {
            int damage = MathHelper.ceil(MathHelper.clamp(C.getDeltaMovement(this).length() * BASE_DAMAGE, 0.0D, Integer.MAX_VALUE));
            boolean hurt = hit.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), damage);
            if (hurt && damage > 0 && hit.entityHit instanceof EntityLivingBase living && this.getThrower() != null) {
                this.applyEnchantments(this.getThrower(), living);
            }
        }
        if (!this.world.isRemote) {
            this.world.setEntityState(this, (byte) 3);
            this.world.playSound(null, hit.hitVec.x, hit.hitVec.y, hit.hitVec.z, ModSounds.ENTITY_ICE_BALL_BREAK.get(), SoundCategory.NEUTRAL,
                    0.5F, 0.4F / (this.rand.nextFloat() * 0.4F + 0.8F));
            this.setDead();
        }
    }
}
