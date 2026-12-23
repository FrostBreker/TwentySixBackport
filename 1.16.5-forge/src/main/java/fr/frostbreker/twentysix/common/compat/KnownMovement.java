package fr.frostbreker.twentysix.common.compat;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Map;
import java.util.WeakHashMap;

/** Movement of a player over the last tick (1.21.1 PlayerEntity.getKnownMovement): the server ignores the client's motion. */
public final class KnownMovement {
    private static final Map<PlayerEntity, Vector3d[]> SERVER = new WeakHashMap<>();

    private KnownMovement() {
    }

    public static Vector3d of(PlayerEntity player) {
        if (player.level.isClientSide) {
            return player.getDeltaMovement();
        }
        Vector3d[] data = SERVER.get(player);
        return data == null ? Vector3d.ZERO : data[1];
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START && !event.player.level.isClientSide) {
            Vector3d now = event.player.position();
            Vector3d[] data = SERVER.get(event.player);
            Vector3d moved = data == null ? Vector3d.ZERO : now.subtract(data[0]);
            SERVER.put(event.player, new Vector3d[]{now, moved.lengthSqr() > 100.0D ? Vector3d.ZERO : moved});
        }
    }
}
