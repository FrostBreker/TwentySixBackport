package fr.frostbreker.twentysix.deepfreeze.jukebox;

import fr.frostbreker.twentysix.common.compat.Compat;
import fr.frostbreker.twentysix.common.compat.J8;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.block.ChestBlock;
import net.minecraft.tileentity.TileEntityMerger;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.JukeboxTileEntity;
import net.minecraft.block.BlockState;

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

    public static boolean isInPlaylistMode(IWorldReader level, BlockPos pos) {
        if (!enabled()) {
            return false;
        }
        BlockPos above = pos.above();
        BlockState state = level.getBlockState(above);
        TileEntity blockEntity = level.getBlockEntity(above);
        return state.is(ModTags.Blocks.JUKEBOX_CONTAINERS) && blockEntity instanceof IInventory
                && (!(state.getBlock() instanceof ChestBlock) || ChestBlock.getBlockType(state) == TileEntityMerger.Type.SINGLE);
    }

    public static boolean isMusicDisc(ItemStack stack) {
        return stack.getItem() instanceof net.minecraft.item.MusicDiscItem && Compat.is(stack, net.minecraft.tags.ItemTags.MUSIC_DISCS);
    }

    /** Song lengths in seconds: the records do not know them here. */
    private static final java.util.Map<String, Integer> LENGTHS = J8.mapOf(
            "music_disc_13", 178, "music_disc_cat", 185, "music_disc_blocks", 345, "music_disc_chirp", 185, "music_disc_far", 174,
            "music_disc_mall", 197, "music_disc_mellohi", 96, "music_disc_stal", 150, "music_disc_strad", 188, "music_disc_ward", 251,
            "music_disc_11", 71, "music_disc_wait", 238, "music_disc_otherside", 195, "music_disc_pigstep", 149, "music_disc_5", 178,
            "music_disc_relic", 218, "music_disc_flurry", 154, "music_disc_bounce", 234);

    /** Song length in ticks, 3 minutes for the unknown discs of other mods. */
    public static int lengthInTicks(ItemStack stack) {
        net.minecraft.util.ResourceLocation id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem());
        return LENGTHS.getOrDefault(id == null ? "" : id.getPath(), 180) * 20;
    }

    public static OptionalInt findNextPlaylistPosition(IInventory container, int startPosition) {
        int size = container.getContainerSize();
        int start = net.minecraft.util.math.MathHelper.clamp(startPosition, -1, size);
        for (int j = 1; j <= size; j++) {
            int k = (start + j) % size;
            if (isMusicDisc(container.getItem(k))) {
                return OptionalInt.of(k);
            }
        }
        return OptionalInt.empty();
    }

    /** 26.4 tickWithRecord, server side: play on, or move to the next disc when the song is over. */
    public static void tickWithRecord(World level, BlockPos pos, BlockState state, JukeboxTileEntity jukebox) {
        if (((Access) jukebox).twentysix$isPlaying()) {
            ((Access) jukebox).twentysix$tickSong();
        } else if (!level.isClientSide && ((Access) jukebox).twentysix$shouldLoop()) {
            ((Access) jukebox).twentysix$tryToAdvancePlaylist(true);
        }
    }

    /** 26.4 tickWithoutRecord: an empty jukebox takes the first disc of the chest. */
    public static void tickWithoutRecord(World level, BlockPos pos, BlockState state, JukeboxTileEntity jukebox) {
        if (isInPlaylistMode(level, pos)) {
            ((Access) jukebox).twentysix$tryToAdvancePlaylist(false);
        }
    }

    /** Added to JukeboxTileEntity by JukeboxBlockEntityMixin. */
    public interface Access {
        boolean twentysix$isPlaying();

        void twentysix$tickSong();

        boolean twentysix$shouldLoop();

        void twentysix$tryToAdvancePlaylist(boolean replayCurrentSongOtherwise);

        net.minecraft.util.IIntArray twentysix$dataAccess();
    }
}
