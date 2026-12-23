package fr.frostbreker.twentysix.wildernessbound.entity;

import fr.frostbreker.twentysix.wildernessbound.init.WBEntities;
import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Poplar boat: the boat types of this version cannot be extended, so the mod has its own entity. */
public class PoplarBoat extends Boat {
    public PoplarBoat(EntityType<? extends Boat> type, Level level) {
        super(type, level);
    }

    public PoplarBoat(Level level, double x, double y, double z) {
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
