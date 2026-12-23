package fr.frostbreker.twentysix.common.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Map;
import java.util.WeakHashMap;

/** Movement of a player over the last tick (1.21.1 Player.getKnownMovement): the server ignores the client's motion. */
public final class KnownMovement {
    private static final Map<Player, Vec3[]> SERVER = new WeakHashMap<>();

    private KnownMovement() {
    }

    public static Vec3 of(Player player) {
        if (player.level().isClientSide) {
            return player.getDeltaMovement();
        }
        Vec3[] data = SERVER.get(player);
        return data == null ? Vec3.ZERO : data[1];
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START && !event.player.level().isClientSide) {
            Vec3 now = event.player.position();
            Vec3[] data = SERVER.get(event.player);
            Vec3 moved = data == null ? Vec3.ZERO : now.subtract(data[0]);
            SERVER.put(event.player, new Vec3[]{now, moved.lengthSqr() > 100.0D ? Vec3.ZERO : moved});
        }
    }
}
