package fr.frostbreker.twentysix.common.block;

import net.minecraft.state.DirectionProperty;
import net.minecraft.state.EnumProperty;
import net.minecraft.util.Direction;
import net.minecraft.util.IStringSerializable;

/** Shape of a block of a stalactite or stalagmite; vanilla has it since 1.17. */
public enum DripstoneThickness implements IStringSerializable {
    TIP_MERGE("tip_merge"), TIP("tip"), FRUSTUM("frustum"), MIDDLE("middle"), BASE("base");

    public static final EnumProperty<DripstoneThickness> PROPERTY = EnumProperty.create("thickness", DripstoneThickness.class);
    public static final DirectionProperty VERTICAL_DIRECTION = DirectionProperty.create("vertical_direction", Direction.UP, Direction.DOWN);

    private final String name;

    DripstoneThickness(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
