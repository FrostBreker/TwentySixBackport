package fr.frostbreker.twentysix.deepfreeze.entity;

import fr.frostbreker.twentysix.common.compat.Compat;
import fr.frostbreker.twentysix.deepfreeze.init.ModEntities;
import fr.frostbreker.twentysix.deepfreeze.init.ModItems;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import net.minecraft.particles.ItemParticleData;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.world.World;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;

/**
 * Ice ball (26.4): like a snowball, but deals ceil(speed × 1.3) damage and breaks with its own sound.
 * The 26.x ThrowableBallProjectile layer is merged into this class.
 */
public class IceBall extends ProjectileItemEntity {
    private static final float BASE_DAMAGE = 1.3F;

    public IceBall(EntityType<? extends IceBall> type, World level) {
        super(type, level);
    }

    public IceBall(World level, LivingEntity owner, ItemStack stack) {
        super(ModEntities.ICE_BALL.get(), owner, level);
        this.setItem(fr.frostbreker.twentysix.common.compat.Compat.copyWithCount(stack, 1));
    }

    public IceBall(World level, double x, double y, double z, ItemStack stack) {
        super(ModEntities.ICE_BALL.get(), x, y, z, level);
        this.setItem(fr.frostbreker.twentysix.common.compat.Compat.copyWithCount(stack, 1));
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.ICE_BALL.get();
    }

    protected int getDamage(EntityRayTraceResult hit) {
        float speed = (float) this.getDeltaMovement().length();
        return MathHelper.ceil(MathHelper.clamp(speed * BASE_DAMAGE, 0.0F, (float) Integer.MAX_VALUE));
    }

    private IParticleData getParticle() {
        ItemStack stack = this.getItem();
        return new ItemParticleData(ParticleTypes.ITEM, stack.isEmpty() ? new ItemStack(this.getDefaultItem()) : stack);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            IParticleData particle = this.getParticle();
            for (int i = 0; i < 8; i++) {
                this.level.addParticle(particle, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityRayTraceResult hit) {
        super.onHitEntity(hit);
        if (this.level instanceof ServerWorld serverLevel) {
            int damage = this.getDamage(hit);
            Entity target = hit.getEntity();
            DamageSource source = net.minecraft.util.DamageSource.thrown(this, this.getOwner());
            boolean hurt = target.hurt(source, damage);
            if (hurt && damage > 0 && target instanceof LivingEntity living) {
                if (this.getOwner() instanceof LivingEntity owner) {
                    this.doEnchantDamageEffects(owner, living);
                }
            }
        }
    }

    @Override
    protected void onHit(RayTraceResult hit) {
        super.onHit(hit);
        if (!this.level.isClientSide) {
            this.level.broadcastEntityEvent(this, (byte) 3);
            Vector3d pos = hit.getLocation();
            if (!this.isSilent()) {
                this.level.playSound(null, pos.x, pos.y, pos.z, ModSounds.ENTITY_ICE_BALL_BREAK.get(), SoundCategory.NEUTRAL,
                        0.5F, 0.4F / (this.level.getRandom().nextFloat() * 0.4F + 0.8F));
            }
            this.remove();
        }
    }

    /** The vanilla spawn packet of this version only knows the vanilla entity types. */
    @Override
    public net.minecraft.network.IPacket<?> getAddEntityPacket() {
        return net.minecraftforge.fml.network.NetworkHooks.getEntitySpawningPacket(this);
    }
}
