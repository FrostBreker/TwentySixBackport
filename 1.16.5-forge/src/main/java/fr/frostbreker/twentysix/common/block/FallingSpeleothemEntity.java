package fr.frostbreker.twentysix.common.block;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.FallingBlockEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IItemProvider;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/**
 * A stalactite block on its way down: the vanilla falling block with the damage and the landing sound of the later
 * versions. Clients see a plain falling block.
 */
public class FallingSpeleothemEntity extends FallingBlockEntity {
    public static final DamageSource FALLING_STALACTITE = new DamageSource("fallingStalactite");
    private final SoundEvent landingSound;
    private float damagePerBlock;
    private int maxDamage;

    public FallingSpeleothemEntity(World level, BlockPos pos, BlockState state, SoundEvent landingSound) {
        super(level, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, state);
        this.landingSound = landingSound;
    }

    public void setDamage(float perBlock, int max) {
        this.damagePerBlock = perBlock;
        this.maxDamage = max;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier) {
        int blocks = MathHelper.ceil(distance - 1.0F);
        if (this.damagePerBlock > 0.0F && blocks > 0) {
            float damage = Math.min(MathHelper.floor(blocks * this.damagePerBlock), this.maxDamage);
            for (Entity entity : this.level.getEntities(this, this.getBoundingBox())) {
                entity.hurt(FALLING_STALACTITE, damage);
            }
        }
        return false;
    }

    /** The block never fits where it lands: vanilla drops it, which is when it breaks. */
    @Override
    public ItemEntity spawnAtLocation(IItemProvider item) {
        if (!this.isSilent()) {
            this.level.playSound(null, this.blockPosition(), this.landingSound, SoundCategory.BLOCKS, 2.0F,
                    this.level.getRandom().nextFloat() * 0.1F + 0.9F);
        }
        return super.spawnAtLocation(item);
    }
}
