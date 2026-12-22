package fr.frostbreker.twentysix.tinytakeover.init;

import com.mojang.serialization.MapCodec;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.loot.RemoveItemsModifier;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Blocks, items, particles, tags and loot modifier of Tiny Takeover (01).
 */
public final class TTRegistries {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TwentySixMod.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TwentySixMod.MOD_ID);
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, TwentySixMod.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, TwentySixMod.MOD_ID);

    /** 01 §1: FlowerBlock(SATURATION, 0.35 s = 7 ticks), properties of the 26.4.1 dandelion. */
    public static final DeferredBlock<FlowerBlock> GOLDEN_DANDELION = BLOCKS.register("golden_dandelion",
            () -> new FlowerBlock(MobEffects.SATURATION, 0.35F, BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission()
                    .instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<FlowerPotBlock> POTTED_GOLDEN_DANDELION = BLOCKS.register("potted_golden_dandelion",
            () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, GOLDEN_DANDELION,
                    BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredItem<BlockItem> GOLDEN_DANDELION_ITEM = ITEMS.registerSimpleBlockItem(GOLDEN_DANDELION);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PAUSE_MOB_GROWTH = PARTICLES.register("pause_mob_growth",
            () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> RESET_MOB_GROWTH = PARTICLES.register("reset_mob_growth",
            () -> new SimpleParticleType(false));

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<RemoveItemsModifier>> REMOVE_ITEMS =
            LOOT_MODIFIERS.register("remove_items", () -> RemoveItemsModifier.CODEC);

    public static final TagKey<EntityType<?>> CANNOT_BE_AGE_LOCKED = TagKey.create(Registries.ENTITY_TYPE, TwentySixMod.id("cannot_be_age_locked"));
    public static final TagKey<Block> TRUMPET_UNAFFECTED = blockTag("trumpet_unaffected");
    public static final TagKey<Block> TRUMPET_EXPOSED = blockTag("trumpet_exposed");
    public static final TagKey<Block> TRUMPET_WEATHERED = blockTag("trumpet_weathered");
    public static final TagKey<Block> TRUMPET_OXIDIZED = blockTag("trumpet_oxidized");

    private TTRegistries() {
    }

    private static TagKey<Block> blockTag(String name) {
        return TagKey.create(Registries.BLOCK, TwentySixMod.id(name));
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        PARTICLES.register(modEventBus);
        LOOT_MODIFIERS.register(modEventBus);
        TTSounds.register(modEventBus);
    }
}
