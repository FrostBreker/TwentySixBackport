package fr.frostbreker.twentysix.deepfreeze.entity;

import fr.frostbreker.twentysix.deepfreeze.init.ModEntities;
import fr.frostbreker.twentysix.deepfreeze.init.ModItems;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Ice ball (26.4): like a snowball, but deals ceil(speed × 1.3) damage and breaks with its own sound.
 * The 26.x ThrowableBallProjectile layer is merged into this class.
 */
public class IceBall extends ThrowableItemProjectile {
    private static final float BASE_DAMAGE = 1.3F;

    public IceBall(EntityType<? extends IceBall> type, Level level) {
        super(type, level);
    }

    public IceBall(Level level, LivingEntity owner, ItemStack stack) {
        super(ModEntities.ICE_BALL.get(), owner, level);
        this.setItem(fr.frostbreker.twentysix.common.compat.Compat.copyWithCount(stack, 1));
    }

    public IceBall(Level level, double x, double y, double z, ItemStack stack) {
        super(ModEntities.ICE_BALL.get(), x, y, z, level);
        this.setItem(fr.frostbreker.twentysix.common.compat.Compat.copyWithCount(stack, 1));
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.ICE_BALL.get();
    }

    protected int getDamage(EntityHitResult hit) {
        float speed = (float) this.getDeltaMovement().length();
        return Mth.ceil(Mth.clamp(speed * BASE_DAMAGE, 0.0F, (float) Integer.MAX_VALUE));
    }

    private ParticleOptions getParticle() {
        ItemStack stack = this.getItem();
        return new ItemParticleOption(ParticleTypes.ITEM, stack.isEmpty() ? new ItemStack(this.getDefaultItem()) : stack);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            ParticleOptions particle = this.getParticle();
            for (int i = 0; i < 8; i++) {
                this.level.addParticle(particle, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (this.level instanceof ServerLevel serverLevel) {
            int damage = this.getDamage(hit);
            Entity target = hit.getEntity();
            DamageSource source = net.minecraft.world.damagesource.DamageSource.thrown(this, this.getOwner());
            boolean hurt = target.hurt(source, damage);
            if (hurt && damage > 0 && target instanceof LivingEntity living) {
                if (this.getOwner() instanceof LivingEntity owner) {
                    this.doEnchantDamageEffects(owner, living);
                }
            }
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!this.level.isClientSide) {
            this.level.broadcastEntityEvent(this, (byte) 3);
            Vec3 pos = hit.getLocation();
            if (!this.isSilent()) {
                this.level.playSound(null, pos.x, pos.y, pos.z, ModSounds.ENTITY_ICE_BALL_BREAK.get(), SoundSource.NEUTRAL,
                        0.5F, 0.4F / (this.level.getRandom().nextFloat() * 0.4F + 0.8F));
            }
            this.discard();
        }
    }
}
