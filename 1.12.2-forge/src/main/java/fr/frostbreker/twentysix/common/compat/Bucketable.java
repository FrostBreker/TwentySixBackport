package fr.frostbreker.twentysix.common.compat;

import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.SoundEvent;

/** A mob that fits into a bucket. */
public interface Bucketable {
    boolean fromBucket();

    void setFromBucket(boolean fromBucket);

    void saveToBucketTag(ItemStack bucket);

    void loadFromBucketTag(NBTTagCompound tag);

    ItemStack getBucketItemStack();

    SoundEvent getPickupSound();

    static void saveDefaultDataToBucketTag(EntityLiving mob, ItemStack bucket) {
        NBTTagCompound tag = C.getTagCompoundSafe(bucket);
        if (mob.hasCustomName()) {
            bucket.setStackDisplayName(mob.getCustomNameTag());
            tag = C.getTagCompoundSafe(bucket);
        }
        if (mob.isAIDisabled()) {
            tag.setBoolean("NoAI", true);
        }
        if (mob.isSilent()) {
            tag.setBoolean("Silent", true);
        }
        if (mob.hasNoGravity()) {
            tag.setBoolean("NoGravity", true);
        }
        if (mob.isGlowing()) {
            tag.setBoolean("Glowing", true);
        }
        if (mob.getIsInvulnerable()) {
            tag.setBoolean("Invulnerable", true);
        }
        tag.setFloat("Health", mob.getHealth());
    }

    static void loadDefaultDataFromBucketTag(EntityLiving mob, NBTTagCompound tag) {
        if (tag.hasKey("NoAI")) {
            mob.setNoAI(tag.getBoolean("NoAI"));
        }
        if (tag.hasKey("Silent")) {
            mob.setSilent(tag.getBoolean("Silent"));
        }
        if (tag.hasKey("NoGravity")) {
            mob.setNoGravity(tag.getBoolean("NoGravity"));
        }
        if (tag.hasKey("Glowing")) {
            mob.setGlowing(tag.getBoolean("Glowing"));
        }
        if (tag.hasKey("Invulnerable")) {
            mob.setEntityInvulnerable(tag.getBoolean("Invulnerable"));
        }
        if (tag.hasKey("Health", 99)) {
            mob.setHealth(tag.getFloat("Health"));
        }
    }
}
