package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.deepfreeze.entity.Frostbite;
import fr.frostbreker.twentysix.deepfreeze.entity.IceBall;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.world.gen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraft.util.registry.Registry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ENTITIES, TwentySixMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<IceBall>> ICE_BALL = ENTITY_TYPES.register("ice_ball",
            () -> EntityType.Builder.<IceBall>of(IceBall::new, EntityClassification.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("twentysix:ice_ball"));

    public static final DeferredHolder<EntityType<?>, EntityType<Frostbite>> FROSTBITE = ENTITY_TYPES.register("frostbite",
            () -> EntityType.Builder.<Frostbite>of(Frostbite::new, EntityClassification.MONSTER)
                    .sized(0.6F, 1.95F)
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
    private static void onSpawnPlacements(net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) {
        event.enqueueWork(() -> EntitySpawnPlacementRegistry.register(FROSTBITE.get(), EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                MonsterEntity::checkMonsterSpawnRules));
    }
}
