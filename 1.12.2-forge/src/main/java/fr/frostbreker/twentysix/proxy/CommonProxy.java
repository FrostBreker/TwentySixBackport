package fr.frostbreker.twentysix.proxy;

import fr.frostbreker.twentysix.common.compat.ParticleType;

public class CommonProxy {
    public void preInit() {
    }

    public void init() {
    }

    public void spawnParticle(ParticleType type, double x, double y, double z, double dx, double dy, double dz) {
    }

    /** Runs on the client thread. */
    public void runOnClient(Runnable task) {
    }

    public void setEntityValue(int entity, String key, int value) {
    }

    /** Whether the entity is the player of this client. */
    public boolean isLocalPlayer(net.minecraft.entity.Entity entity) {
        return false;
    }
}
