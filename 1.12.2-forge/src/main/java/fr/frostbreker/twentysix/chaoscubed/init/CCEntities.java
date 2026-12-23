package fr.frostbreker.twentysix.chaoscubed.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.entity.SulfurCube;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;

/** Entities of Chaos Cubed. */
public final class CCEntities {
    public static final DeferredRegister<EntityEntry> ENTITIES = DeferredRegister.create(EntityEntry.class, TwentySixMod.MOD_ID);
    public static final DeferredHolder<EntityEntry, EntityEntry> SULFUR_CUBE = ENTITIES.register("sulfur_cube", () -> EntityEntryBuilder.create()
            .entity(SulfurCube.class).id(TwentySixMod.id("sulfur_cube"), 3).name(TwentySixMod.MOD_ID + ".sulfur_cube").tracker(160, 3, true).build());

    private CCEntities() {
    }

    public static void register() {
        ENTITIES.register();
    }
}
