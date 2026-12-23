package fr.frostbreker.twentysix.common.block;

import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;

public enum DripstoneThickness implements IStringSerializable {
    TIP_MERGE("tip_merge"), TIP("tip"), FRUSTUM("frustum"), MIDDLE("middle"), BASE("base");

    public static final PropertyEnum<DripstoneThickness> PROPERTY = PropertyEnum.create("thickness", DripstoneThickness.class);
    public static final PropertyDirection VERTICAL_DIRECTION = PropertyDirection.create("vertical_direction", EnumFacing.Plane.VERTICAL);
    private final String name;

    DripstoneThickness(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return this.name;
    }
}
