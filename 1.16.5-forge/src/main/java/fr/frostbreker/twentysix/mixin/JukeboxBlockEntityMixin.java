package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylist;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.CompoundNBT;
import java.util.Random;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.IIntArray;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.tileentity.JukeboxTileEntity;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.vector.Vector3d;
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
@Mixin(JukeboxTileEntity.class)
public abstract class JukeboxBlockEntityMixin extends TileEntity implements JukeboxPlaylist.Access, net.minecraft.tileentity.ITickableTileEntity {


    @Unique
    private OptionalInt twentysix$playlistPosition = OptionalInt.empty();

    @Unique
    private final IIntArray twentysix$dataAccess = new IIntArray() {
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

    protected JukeboxBlockEntityMixin(TileEntityType<?> type) {
        super(type);
    }

    /** Ticks left before the end of the song (with the second of silence of 1.19), 0 when nothing plays. */
    @Unique
    private int twentysix$ticksLeft;

    @Shadow
    public abstract void setRecord(ItemStack stack);

    @Shadow
    public abstract ItemStack getRecord();

    /** The jukebox does not tick in this version. */
    @Override
    public void tick() {
        BlockState state = this.getBlockState();
        if (this.level.isClientSide || !JukeboxPlaylist.enabled() || !(state.getBlock() instanceof net.minecraft.block.JukeboxBlock)) {
            return;
        }
        JukeboxTileEntity jukebox = (JukeboxTileEntity) (Object) this;
        if (state.getValue(net.minecraft.block.JukeboxBlock.HAS_RECORD)) {
            JukeboxPlaylist.tickWithRecord(this.level, this.worldPosition, state, jukebox);
        } else {
            JukeboxPlaylist.tickWithoutRecord(this.level, this.worldPosition, state, jukebox);
        }
    }

    @Override
    public boolean twentysix$isPlaying() {
        return this.twentysix$ticksLeft > 0;
    }

    @Override
    public void twentysix$tickSong() {
        if (this.twentysix$ticksLeft > 0) {
            this.twentysix$ticksLeft--;
        }
    }

    @Inject(method = "setRecord", at = @At("TAIL"))
    private void twentysix$startSong(ItemStack stack, CallbackInfo ci) {
        this.twentysix$ticksLeft = stack.isEmpty() ? 0 : JukeboxPlaylist.lengthInTicks(stack) + 20;
    }

    /** Next disc: record, block state and sound, without the block_change game event (playlist changes are quiet). */
    @Unique
    private void twentysix$play(ItemStack disc) {
        this.setRecord(disc);
        this.level.setBlock(this.worldPosition, this.getBlockState().setValue(net.minecraft.block.JukeboxBlock.HAS_RECORD, true), 2);
        this.level.levelEvent(null, 1010, this.worldPosition, net.minecraft.item.Item.getId(disc.getItem()));
    }

    @Override
    public IIntArray twentysix$dataAccess() {
        return this.twentysix$dataAccess;
    }

    @Override
    public boolean twentysix$shouldLoop() {
        return this.level != null && JukeboxPlaylist.isMusicDisc(this.getRecord()) && JukeboxPlaylist.isInPlaylistMode(this.level, this.worldPosition);
    }

    @Override
    public void twentysix$tryToAdvancePlaylist(boolean replayCurrentSongOtherwise) {
        if (this.level.getBlockEntity(this.worldPosition.above()) instanceof IInventory container) {
            this.twentysix$playlistPosition = JukeboxPlaylist.findNextPlaylistPosition(container, this.twentysix$playlistPosition.orElse(-1));
            if (this.twentysix$playlistPosition.isPresent()) {
                int position = this.twentysix$playlistPosition.getAsInt();
                ItemStack next = container.getItem(position);
                container.setItem(position, this.getRecord());
                this.twentysix$play(next);
            } else if (replayCurrentSongOtherwise) {
                this.twentysix$play(this.getRecord());
            }
        }
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void twentysix$loadPlaylist(BlockState state, CompoundNBT tag, CallbackInfo ci) {
        if (tag.contains("twentysix:song_ticks_left", 3)) {
            this.twentysix$ticksLeft = tag.getInt("twentysix:song_ticks_left");
        }
        this.twentysix$playlistPosition = tag.contains(JukeboxPlaylist.PLAYLIST_POSITION, 3)
                ? OptionalInt.of(tag.getInt(JukeboxPlaylist.PLAYLIST_POSITION)) : OptionalInt.empty();
    }

    @Inject(method = "save", at = @At("TAIL"))
    private void twentysix$savePlaylist(CompoundNBT tag, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<CompoundNBT> cir) {
        tag.putInt("twentysix:song_ticks_left", this.twentysix$ticksLeft);
        if (this.twentysix$playlistPosition.isPresent()) {
            tag.putInt(JukeboxPlaylist.PLAYLIST_POSITION, this.twentysix$playlistPosition.getAsInt());
        }
    }
}
