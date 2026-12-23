package fr.frostbreker.twentysix.wildernessbound.init;

import fr.frostbreker.twentysix.wildernessbound.entity.PoplarChestBoat;
import fr.frostbreker.twentysix.wildernessbound.entity.PoplarBoat;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.wildernessbound.entity.Cushion;
import net.minecraft.util.registry.Registry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

/**
 * Entities of Wilderness Bound (01 §3): the cushion, sized and tracked like a painting.
 */
public final class WBEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ENTITIES, TwentySixMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<Cushion>> CUSHION = ENTITIES.register("cushion",
            () -> EntityType.Builder.<Cushion>of(Cushion::new, EntityClassification.MISC).sized(1.0F, 0.25F)
                    .clientTrackingRange(10).updateInterval(Integer.MAX_VALUE).setShouldReceiveVelocityUpdates(false)
                    .build(TwentySixMod.id("cushion").toString()));

    public static final DeferredHolder<EntityType<?>, EntityType<PoplarBoat>> POPLAR_BOAT = ENTITIES.register("poplar_boat",
            () -> EntityType.Builder.<PoplarBoat>of(PoplarBoat::new, EntityClassification.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10)
                    .build(TwentySixMod.id("poplar_boat").toString()));
    public static final DeferredHolder<EntityType<?>, EntityType<PoplarChestBoat>> POPLAR_CHEST_BOAT = ENTITIES.register("poplar_chest_boat",
            () -> EntityType.Builder.<PoplarChestBoat>of(PoplarChestBoat::new, EntityClassification.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10)
                    .build(TwentySixMod.id("poplar_chest_boat").toString()));

    private WBEntities() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
    }
}
