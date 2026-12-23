package fr.frostbreker.twentysix.deepfreeze.jukebox;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.compat.J8;
import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import fr.frostbreker.twentysix.network.ModNetwork;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockJukebox;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;

/** A jukebox under a chest plays the discs of the chest one after the other. */
public final class JukeboxPlaylist {
    /** Sent to the players that look into the chest: the slot of the next disc. */
    public static final String NEXT_KEY = "twentysix:playing_next";
    private static final String POSITION = "twentysix:playlist_position";
    private static final String TICKS_LEFT = "twentysix:song_ticks_left";
    private static final String DISC = "twentysix:playlist_disc";
    private static final int INTERVAL = 10;
    /** Lengths in seconds. */
    private static final Map<String, Integer> LENGTHS = J8.mapOf(
            "record_13", 178, "record_cat", 185, "record_blocks", 345, "record_chirp", 185, "record_far", 174,
            "record_mall", 197, "record_mellohi", 96, "record_stal", 150, "record_strad", 188, "record_ward", 251,
            "record_11", 71, "record_wait", 238, "music_disc_otherside", 195, "music_disc_pigstep", 149, "music_disc_5", 178,
            "music_disc_relic", 218, "music_disc_flurry", 154, "music_disc_bounce", 234);

    private JukeboxPlaylist() {
    }

    public static boolean enabled() {
        return TwentySixConfig.get(TwentySixConfig.DF_ENABLE_JUKEBOX_PLAYLIST, true);
    }

    /** The container above the jukebox, when it makes a playlist: a chest that is not half of a double one. */
    public static @Nullable IInventory container(World level, BlockPos jukebox) {
        BlockPos above = jukebox.up();
        IBlockState state = level.getBlockState(above);
        if (!enabled() || !C.is(state, ModTags.Blocks.JUKEBOX_CONTAINERS) || !(level.getTileEntity(above) instanceof IInventory inventory)) {
            return null;
        }
        if (state.getBlock() instanceof BlockChest) {
            for (EnumFacing side : EnumFacing.HORIZONTALS) {
                if (level.getBlockState(above.offset(side)).getBlock() == state.getBlock()) {
                    return null;
                }
            }
        }
        return inventory;
    }

    public static boolean isMusicDisc(ItemStack stack) {
        return stack.getItem() instanceof ItemRecord;
    }

    public static int lengthInTicks(ItemStack stack) {
        ResourceLocation id = stack.getItem().getRegistryName();
        return LENGTHS.getOrDefault(id == null ? "" : id.getPath(), 180) * 20;
    }

    /** The next slot with a disc, after the last one played; -1 when there is none. */
    public static int findNextPlaylistPosition(IInventory container, int startPosition) {
        int size = container.getSizeInventory();
        int start = MathHelper.clamp(startPosition, -1, size);
        for (int j = 1; j <= size; j++) {
            int k = (start + j) % size;
            if (isMusicDisc(container.getStackInSlot(k))) {
                return k;
            }
        }
        return -1;
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        World level = event.world;
        if (event.phase != TickEvent.Phase.END || level.isRemote || level.getTotalWorldTime() % INTERVAL != 0 || !enabled()) {
            return;
        }
        List<BlockJukebox.TileEntityJukebox> jukeboxes = new ArrayList<>();
        for (TileEntity entity : level.loadedTileEntityList) {
            if (entity instanceof BlockJukebox.TileEntityJukebox jukebox && !entity.isInvalid() && level.isBlockLoaded(entity.getPos())) {
                jukeboxes.add(jukebox);
            }
        }
        jukeboxes.forEach(jukebox -> tick(level, jukebox));
    }

    /** Counts the song down, then changes the disc. */
    public static void tick(World level, BlockJukebox.TileEntityJukebox jukebox) {
        NBTTagCompound data = jukebox.getTileData();
        ItemStack record = jukebox.getRecord();
        IInventory container = container(level, jukebox.getPos());
        if (record.isEmpty()) {
            data.removeTag(DISC);
            if (container != null) {
                advance(level, jukebox, container, false);
            }
        } else {
            String disc = String.valueOf(record.getItem().getRegistryName());
            if (!data.getString(DISC).equals(disc)) {
                start(data, record);
            }
            int left = data.getInteger(TICKS_LEFT) - INTERVAL;
            data.setInteger(TICKS_LEFT, Math.max(left, 0));
            if (left <= 0 && container != null) {
                advance(level, jukebox, container, true);
            }
        }
        if (container != null) {
            sendNext(level, container, findNextPlaylistPosition(container, position(data)));
        }
    }

    private static int position(NBTTagCompound data) {
        return data.hasKey(POSITION) ? data.getInteger(POSITION) : -1;
    }

    private static void start(NBTTagCompound data, ItemStack record) {
        data.setString(DISC, String.valueOf(record.getItem().getRegistryName()));
        data.setInteger(TICKS_LEFT, lengthInTicks(record) + 20);
    }

    /** Swaps the disc with the next one of the container. */
    private static void advance(World level, BlockJukebox.TileEntityJukebox jukebox, IInventory container, boolean replay) {
        NBTTagCompound data = jukebox.getTileData();
        int next = findNextPlaylistPosition(container, position(data));
        if (next >= 0) {
            data.setInteger(POSITION, next);
            ItemStack disc = container.getStackInSlot(next);
            container.setInventorySlotContents(next, jukebox.getRecord());
            play(level, jukebox, disc);
        } else {
            data.removeTag(POSITION);
            if (replay) {
                play(level, jukebox, jukebox.getRecord());
            }
        }
    }

    private static void play(World level, BlockJukebox.TileEntityJukebox jukebox, ItemStack disc) {
        BlockPos pos = jukebox.getPos();
        ((BlockJukebox) Blocks.JUKEBOX).insertRecord(level, pos, level.getBlockState(pos), disc);
        level.playEvent(null, 1010, pos, Item.getIdFromItem(disc.getItem()));
        start(jukebox.getTileData(), disc);
        jukebox.markDirty();
    }

    private static void sendNext(World level, IInventory container, int slot) {
        for (EntityPlayer player : level.playerEntities) {
            if (player instanceof EntityPlayerMP viewer && viewer.openContainer instanceof ContainerChest chest
                    && chest.getLowerChestInventory() == container) {
                ModNetwork.sendValue(viewer, NEXT_KEY, slot + 1, viewer);
            }
        }
    }

    /** The disc comes out above the chest. */
    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        World level = event.getWorld();
        BlockPos pos = event.getPos();
        EntityPlayer player = event.getEntityPlayer();
        if (event.getUseBlock() == Event.Result.DENY || player.isSneaking() && !event.getItemStack().isEmpty()
                || !(level.getTileEntity(pos) instanceof BlockJukebox.TileEntityJukebox jukebox)
                || !level.getBlockState(pos).getValue(BlockJukebox.HAS_RECORD) || container(level, pos) == null) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(EnumActionResult.SUCCESS);
        if (!level.isRemote) {
            eject(level, pos, jukebox);
        }
    }

    public static void eject(World level, BlockPos pos, BlockJukebox.TileEntityJukebox jukebox) {
        ItemStack disc = jukebox.getRecord().copy();
        level.playEvent(1010, pos, 0);
        level.playRecord(pos, null);
        jukebox.setRecord(ItemStack.EMPTY);
        level.setBlockState(pos, level.getBlockState(pos).withProperty(BlockJukebox.HAS_RECORD, false), 2);
        if (!disc.isEmpty()) {
            EntityItem item = new EntityItem(level, pos.getX() + 0.5D, pos.getY() + 2.2D, pos.getZ() + 0.5D, disc);
            item.setDefaultPickupDelay();
            level.spawnEntity(item);
        }
    }
}
