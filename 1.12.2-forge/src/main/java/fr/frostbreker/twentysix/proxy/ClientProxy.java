package fr.frostbreker.twentysix.proxy;

import fr.frostbreker.twentysix.chaoscubed.entity.SulfurCube;
import fr.frostbreker.twentysix.client.BlockModels;
import fr.frostbreker.twentysix.client.ClientEvents;
import fr.frostbreker.twentysix.client.particle.ParticleSprites;
import fr.frostbreker.twentysix.client.renderer.CushionRenderer;
import fr.frostbreker.twentysix.client.renderer.FallingSpeleothemRenderer;
import fr.frostbreker.twentysix.client.renderer.FrostbiteRenderer;
import fr.frostbreker.twentysix.client.renderer.PoplarBoatRenderer;
import fr.frostbreker.twentysix.client.renderer.PoplarSignRenderer;
import fr.frostbreker.twentysix.client.renderer.SulfurCubeRenderer;
import fr.frostbreker.twentysix.common.block.FallingSpeleothemEntity;
import fr.frostbreker.twentysix.common.compat.ParticleType;
import fr.frostbreker.twentysix.common.entity.EntityDataUtil;
import fr.frostbreker.twentysix.common.sound.SoundRemapper;
import fr.frostbreker.twentysix.deepfreeze.entity.Frostbite;
import fr.frostbreker.twentysix.deepfreeze.entity.IceBall;
import fr.frostbreker.twentysix.deepfreeze.init.ModItems;
import fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylist;
import fr.frostbreker.twentysix.tinytakeover.AgeLock;
import fr.frostbreker.twentysix.tinytakeover.client.baby.BabyRenderer;
import fr.frostbreker.twentysix.wildernessbound.block.PoplarHangingSignBlock;
import fr.frostbreker.twentysix.wildernessbound.block.PoplarSignBlock;
import fr.frostbreker.twentysix.wildernessbound.entity.Cushion;
import fr.frostbreker.twentysix.wildernessbound.entity.PoplarBoat;
import fr.frostbreker.twentysix.wildernessbound.entity.PoplarChestBoat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy {
    private static final double PARTICLE_DISTANCE = 64.0D;

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(BlockModels.class);
        MinecraftForge.EVENT_BUS.register(ClientEvents.class);
        MinecraftForge.EVENT_BUS.register(BabyRenderer.class);
        RenderingRegistry.registerEntityRenderingHandler(IceBall.class,
                manager -> new RenderSnowball<>(manager, ModItems.ICE_BALL.get(), Minecraft.getMinecraft().getRenderItem()));
        RenderingRegistry.registerEntityRenderingHandler(Frostbite.class, FrostbiteRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(FallingSpeleothemEntity.class, FallingSpeleothemRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(SulfurCube.class, SulfurCubeRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(Cushion.class, CushionRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(PoplarChestBoat.class, manager -> new PoplarBoatRenderer(manager, true));
        RenderingRegistry.registerEntityRenderingHandler(PoplarBoat.class, manager -> new PoplarBoatRenderer(manager, false));
    }

    @Override
    public void init() {
        PoplarSignRenderer signs = new PoplarSignRenderer();
        bindSigns(PoplarSignBlock.SignTile.class, signs);
        bindSigns(PoplarHangingSignBlock.Tile.class, signs);
    }

    @SuppressWarnings("unchecked")
    private static <T extends TileEntitySign> void bindSigns(Class<T> type, TileEntitySpecialRenderer<TileEntitySign> renderer) {
        ClientRegistry.bindTileEntitySpecialRenderer(type, (TileEntitySpecialRenderer<T>) (TileEntitySpecialRenderer<?>) renderer);
    }

    @Override
    public void spawnParticle(ParticleType type, double x, double y, double z, double dx, double dy, double dz) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.world == null) {
            return;
        }
        if (type.vanilla != null) {
            minecraft.world.spawnParticle(type.vanilla, x, y, z, dx, dy, dz, type.intArgs());
            return;
        }
        Entity camera = minecraft.getRenderViewEntity();
        if (camera == null || camera.getDistanceSq(x, y, z) > PARTICLE_DISTANCE * PARTICLE_DISTANCE) {
            return;
        }
        Particle particle = ParticleSprites.create(type, minecraft.world, x, y, z, dx, dy, dz);
        if (particle != null) {
            minecraft.effectRenderer.addEffect(particle);
        }
    }

    @Override
    public void runOnClient(Runnable task) {
        Minecraft.getMinecraft().addScheduledTask(task);
    }

    @Override
    public void setEntityValue(int id, String key, int value) {
        if (key.equals(JukeboxPlaylist.NEXT_KEY)) {
            ClientEvents.setNextDisc(value - 1);
            return;
        }
        World level = Minecraft.getMinecraft().world;
        Entity entity = level == null ? null : level.getEntityByID(id);
        if (entity == null) {
            return;
        }
        if (key.equals(SoundRemapper.VARIANT_KEY)) {
            List<String> variants = SoundRemapper.variants(entity);
            if (variants != null && value < variants.size()) {
                EntityDataUtil.setString(entity, key, variants.get(value));
            }
        } else if (key.equals(AgeLock.KEY)) {
            EntityDataUtil.setBoolean(entity, key, value != 0);
        }
    }

    @Override
    public boolean isLocalPlayer(Entity entity) {
        return entity == Minecraft.getMinecraft().player;
    }
}
