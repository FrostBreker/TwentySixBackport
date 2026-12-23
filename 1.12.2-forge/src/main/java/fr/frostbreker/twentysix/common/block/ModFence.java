package fr.frostbreker.twentysix.common.block;

import fr.frostbreker.twentysix.common.compat.Props;
import net.minecraft.block.BlockFence;

public class ModFence extends BlockFence {
    public ModFence(Props props) {
        super(props.material, props.color);
        props.apply(this);
        this.setSoundType(props.sound);
    }
}
