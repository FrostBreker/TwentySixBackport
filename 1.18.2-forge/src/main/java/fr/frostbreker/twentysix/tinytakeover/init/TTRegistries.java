package fr.frostbreker.twentysix.tinytakeover.init;

import fr.frostbreker.twentysix.common.compat.Props;
import com.mojang.serialization.Codec;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.loot.RemoveItemsModifier;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.Registry;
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
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.loot.GlobalLootModifierSerializer;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredItem;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Blocks, items, particles, tags and loot modifier of Tiny Takeover (01).
 */
public final class TTRegistries {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TwentySixMod.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TwentySixMod.MOD_ID);
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registry.PARTICLE_TYPE_REGISTRY, TwentySixMod.MOD_ID);
    public static final DeferredRegister<GlobalLootModifierSerializer<?>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.LOOT_MODIFIER_SERIALIZERS, TwentySixMod.MOD_ID);

    /** 01 §1: FlowerBlock(SATURATION, 0.35 s = 7 ticks), properties of the 26.4.1 dandelion. */
    public static final DeferredBlock<FlowerBlock> GOLDEN_DANDELION = BLOCKS.register("golden_dandelion",
            () -> new FlowerBlock(MobEffects.SATURATION, 7, Props.of().mapColor(MaterialColor.PLANT).noCollission()
                    .instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<FlowerPotBlock> POTTED_GOLDEN_DANDELION = BLOCKS.register("potted_golden_dandelion",
            () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, GOLDEN_DANDELION,
                    Props.of().instabreak().noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredItem<BlockItem> GOLDEN_DANDELION_ITEM = ITEMS.registerSimpleBlockItem(GOLDEN_DANDELION);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PAUSE_MOB_GROWTH = PARTICLES.register("pause_mob_growth",
            () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> RESET_MOB_GROWTH = PARTICLES.register("reset_mob_growth",
            () -> new SimpleParticleType(false));

    public static final DeferredHolder<GlobalLootModifierSerializer<?>, RemoveItemsModifier.Serializer> REMOVE_ITEMS =
            LOOT_MODIFIERS.register("remove_items", RemoveItemsModifier.Serializer::new);

    public static final TagKey<EntityType<?>> CANNOT_BE_AGE_LOCKED = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, TwentySixMod.id("cannot_be_age_locked"));
    public static final TagKey<Block> TRUMPET_UNAFFECTED = blockTag("trumpet_unaffected");
    public static final TagKey<Block> TRUMPET_EXPOSED = blockTag("trumpet_exposed");
    public static final TagKey<Block> TRUMPET_WEATHERED = blockTag("trumpet_weathered");
    public static final TagKey<Block> TRUMPET_OXIDIZED = blockTag("trumpet_oxidized");

    private TTRegistries() {
    }

    private static TagKey<Block> blockTag(String name) {
        return TagKey.create(Registry.BLOCK_REGISTRY, TwentySixMod.id(name));
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        PARTICLES.register(modEventBus);
        LOOT_MODIFIERS.register(modEventBus);
        TTSounds.register(modEventBus);
    }
}
