package fr.frostbreker.twentysix.common.compat;

import net.minecraft.entity.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.SoundEvent;

/** Mobs that go into a bucket (interface of the same name since 1.17). */
public interface Bucketable {
    boolean fromBucket();

    void setFromBucket(boolean fromBucket);

    void saveToBucketTag(ItemStack bucket);

    void loadFromBucketTag(CompoundNBT tag);

    ItemStack getBucketItemStack();

    SoundEvent getPickupSound();

    static void saveDefaultDataToBucketTag(MobEntity mob, ItemStack bucket) {
        CompoundNBT tag = bucket.getOrCreateTag();
        if (mob.hasCustomName()) {
            bucket.setHoverName(mob.getCustomName());
        }
        if (mob.isNoAi()) {
            tag.putBoolean("NoAI", true);
        }
        if (mob.isSilent()) {
            tag.putBoolean("Silent", true);
        }
        if (mob.isNoGravity()) {
            tag.putBoolean("NoGravity", true);
        }
        if (mob.isInvulnerable()) {
            tag.putBoolean("Invulnerable", true);
        }
        tag.putFloat("Health", mob.getHealth());
    }

    static void loadDefaultDataFromBucketTag(MobEntity mob, CompoundNBT tag) {
        if (tag.contains("NoAI")) {
            mob.setNoAi(tag.getBoolean("NoAI"));
        }
        if (tag.contains("Silent")) {
            mob.setSilent(tag.getBoolean("Silent"));
        }
        if (tag.contains("NoGravity")) {
            mob.setNoGravity(tag.getBoolean("NoGravity"));
        }
        if (tag.contains("Invulnerable")) {
            mob.setInvulnerable(tag.getBoolean("Invulnerable"));
        }
        if (tag.contains("Health", 99)) {
            mob.setHealth(tag.getFloat("Health"));
        }
    }
}
