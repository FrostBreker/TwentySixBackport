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

    /** Song lengths in seconds: the records do not know them here. */
    private static final java.util.Map<String, Integer> LENGTHS = java.util.Map.ofEntries(
            java.util.Map.entry("music_disc_13", 178), java.util.Map.entry("music_disc_cat", 185), java.util.Map.entry("music_disc_blocks", 345),
            java.util.Map.entry("music_disc_chirp", 185), java.util.Map.entry("music_disc_far", 174), java.util.Map.entry("music_disc_mall", 197),
            java.util.Map.entry("music_disc_mellohi", 96), java.util.Map.entry("music_disc_stal", 150), java.util.Map.entry("music_disc_strad", 188),
            java.util.Map.entry("music_disc_ward", 251), java.util.Map.entry("music_disc_11", 71), java.util.Map.entry("music_disc_wait", 238),
            java.util.Map.entry("music_disc_otherside", 195), java.util.Map.entry("music_disc_pigstep", 149), java.util.Map.entry("music_disc_5", 178),
            java.util.Map.entry("music_disc_relic", 218), java.util.Map.entry("music_disc_flurry", 154), java.util.Map.entry("music_disc_bounce", 234));

    /** Song length in ticks, 3 minutes for the unknown discs of other mods. */
    public static int lengthInTicks(ItemStack stack) {
        net.minecraft.resources.ResourceLocation id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem());
        return LENGTHS.getOrDefault(id == null ? "" : id.getPath(), 180) * 20;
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
            ((Access) jukebox).twentysix$tickSong();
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

        void twentysix$tickSong();

        boolean twentysix$shouldLoop();

        void twentysix$tryToAdvancePlaylist(boolean replayCurrentSongOtherwise);

        net.minecraft.world.inventory.ContainerData twentysix$dataAccess();
    }
}
