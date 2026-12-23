package fr.frostbreker.twentysix.tinytakeover.client.baby;

import net.minecraft.client.Minecraft;
import java.lang.reflect.Method;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombieVillager;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/** Draws the babies with their 26.x model and texture, in place of the vanilla renderer. */
@SideOnly(Side.CLIENT)
public final class BabyRenderer extends RenderLiving<EntityLiving> {
    private static final Method ADULT_TEXTURE = ReflectionHelper.findMethod(Render.class, "getEntityTexture", "func_110775_a", Entity.class);
    private static BabyRenderer instance;
    private ResourceLocation texture;

    private BabyRenderer(RenderManager manager) {
        super(manager, new ModelZombie(), 0.5F);
        this.addLayer(new LayerHeldItem(this) {
            @Override
            public void doRenderLayer(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks, float age, float yaw,
                                      float pitch, float scale) {
                if (BabyRenderer.this.mainModel instanceof ModelBiped) {
                    super.doRenderLayer(entity, limbSwing, limbSwingAmount, partialTicks, age, yaw, pitch, scale);
                }
            }

            @Override
            protected void translateToHand(EnumHandSide side) {
                super.translateToHand(side);
                GlStateManager.scale(0.5F, 0.5F, 0.5F);
            }
        });
    }

    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Pre<EntityLivingBase> event) {
        if (!(event.getEntity() instanceof EntityLiving entity) || (Object) event.getRenderer() instanceof BabyRenderer) {
            return;
        }
        ModelBase model = BabyModels.model(entity);
        ResourceLocation texture = model == null ? null : BabyModels.texture(entity, adultTexture(event.getRenderer(), entity));
        if (texture == null) {
            return;
        }
        event.setCanceled(true);
        if (instance == null) {
            instance = new BabyRenderer(Minecraft.getMinecraft().getRenderManager());
        }
        instance.mainModel = model;
        instance.texture = texture;
        float yaw = entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * event.getPartialRenderTick();
        instance.doRender(entity, event.getX(), event.getY(), event.getZ(), yaw, event.getPartialRenderTick());
    }

    private static @Nullable ResourceLocation adultTexture(RenderLivingBase<?> renderer, EntityLiving entity) {
        try {
            return entity instanceof EntityHorse ? null : (ResourceLocation) ADULT_TEXTURE.invoke(renderer, entity);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityLiving entity) {
        return this.texture;
    }

    /** The chicken model takes the angle of the wings as the age. */
    @Override
    protected float handleRotationFloat(EntityLiving entity, float partialTicks) {
        if (entity instanceof EntityChicken chicken) {
            float flap = chicken.oFlap + (chicken.wingRotation - chicken.oFlap) * partialTicks;
            float speed = chicken.oFlapSpeed + (chicken.destPos - chicken.oFlapSpeed) * partialTicks;
            return (MathHelper.sin(flap) + 1.0F) * speed;
        }
        return super.handleRotationFloat(entity, partialTicks);
    }

    @Override
    protected void renderLayers(EntityLiving entity, float limbSwing, float limbSwingAmount, float partialTicks, float age, float yaw, float pitch,
                                float scale) {
        super.renderLayers(entity, limbSwing, limbSwingAmount, partialTicks, age, yaw, pitch, scale);
        if (entity.isInvisible()) {
            return;
        }
        ModelBase model = this.mainModel;
        String overlay = null;
        float[] color = {1.0F, 1.0F, 1.0F};
        if (entity instanceof EntitySheep sheep) {
            if (!sheep.getSheared()) {
                overlay = "sheep/sheep_wool_baby";
                model = BabyModels.sheepWool();
                color = EntitySheep.getDyeRgb(sheep.getFleeceColor());
            }
        } else if (entity instanceof EntityWolf wolf) {
            if (wolf.isTamed()) {
                overlay = "wolf/wolf_collar_baby";
                color = wolf.getCollarColor().getColorComponentValues();
            }
        } else if (entity instanceof EntityHorse horse) {
            String[] markings = {null, "white", "whitefield", "whitedots", "blackdots"};
            String marking = markings[((horse.getHorseVariant() & 65280) >> 8) % markings.length];
            overlay = marking == null ? null : "horse/horse_markings_" + marking + "_baby";
        } else if (entity instanceof EntityVillager) {
            overlay = "villager/baby/" + clothes(entity);
        } else if (entity instanceof EntityZombieVillager) {
            overlay = "zombie_villager/baby/" + clothes(entity);
        }
        if (overlay != null) {
            boolean brightness = this.setBrightness(entity, partialTicks, false);
            this.bindTexture(BabyModels.baby(overlay));
            GlStateManager.color(color[0], color[1], color[2], 1.0F);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            GlStateManager.depthFunc(515);
            model.render(entity, limbSwing, limbSwingAmount, age, yaw, pitch, scale);
            GlStateManager.disableBlend();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            if (brightness) {
                this.unsetBrightness();
            }
        }
    }

    /** The clothes of the biome where the villager stands. */
    private static String clothes(EntityLiving entity) {
        Biome biome = entity.world.getBiome(new BlockPos(entity));
        return BiomeDictionary.hasType(biome, BiomeDictionary.Type.SNOWY) ? "snow"
                : BiomeDictionary.hasType(biome, BiomeDictionary.Type.JUNGLE) ? "jungle"
                : BiomeDictionary.hasType(biome, BiomeDictionary.Type.SWAMP) ? "swamp"
                : BiomeDictionary.hasType(biome, BiomeDictionary.Type.SAVANNA) ? "savanna"
                : biome.topBlock.getBlock() == Blocks.SAND ? "desert"
                : BiomeDictionary.hasType(biome, BiomeDictionary.Type.CONIFEROUS) ? "taiga" : "plains";
    }
}
