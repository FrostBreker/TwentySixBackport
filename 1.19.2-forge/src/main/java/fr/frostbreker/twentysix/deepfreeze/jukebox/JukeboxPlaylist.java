package fr.frostbreker.twentysix.deepfreeze.jukebox;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.OptionalInt;

/**
 * 26.4 jukebox playlist mode (06 §1.1): a jukebox under a single chest of #jukebox_containers plays the discs of the
 * chest in a loop. The jukebox state is not changed (no playlist_mode property): the mode is read on each use.
 */
public final class JukeboxPlaylist {
    public static final String PLAYLIST_POSITION = "playlist_position";

    private JukeboxPlaylist() {
    }

    public static boolean enabled() {
        return TwentySixConfig.get(TwentySixConfig.DF_ENABLE_JUKEBOX_PLAYLIST, true);
    }

    public static boolean isInPlaylistMode(LevelReader level, BlockPos pos) {
        if (!enabled()) {
            return false;
        }
        BlockPos above = pos.above();
        BlockState state = level.getBlockState(above);
        BlockEntity blockEntity = level.getBlockEntity(above);
        return state.is(ModTags.Blocks.JUKEBOX_CONTAINERS) && blockEntity instanceof Container
                && (!(state.getBlock() instanceof ChestBlock) || ChestBlock.getBlockType(state) == DoubleBlockCombiner.BlockType.SINGLE);
    }

    public static boolean isMusicDisc(ItemStack stack) {
        return stack.getItem() instanceof net.minecraft.world.item.RecordItem && stack.is(net.minecraft.tags.ItemTags.MUSIC_DISCS);
    }

    public static OptionalInt findNextPlaylistPosition(Container container, int startPosition) {
        int size = container.getContainerSize();
        int start = net.minecraft.util.Mth.clamp(startPosition, -1, size);
        for (int j = 1; j <= size; j++) {
            int k = (start + j) % size;
            if (isMusicDisc(container.getItem(k))) {
                return OptionalInt.of(k);
            }
        }
        return OptionalInt.empty();
    }

    /** 26.4 tickWithRecord, server side: play on, or move to the next disc when the song is over. */
    public static void tickWithRecord(Level level, BlockPos pos, BlockState state, JukeboxBlockEntity jukebox) {
        if (((Access) jukebox).twentysix$isPlaying()) {
            JukeboxBlockEntity.playRecordTick(level, pos, state, jukebox);
        } else if (!level.isClientSide && ((Access) jukebox).twentysix$shouldLoop()) {
            ((Access) jukebox).twentysix$tryToAdvancePlaylist(true);
        }
    }

    /** 26.4 tickWithoutRecord: an empty jukebox takes the first disc of the chest. */
    public static void tickWithoutRecord(Level level, BlockPos pos, BlockState state, JukeboxBlockEntity jukebox) {
        if (isInPlaylistMode(level, pos)) {
            ((Access) jukebox).twentysix$tryToAdvancePlaylist(false);
        }
    }

    /** Added to JukeboxBlockEntity by JukeboxBlockEntityMixin. */
    public interface Access {
        boolean twentysix$isPlaying();

        boolean twentysix$shouldLoop();

        void twentysix$tryToAdvancePlaylist(boolean replayCurrentSongOtherwise);

        net.minecraft.world.inventory.ContainerData twentysix$dataAccess();
    }
}
