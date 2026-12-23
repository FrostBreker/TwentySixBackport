package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

/**
 * Sound events of Deep Freeze. New sounds of vanilla blocks (ice, packed ice...) are mod events too,
 * since the vanilla blocks keep their IDs. entity.husk.converted_to_zombie already exists in 1.21.1.
 */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS, TwentySixMod.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_BLUE_ICE_BREAK = register("block.blue_ice.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_BLUE_ICE_FALL = register("block.blue_ice.fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_BLUE_ICE_HIT = register("block.blue_ice.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_BLUE_ICE_PLACE = register("block.blue_ice.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_BLUE_ICE_STEP = register("block.blue_ice.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_BRITTLE_ICE_BREAK = register("block.brittle_ice.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_BRITTLE_ICE_FALL = register("block.brittle_ice.fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_BRITTLE_ICE_HIT = register("block.brittle_ice.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_BRITTLE_ICE_PLACE = register("block.brittle_ice.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_BRITTLE_ICE_STEP = register("block.brittle_ice.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_FROSTED_ICE_BREAK = register("block.frosted_ice.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_FROSTED_ICE_FALL = register("block.frosted_ice.fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_FROSTED_ICE_HIT = register("block.frosted_ice.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_FROSTED_ICE_PLACE = register("block.frosted_ice.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_FROSTED_ICE_STEP = register("block.frosted_ice.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICE_BREAK = register("block.ice.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICE_FALL = register("block.ice.fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICE_HIT = register("block.ice.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICE_PLACE = register("block.ice.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICE_STEP = register("block.ice.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICE_CRYSTAL_BREAK = register("block.ice_crystal.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICE_CRYSTAL_FALL = register("block.ice_crystal.fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICE_CRYSTAL_HIT = register("block.ice_crystal.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICE_CRYSTAL_PLACE = register("block.ice_crystal.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICE_CRYSTAL_STEP = register("block.ice_crystal.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICICLE_BREAK = register("block.icicle.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICICLE_FALL = register("block.icicle.fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICICLE_HIT = register("block.icicle.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICICLE_PLACE = register("block.icicle.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICICLE_STEP = register("block.icicle.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_PACKED_ICE_BREAK = register("block.packed_ice.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_PACKED_ICE_FALL = register("block.packed_ice.fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_PACKED_ICE_HIT = register("block.packed_ice.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_PACKED_ICE_PLACE = register("block.packed_ice.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_PACKED_ICE_STEP = register("block.packed_ice.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_CHISELED_SOULSHALE_BREAK = register("block.chiseled_soulshale.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_CHISELED_SOULSHALE_FALL = register("block.chiseled_soulshale.fall");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_CHISELED_SOULSHALE_HIT = register("block.chiseled_soulshale.hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_CHISELED_SOULSHALE_PLACE = register("block.chiseled_soulshale.place");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_CHISELED_SOULSHALE_STEP = register("block.chiseled_soulshale.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_BRITTLE_ICE_CRACK = register("block.brittle_ice.crack");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICE_AMBIENT = register("block.ice.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICE_CRYSTAL_AMBIENT = register("block.ice_crystal.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_ICICLE_LAND = register("block.icicle.land");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTBITE_AMBIENT = register("entity.frostbite.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTBITE_DEATH = register("entity.frostbite.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTBITE_HURT = register("entity.frostbite.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTBITE_STEP = register("entity.frostbite.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTBITE_THROW = register("entity.frostbite.throw");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_FROSTBITE_CONVERTED_TO_ZOMBIE = register("entity.frostbite.converted_to_zombie");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ZOMBIE_CONVERTED_TO_FROSTBITE = register("entity.zombie.converted_to_frostbite");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_DROWNED_CONVERTED_TO_ZOMBIE = register("entity.drowned.converted_to_zombie");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ICE_BALL_BREAK = register("entity.ice_ball.break");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_ICE_BALL_THROW = register("entity.ice_ball.throw");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENTITY_PARROT_IMITATE_FROSTBITE = register("entity.parrot.imitate.frostbite");
    public static final DeferredHolder<SoundEvent, SoundEvent> EVENT_MOB_EFFECT_FREEZING = register("event.mob_effect.freezing");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_DISC_FLURRY = register("music_disc.flurry");

    private ModSounds() {
    }

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> new SoundEvent(TwentySixMod.id(name)));
    }

    public static void register(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
    }
}
