package fr.frostbreker.twentysix.chaoscubed.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.entity.SulfurCube;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

/**
 * Entities of Chaos Cubed (03 §3: 0.49 × 0.49 per size, eye 0.175, spawn dimensions × 2).
 */
public final class CCEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, TwentySixMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<SulfurCube>> SULFUR_CUBE = ENTITY_TYPES.register("sulfur_cube",
            () -> EntityType.Builder.<SulfurCube>of(SulfurCube::new, MobCategory.MONSTER)
                    .sized(0.49F, 0.49F).clientTrackingRange(10)
                    .build("twentysix:sulfur_cube"));

    private CCEntities() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(CCEntities::onAttributes);
        modEventBus.addListener(CCEntities::onSpawnPlacements);
    }

    private static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(SULFUR_CUBE.get(), SulfurCube.createAttributes().build());
    }

    /** 03 §7: on ground, no light condition. */
    private static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(SULFUR_CUBE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                SulfurCube::checkSulfurCubeSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
