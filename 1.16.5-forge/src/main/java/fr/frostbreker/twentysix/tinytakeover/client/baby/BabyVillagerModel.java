package fr.frostbreker.twentysix.tinytakeover.client.baby;

import fr.frostbreker.twentysix.client.model.Part;
import net.minecraft.client.renderer.entity.model.IHeadToggle;
import net.minecraft.entity.Entity;

/** The baby villager: the clothing layer of its biome hides the hat through {@link IHeadToggle}. */
public class BabyVillagerModel<T extends Entity> extends BabyGenericModel<T> implements IHeadToggle {
    private final Part hat;

    public BabyVillagerModel(Part root) {
        super(root);
        this.hat = root.find("hat");
    }

    @Override
    public void hatVisible(boolean visible) {
        if (this.hat != null) {
            this.hat.visible = visible;
        }
    }
}
