package fr.frostbreker.twentysix.wildernessbound.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;
import fr.frostbreker.twentysix.wildernessbound.entity.Cushion;
import fr.frostbreker.twentysix.wildernessbound.entity.PoplarBoat;
import fr.frostbreker.twentysix.wildernessbound.entity.PoplarChestBoat;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;

/** Entities of Wilderness Bound. */
public final class WBEntities {
    public static final DeferredRegister<EntityEntry> ENTITIES = DeferredRegister.create(EntityEntry.class, TwentySixMod.MOD_ID);
    public static final DeferredHolder<EntityEntry, EntityEntry> CUSHION = ENTITIES.register("cushion", () -> EntityEntryBuilder.create()
            .entity(Cushion.class).id(TwentySixMod.id("cushion"), 4).name(TwentySixMod.MOD_ID + ".cushion").tracker(160, 100, false).build());
    public static final DeferredHolder<EntityEntry, EntityEntry> POPLAR_BOAT = ENTITIES.register("poplar_boat", () -> EntityEntryBuilder.create()
            .entity(PoplarBoat.class).id(TwentySixMod.id("poplar_boat"), 5).name(TwentySixMod.MOD_ID + ".poplar_boat").tracker(80, 3, true).build());
    public static final DeferredHolder<EntityEntry, EntityEntry> POPLAR_CHEST_BOAT = ENTITIES.register("poplar_chest_boat", () -> EntityEntryBuilder.create()
            .entity(PoplarChestBoat.class).id(TwentySixMod.id("poplar_chest_boat"), 6).name(TwentySixMod.MOD_ID + ".poplar_chest_boat").tracker(80, 3, true).build());

    private WBEntities() {
    }

    public static void register() {
        ENTITIES.register();
    }
}
