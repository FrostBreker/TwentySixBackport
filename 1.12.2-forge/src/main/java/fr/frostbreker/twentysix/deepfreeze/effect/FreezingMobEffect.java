package fr.frostbreker.twentysix.deepfreeze.effect;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.deepfreeze.init.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** Freezing: the entity gets colder every tick (see Frost), with snowflakes instead of the coloured swirls. */
public class FreezingMobEffect extends Potion {
    public static final float DAMAGE_MULTIPLIER = 1.5F;
    private static final ResourceLocation ICON = TwentySixMod.id("textures/mob_effect/freezing.png");

    public FreezingMobEffect(boolean bad, int color) {
        super(bad, color);
        this.setPotionName("effect.twentysix.freezing");
    }

    @Override
    public void performEffect(EntityLivingBase entity, int amplifier) {
        if (entity.world.isRemote || entity instanceof EntityPlayer player && player.isSpectator()) {
            return;
        }
        PotionEffect instance = entity.getActivePotionEffect(this);
        if (instance != null && instance.doesShowParticles()
                && C.getRandom(entity).nextInt((entity.isInvisible() ? 15 : 4) * (instance.getIsAmbient() ? 5 : 1)) == 0) {
            Random random = C.getRandom(entity);
            C.sendParticles(entity.world, ModParticles.FREEZING, entity.posX + (random.nextDouble() - 0.5D) * entity.width,
                    entity.posY + random.nextDouble() * entity.height, entity.posZ + (random.nextDouble() - 0.5D) * entity.width,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderInventoryEffect(int x, int y, PotionEffect effect, Minecraft mc) {
        mc.getTextureManager().bindTexture(ICON);
        Gui.drawModalRectWithCustomSizedTexture(x + 6, y + 7, 0, 0, 18, 18, 18, 18);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderHUDEffect(int x, int y, PotionEffect effect, Minecraft mc, float alpha) {
        mc.getTextureManager().bindTexture(ICON);
        Gui.drawModalRectWithCustomSizedTexture(x + 3, y + 3, 0, 0, 18, 18, 18, 18);
    }
}
