package fr.frostbreker.twentysix.common.item;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** A music disc of the mod. */
public class ModRecord extends ItemRecord {
    private final String key;

    public ModRecord(String name, SoundEvent sound) {
        super(TwentySixMod.MOD_ID + "." + name, sound);
        this.key = "item.twentysix.music_disc_" + name + ".desc";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getRecordNameLocal() {
        return I18n.format(this.key);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.RARE;
    }
}
