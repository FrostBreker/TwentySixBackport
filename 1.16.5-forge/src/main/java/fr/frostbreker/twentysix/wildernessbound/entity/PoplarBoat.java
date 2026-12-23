package fr.frostbreker.twentysix.wildernessbound.entity;

import fr.frostbreker.twentysix.wildernessbound.init.WBEntities;
import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.item.Item;
import net.minecraft.world.World;

/** Poplar boat: the boat types of this version cannot be extended, so the mod has its own entity. */
public class PoplarBoat extends BoatEntity {
    public PoplarBoat(EntityType<? extends BoatEntity> type, World level) {
        super(type, level);
    }

    public PoplarBoat(World level, double x, double y, double z) {
        this(WBEntities.POPLAR_BOAT.get(), level);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    @Override
    public Item getDropItem() {
        return WBItems.POPLAR_BOAT.get();
    }
}
