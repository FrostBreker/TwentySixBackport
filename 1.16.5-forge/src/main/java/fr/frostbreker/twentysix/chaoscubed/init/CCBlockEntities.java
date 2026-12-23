package fr.frostbreker.twentysix.chaoscubed.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.block.PotentSulfurBlockEntity;
import net.minecraft.util.registry.Registry;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

/**
 * Block entity types of Chaos Cubed.
 */
public final class CCBlockEntities {
    public static final DeferredRegister<TileEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.TILE_ENTITIES, TwentySixMod.MOD_ID);

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<TileEntityType<?>, TileEntityType<PotentSulfurBlockEntity>> POTENT_SULFUR = BLOCK_ENTITIES.register(
            "potent_sulfur", () -> TileEntityType.Builder.of(PotentSulfurBlockEntity::new, CCBlocks.POTENT_SULFUR.get()).build(null));

    private CCBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
