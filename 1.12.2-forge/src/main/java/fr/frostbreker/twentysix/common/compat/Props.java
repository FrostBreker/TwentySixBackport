package fr.frostbreker.twentysix.common.compat;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

/** The properties of a block, with the names of the later versions. */
public final class Props {
    public final Material material;
    public MapColor color;
    public SoundType sound = SoundType.STONE;
    public float hardness;
    public float resistance;
    public float friction = 0.6F;
    public int light;
    public boolean collision = true;
    public boolean opaque = true;
    public boolean randomTicks;
    public boolean offset;
    public EnumPushReaction reaction;

    private Props(Material material) {
        this.material = material;
        this.color = material.getMaterialMapColor();
    }

    public static Props of(Material material) {
        return new Props(material);
    }

    /** The properties of a block of the game or of the mod. */
    @SuppressWarnings("deprecation")
    public static Props copy(Block block) {
        if (block instanceof HasProps own) {
            return own.props();
        }
        return of(block.getDefaultState().getMaterial()).mapColor(block.getMapColor(block.getDefaultState(), null, null)).sound(block.getSoundType())
                .strength(block.getBlockHardness(block.getDefaultState(), null, null), block.getExplosionResistance(null));
    }

    /** A block that knows its properties. */
    public interface HasProps {
        Props props();
    }

    public Props mapColor(MapColor value) {
        this.color = value;
        return this;
    }

    public Props sound(SoundType value) {
        this.sound = value;
        return this;
    }

    public Props strength(float hardness, float resistance) {
        this.hardness = hardness;
        this.resistance = resistance;
        return this;
    }

    public Props strength(float value) {
        return this.strength(value, value);
    }

    public Props instabreak() {
        return this.strength(0.0F);
    }

    public Props friction(float value) {
        this.friction = value;
        return this;
    }

    public Props lightLevel(int value) {
        this.light = value;
        return this;
    }

    public Props noCollission() {
        this.collision = false;
        this.opaque = false;
        return this;
    }

    public Props noOcclusion() {
        this.opaque = false;
        return this;
    }

    public Props randomTicks() {
        this.randomTicks = true;
        return this;
    }

    public Props offset() {
        this.offset = true;
        return this;
    }

    public Props pushReaction(EnumPushReaction value) {
        this.reaction = value;
        return this;
    }

    /** Copies the values that have public setters. A later version's blast resistance r is setResistance(r * 5 / 3). */
    public void apply(Block block) {
        block.setHardness(this.hardness);
        block.setResistance(this.resistance * 5.0F / 3.0F);
        block.setLightLevel(this.light / 15.0F);
        block.setTickRandomly(this.randomTicks);
        block.setDefaultSlipperiness(this.friction);
    }
}
