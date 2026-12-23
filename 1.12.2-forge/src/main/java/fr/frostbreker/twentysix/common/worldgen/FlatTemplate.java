package fr.frostbreker.twentysix.common.worldgen;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.twentysix.chaoscubed.block.PotentSulfurBlock;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.compat.Flat;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntityLockableLoot;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;

/** A structure file of the later versions: blocks by name, placed with their nearest equivalent. */
public final class FlatTemplate {
    private static final Map<ResourceLocation, FlatTemplate> CACHE = new HashMap<>();

    @Desugar
    public record Info(BlockPos pos, @Nullable IBlockState state, @Nullable NBTTagCompound nbt) {
    }

    /** A connection to another piece: it points to the direction of {@code front}. */
    @Desugar
    public record Jigsaw(BlockPos pos, EnumFacing front, String name, String target, String pool) {
    }

    private final BlockPos size;
    private final List<Info> blocks = new ArrayList<>();
    private final List<Jigsaw> jigsaws = new ArrayList<>();
    private final List<NBTTagCompound> entities = new ArrayList<>();

    private FlatTemplate(NBTTagCompound tag) {
        this.size = pos(tag.getTagList("size", 3));
        NBTTagList palette = tag.getTagList("palette", 10);
        for (NBTBase entry : tag.getTagList("blocks", 10)) {
            NBTTagCompound block = (NBTTagCompound) entry;
            NBTTagCompound state = palette.getCompoundTagAt(block.getInteger("state"));
            BlockPos pos = pos(block.getTagList("pos", 3));
            NBTTagCompound nbt = block.hasKey("nbt") ? block.getCompoundTag("nbt") : null;
            Map<String, String> properties = new HashMap<>();
            NBTTagCompound values = state.getCompoundTag("Properties");
            for (String key : values.getKeySet()) {
                properties.put(key, values.getString(key));
            }
            if (state.getString("Name").equals("minecraft:jigsaw") && nbt != null) {
                EnumFacing front = EnumFacing.byName(properties.get("orientation").split("_")[0]);
                this.jigsaws.add(new Jigsaw(pos, front, nbt.getString("name"), nbt.getString("target"), nbt.getString("pool")));
                this.blocks.add(new Info(pos, Flat.state(nbt.getString("final_state").split("\\[")[0], new HashMap<>()), null));
            } else {
                this.blocks.add(new Info(pos, Flat.state(state.getString("Name"), properties), nbt));
            }
        }
        for (NBTBase entity : tag.getTagList("entities", 10)) {
            this.entities.add((NBTTagCompound) entity);
        }
    }

    public static FlatTemplate get(ResourceLocation id) {
        return CACHE.computeIfAbsent(id, key -> {
            String path = "/data/" + key.getNamespace() + "/structures/" + key.getPath() + ".nbt";
            try (InputStream in = FlatTemplate.class.getResourceAsStream(path)) {
                if (in == null) {
                    throw new IllegalStateException("Missing structure " + path);
                }
                return new FlatTemplate(CompressedStreamTools.readCompressed(in));
            } catch (IOException e) {
                throw new IllegalStateException("Cannot read " + path, e);
            }
        });
    }

    private static BlockPos pos(NBTTagList list) {
        return new BlockPos(list.getIntAt(0), list.getIntAt(1), list.getIntAt(2));
    }

    public BlockPos size() {
        return this.size;
    }

    public List<Jigsaw> jigsaws() {
        return this.jigsaws;
    }

    /** A position of the template after the rotation around its first corner. */
    public static BlockPos rotate(BlockPos pos, Rotation rotation) {
        return switch (rotation) {
            case CLOCKWISE_90 -> new BlockPos(-pos.getZ(), pos.getY(), pos.getX());
            case CLOCKWISE_180 -> new BlockPos(-pos.getX(), pos.getY(), -pos.getZ());
            case COUNTERCLOCKWISE_90 -> new BlockPos(pos.getZ(), pos.getY(), -pos.getX());
            default -> pos;
        };
    }

    public StructureBoundingBox bounds(BlockPos origin, Rotation rotation) {
        BlockPos end = origin.add(rotate(this.size.add(-1, -1, -1), rotation));
        return StructureBoundingBox.createProper(origin.getX(), origin.getY(), origin.getZ(), end.getX(), end.getY(), end.getZ());
    }

    /** @param air false: the air of the template leaves the blocks of the world */
    public void place(World level, BlockPos origin, Rotation rotation, Random random, boolean air) {
        List<BlockPos> updates = new ArrayList<>();
        for (Info info : this.blocks) {
            if (info.state == null || !air && C.isAir(info.state)) {
                continue;
            }
            BlockPos pos = origin.add(rotate(info.pos, rotation));
            IBlockState state = info.state.withRotation(rotation);
            level.setBlockState(pos, state, 2 | 16);
            if (state.getBlock() instanceof PotentSulfurBlock) {
                updates.add(pos);
            }
            if (info.nbt != null && info.nbt.hasKey("LootTable") && level.getTileEntity(pos) instanceof TileEntityLockableLoot container) {
                container.setLootTable(new ResourceLocation(info.nbt.getString("LootTable")), random.nextLong());
            }
        }
        for (BlockPos pos : updates) {
            level.neighborChanged(pos, level.getBlockState(pos).getBlock(), pos);
        }
        for (NBTTagCompound entity : this.entities) {
            NBTTagCompound nbt = entity.getCompoundTag("nbt").copy();
            NBTTagList at = entity.getTagList("pos", 6);
            double x = at.getDoubleAt(0);
            double z = at.getDoubleAt(2);
            Vec3d turned = switch (rotation) {
                case CLOCKWISE_90 -> new Vec3d(1.0D - z, at.getDoubleAt(1), x);
                case CLOCKWISE_180 -> new Vec3d(1.0D - x, at.getDoubleAt(1), 1.0D - z);
                case COUNTERCLOCKWISE_90 -> new Vec3d(z, at.getDoubleAt(1), 1.0D - x);
                default -> new Vec3d(x, at.getDoubleAt(1), z);
            };
            nbt.removeTag("UUID");
            nbt.removeTag("Pos");
            Entity created = EntityList.createEntityFromNBT(nbt, level);
            if (created != null) {
                created.setLocationAndAngles(origin.getX() + turned.x, origin.getY() + turned.y, origin.getZ() + turned.z,
                        created.getRotatedYaw(rotation), created.rotationPitch);
                level.spawnEntity(created);
            }
        }
    }
}
