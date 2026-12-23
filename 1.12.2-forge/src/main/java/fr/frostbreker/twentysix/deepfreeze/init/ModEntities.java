package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.block.FallingSpeleothemEntity;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;
import fr.frostbreker.twentysix.deepfreeze.entity.Frostbite;
import fr.frostbreker.twentysix.deepfreeze.entity.IceBall;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;

/** Entities of the Deep Freeze. */
public final class ModEntities {
    public static final DeferredRegister<EntityEntry> ENTITIES = DeferredRegister.create(EntityEntry.class, TwentySixMod.MOD_ID);
    public static final DeferredHolder<EntityEntry, EntityEntry> ICE_BALL = ENTITIES.register("ice_ball", () -> EntityEntryBuilder.create()
            .entity(IceBall.class).id(TwentySixMod.id("ice_ball"), 0).name(TwentySixMod.MOD_ID + ".ice_ball").tracker(64, 10, true).build());
    public static final DeferredHolder<EntityEntry, EntityEntry> FROSTBITE = ENTITIES.register("frostbite", () -> EntityEntryBuilder.create()
            .entity(Frostbite.class).id(TwentySixMod.id("frostbite"), 1).name(TwentySixMod.MOD_ID + ".frostbite").tracker(80, 3, true).build());
    public static final DeferredHolder<EntityEntry, EntityEntry> FALLING_SPELEOTHEM = ENTITIES.register("falling_speleothem", () -> EntityEntryBuilder.create()
            .entity(FallingSpeleothemEntity.class).id(TwentySixMod.id("falling_speleothem"), 2).name(TwentySixMod.MOD_ID + ".falling_speleothem").tracker(160, 20, true).build());

    private ModEntities() {
    }

    public static void register() {
        ENTITIES.register();
    }
}
