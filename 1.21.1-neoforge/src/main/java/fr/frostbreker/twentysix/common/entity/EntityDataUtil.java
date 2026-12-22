package fr.frostbreker.twentysix.common.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/**
 * Values the mod keeps in the NeoForge persistent data of vanilla entities (saved with the entity).
 */
public final class EntityDataUtil {
    private EntityDataUtil() {
    }

    public static boolean getBoolean(Entity entity, String key) {
        return entity.getPersistentData().getBoolean(key);
    }

    public static void setBoolean(Entity entity, String key, boolean value) {
        CompoundTag data = entity.getPersistentData();
        if (value) {
            data.putBoolean(key, true);
        } else {
            data.remove(key);
        }
    }

    public static String getString(Entity entity, String key, String fallback) {
        CompoundTag data = entity.getPersistentData();
        return data.contains(key) ? data.getString(key) : fallback;
    }

    public static boolean has(Entity entity, String key) {
        return entity.getPersistentData().contains(key);
    }

    public static void setString(Entity entity, String key, String value) {
        entity.getPersistentData().putString(key, value);
    }
}
