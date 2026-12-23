package fr.frostbreker.twentysix.common.compat;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Function;
import java.util.function.ToIntFunction;

/**
 * Block properties with the 1.20 setters (mapColor, instrument, pushReaction...). Before 1.20 these are part of the
 * Material, so the setters build the matching one: vanilla WOOD and STONE where the instrument says so, else a custom one.
 */
public class Props extends BlockBehaviour.Properties {
    private NoteBlockInstrument instrument = NoteBlockInstrument.HARP;
    private PushReaction reaction = PushReaction.NORMAL;
    private boolean collision = true;
    private boolean flammable;
    private boolean replaceable;

    private Props() {
        super(Material.STONE, MaterialColor.NONE);
        this.update();
    }

    public static Props of() {
        return new Props();
    }

    private Props update() {
        if (this.instrument == NoteBlockInstrument.BASS) {
            this.material = Material.WOOD;
        } else if (this.instrument == NoteBlockInstrument.BASEDRUM && this.reaction == PushReaction.NORMAL) {
            this.material = Material.STONE;
        } else {
            this.material = new Material(MaterialColor.NONE, false, this.collision, this.collision, this.collision, this.flammable,
                    this.replaceable, this.reaction);
        }
        return this;
    }

    public Props mapColor(MaterialColor color) {
        return this.mapColor(state -> color);
    }

    public Props mapColor(Function<BlockState, MaterialColor> color) {
        this.materialColor = color;
        return this;
    }

    public Props instrument(NoteBlockInstrument value) {
        this.instrument = value;
        return this.update();
    }

    public Props ignitedByLava() {
        this.flammable = true;
        return this.update();
    }

    public Props pushReaction(PushReaction value) {
        this.reaction = value;
        return this.update();
    }

    public Props replaceable() {
        this.replaceable = true;
        return this.update();
    }

    /** 1.20 computes "solid" from the shape unless forced; the older materials say it themselves. */
    public Props forceSolidOn() {
        return this;
    }

    @Override
    public Props noCollission() {
        super.noCollission();
        this.collision = false;
        return this.update();
    }

    @Override
    public Props noOcclusion() {
        super.noOcclusion();
        return this;
    }

    @Override
    public Props friction(float value) {
        super.friction(value);
        return this;
    }

    @Override
    public Props sound(SoundType type) {
        super.sound(type);
        return this;
    }

    @Override
    public Props lightLevel(ToIntFunction<BlockState> light) {
        super.lightLevel(light);
        return this;
    }

    @Override
    public Props strength(float hardness, float resistance) {
        super.strength(hardness, resistance);
        return this;
    }

    @Override
    public Props instabreak() {
        super.instabreak();
        return this;
    }

    @Override
    public Props strength(float value) {
        super.strength(value);
        return this;
    }

    @Override
    public Props randomTicks() {
        super.randomTicks();
        return this;
    }

    @Override
    public Props dynamicShape() {
        super.dynamicShape();
        return this;
    }

    @Override
    public Props requiresCorrectToolForDrops() {
        super.requiresCorrectToolForDrops();
        return this;
    }

    /** The offset is a method of the block in this version: the blocks that need it override getOffsetType. */
    public Props offsetType(BlockBehaviour.OffsetType type) {
        return this;
    }

    @Override
    public Props isValidSpawn(BlockBehaviour.StateArgumentPredicate<EntityType<?>> predicate) {
        super.isValidSpawn(predicate);
        return this;
    }

    @Override
    public Props isRedstoneConductor(BlockBehaviour.StatePredicate predicate) {
        super.isRedstoneConductor(predicate);
        return this;
    }

    @Override
    public Props isSuffocating(BlockBehaviour.StatePredicate predicate) {
        super.isSuffocating(predicate);
        return this;
    }

    @Override
    public Props isViewBlocking(BlockBehaviour.StatePredicate predicate) {
        super.isViewBlocking(predicate);
        return this;
    }
}
