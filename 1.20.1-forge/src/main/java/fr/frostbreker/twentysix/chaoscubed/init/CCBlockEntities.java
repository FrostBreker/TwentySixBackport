package fr.frostbreker.twentysix.chaoscubed.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.block.PotentSulfurBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

/**
 * Block entity types of Chaos Cubed.
 */
public final class CCBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TwentySixMod.MOD_ID);

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PotentSulfurBlockEntity>> POTENT_SULFUR = BLOCK_ENTITIES.register(
            "potent_sulfur", () -> BlockEntityType.Builder.of(PotentSulfurBlockEntity::new, CCBlocks.POTENT_SULFUR.get()).build(null));

    private CCBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
