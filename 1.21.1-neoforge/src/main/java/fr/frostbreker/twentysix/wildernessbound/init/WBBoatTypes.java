package fr.frostbreker.twentysix.wildernessbound.init;

import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

import java.util.function.Supplier;

/**
 * Poplar boat type, added to Boat.Type by META-INF/enumextensions.json (05 §1: no boat entity of the mod is needed in
 * NeoForge 1.21.1). The name "twentysix:poplar" gives the textures twentysix:textures/entity/(chest_)boat/poplar.png.
 */
public final class WBBoatTypes {
    public static final EnumProxy<Boat.Type> POPLAR = new EnumProxy<>(Boat.Type.class,
            (Supplier<Block>) () -> WBBlocks.POPLAR_PLANKS.get(), "twentysix:poplar",
            (Supplier<Item>) () -> WBItems.POPLAR_BOAT.get(), (Supplier<Item>) () -> WBItems.POPLAR_CHEST_BOAT.get(),
            (Supplier<Item>) () -> Items.STICK, false);

    private WBBoatTypes() {
    }
}
