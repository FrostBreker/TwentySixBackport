package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylist;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.JukeboxSongPlayer;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** 26.4: in playlist mode the note particles start 1 block higher (above the chest). */
@Mixin(JukeboxSongPlayer.class)
public abstract class JukeboxSongPlayerMixin {
    @Redirect(method = "spawnMusicParticles", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 twentysix$higherInPlaylist(Vec3 vec, double x, double y, double z, LevelAccessor level, BlockPos pos) {
        return vec.add(x, JukeboxPlaylist.isInPlaylistMode(level, pos) ? y + 1.0D : y, z);
    }
}
