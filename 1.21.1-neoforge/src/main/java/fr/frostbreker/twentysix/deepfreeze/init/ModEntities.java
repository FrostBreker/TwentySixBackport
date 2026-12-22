package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.deepfreeze.entity.Frostbite;
import fr.frostbreker.twentysix.deepfreeze.entity.IceBall;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, TwentySixMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<IceBall>> ICE_BALL = ENTITY_TYPES.register("ice_ball",
            () -> EntityType.Builder.<IceBall>of(IceBall::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("twentysix:ice_ball"));

    public static final DeferredHolder<EntityType<?>, EntityType<Frostbite>> FROSTBITE = ENTITY_TYPES.register("frostbite",
            () -> EntityType.Builder.<Frostbite>of(Frostbite::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).eyeHeight(1.74F).passengerAttachments(2.0125F).ridingOffset(-0.7F)
                    .clientTrackingRange(8).build("twentysix:frostbite"));

    private ModEntities() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(ModEntities::onAttributes);
        modEventBus.addListener(ModEntities::onSpawnPlacements);
    }

    private static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(FROSTBITE.get(), Frostbite.createAttributes().build());
    }

    /** Like the zombie: on ground, monster spawn rules. */
    private static void onSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(FROSTBITE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
