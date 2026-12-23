package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylist;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.OptionalInt;

/**
 * 26.4 playlist mode in the jukebox block entity (06 §1.1): playlist position (NBT playlist_position), next disc
 * when a song ends, no block_change game event for automatic changes, ejection above the chest.
 */
@Mixin(JukeboxBlockEntity.class)
public abstract class JukeboxBlockEntityMixin extends BlockEntity implements JukeboxPlaylist.Access {


    @Unique
    private OptionalInt twentysix$playlistPosition = OptionalInt.empty();

    @Unique
    private final ContainerData twentysix$dataAccess = new ContainerData() {
        @Override
        public int get(int id) {
            return id == 0 ? JukeboxBlockEntityMixin.this.twentysix$playlistPosition.orElse(-1) : 0;
        }

        @Override
        public void set(int id, int value) {
            if (id == 0) {
                JukeboxBlockEntityMixin.this.twentysix$playlistPosition = OptionalInt.of(value);
            }
        }

        @Override
        public int getCount() {
            return 1;
        }
    };

    protected JukeboxBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Shadow
    public abstract void setItem(int slot, ItemStack stack);

    @Shadow
    public abstract ItemStack getItem(int slot);

    @Override
    public ContainerData twentysix$dataAccess() {
        return this.twentysix$dataAccess;
    }

    @Override
    public boolean twentysix$shouldLoop() {
        return this.level != null && JukeboxPlaylist.isMusicDisc(this.getItem(0)) && JukeboxPlaylist.isInPlaylistMode(this.level, this.worldPosition);
    }

    @Override
    public void twentysix$tryToAdvancePlaylist(boolean replayCurrentSongOtherwise) {
        if (this.level.getBlockEntity(this.worldPosition.above()) instanceof Container container) {
            this.twentysix$playlistPosition = JukeboxPlaylist.findNextPlaylistPosition(container, this.twentysix$playlistPosition.orElse(-1));
            if (this.twentysix$playlistPosition.isPresent()) {
                int position = this.twentysix$playlistPosition.getAsInt();
                ItemStack next = container.getItem(position);
                container.setItem(position, this.getItem(0));
                this.setItem(0, next);
            } else if (replayCurrentSongOtherwise) {
                this.setItem(0, this.getItem(0));
            }
        }
    }

    @Redirect(method = "setHasRecordBlockState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;gameEvent(Lnet/minecraft/world/level/gameevent/GameEvent;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V"))
    private void twentysix$quietPlaylistChange(Level level, GameEvent event, BlockPos pos, GameEvent.Context context, @org.jetbrains.annotations.Nullable net.minecraft.world.entity.Entity entity,
                                              boolean wasInserted) {
        if (!wasInserted || !JukeboxPlaylist.isInPlaylistMode(level, pos)) {
            level.gameEvent(event, pos, context);
        }
    }

    @Redirect(method = "popOutRecord", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/phys/Vec3;offsetRandom(Lnet/minecraft/util/RandomSource;F)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 twentysix$popAboveChest(Vec3 vec, RandomSource random, float amount) {
        if (JukeboxPlaylist.isInPlaylistMode(this.level, this.worldPosition)) {
            return Vec3.atBottomCenterOf(this.worldPosition).add(0.0D, 2.2F, 0.0D);
        }
        return vec.offsetRandom(random, amount);
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void twentysix$loadPlaylist(CompoundTag tag, CallbackInfo ci) {
        this.twentysix$playlistPosition = tag.contains(JukeboxPlaylist.PLAYLIST_POSITION, 3)
                ? OptionalInt.of(tag.getInt(JukeboxPlaylist.PLAYLIST_POSITION)) : OptionalInt.empty();
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void twentysix$savePlaylist(CompoundTag tag, CallbackInfo ci) {
        if (this.twentysix$playlistPosition.isPresent()) {
            tag.putInt(JukeboxPlaylist.PLAYLIST_POSITION, this.twentysix$playlistPosition.getAsInt());
        }
    }

    /** 26.4: in playlist mode the note particles start 1 block higher (above the chest). */
    @Redirect(method = "spawnMusicParticles", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 twentysix$higherInPlaylist(Vec3 vec, double x, double y, double z, Level level, BlockPos pos) {
        return vec.add(x, JukeboxPlaylist.isInPlaylistMode(level, pos) ? y + 1.0D : y, z);
    }
}
