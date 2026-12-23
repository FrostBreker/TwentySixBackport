package fr.frostbreker.twentysix.client;

import fr.frostbreker.twentysix.client.particle.ParticleSprites;
import fr.frostbreker.twentysix.common.compat.Frost;
import fr.frostbreker.twentysix.common.sound.SoundRemapper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.Slot;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class ClientEvents {
    /** Slot of the next disc of the open chest, or -1. */
    private static int nextDisc = -1;

    private ClientEvents() {
    }

    public static void setNextDisc(int slot) {
        nextDisc = slot;
    }

    @SubscribeEvent
    public static void onStitch(TextureStitchEvent.Pre event) {
        ParticleSprites.stitch(event.getMap());
    }

    @SubscribeEvent
    public static void onGuiOpen(GuiOpenEvent event) {
        nextDisc = -1;
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (nextDisc >= 0 && Minecraft.getMinecraft().currentScreen instanceof GuiChest screen) {
            Slot slot = screen.getSlotUnderMouse();
            if (slot != null && slot.slotNumber == nextDisc && slot.getStack() == event.getItemStack()) {
                event.getToolTip().add(I18n.format("record.playingNext"));
            }
        }
    }

    /** Sounds of the babies and sound variants: the sound is replaced by the one of the mob that makes it. */
    @SubscribeEvent
    public static void onSound(PlaySoundEvent event) {
        ISound sound = event.getResultSound();
        World level = Minecraft.getMinecraft().world;
        if (level == null || !(sound instanceof PositionedSound) || !sound.getSoundLocation().getNamespace().equals("minecraft")
                || !sound.getSoundLocation().getPath().startsWith("entity.")) {
            return;
        }
        Vec3d pos = new Vec3d(sound.getXPosF(), sound.getYPosF(), sound.getZPosF());
        AxisAlignedBB box = new AxisAlignedBB(pos, pos).grow(0.75D);
        EntityLivingBase closest = null;
        for (EntityLivingBase entity : level.getEntitiesWithinAABB(EntityLivingBase.class, box, SoundRemapper::concerns)) {
            if (closest == null || entity.getDistanceSq(pos.x, pos.y, pos.z) < closest.getDistanceSq(pos.x, pos.y, pos.z)) {
                closest = entity;
            }
        }
        SoundEvent replaced = closest == null ? null : SoundRemapper.remap(closest, sound.getSoundLocation());
        if (replaced != null) {
            float volume = ReflectionHelper.<Float, PositionedSound>getPrivateValue(PositionedSound.class, (PositionedSound) sound, "volume", "field_147662_b");
            float pitch = ReflectionHelper.<Float, PositionedSound>getPrivateValue(PositionedSound.class, (PositionedSound) sound, "pitch", "field_147663_c");
            event.setResultSound(new PositionedSoundRecord(replaced, sound.getCategory(), volume, pitch, sound.getXPosF(), sound.getYPosF(), sound.getZPosF()));
        }
    }

    /** Fully frozen mobs shake. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderPre(RenderLivingEvent.Pre<EntityLivingBase> event) {
        EntityLivingBase entity = event.getEntity();
        if (Frost.isFullyFrozen(entity)) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(event.getX(), event.getY(), event.getZ());
            GlStateManager.rotate((float) (Math.cos(entity.ticksExisted * 3.25D) * Math.PI * 0.4D), 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(-event.getX(), -event.getY(), -event.getZ());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRenderPost(RenderLivingEvent.Post<EntityLivingBase> event) {
        if (Frost.isFullyFrozen(event.getEntity())) {
            GlStateManager.popMatrix();
        }
    }
}
