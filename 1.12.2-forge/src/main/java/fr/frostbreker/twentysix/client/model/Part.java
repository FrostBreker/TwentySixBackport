package fr.frostbreker.twentysix.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.annotation.Nullable;

/** A model part that knows its rest pose and the names of its children. */
@SideOnly(Side.CLIENT)
public final class Part extends ModelRenderer {
    private static final ModelBase OWNER = new ModelBase() {
    };
    private final PartPose rest;
    private final Map<String, Part> named = new LinkedHashMap<>();

    Part(int texWidth, int texHeight, PartPose rest) {
        super(OWNER, 0, 0);
        this.setTextureSize(texWidth, texHeight);
        this.rest = rest;
        this.resetPose();
    }

    /** One box, with its own place in the texture. */
    void box(float[] b) {
        this.setTextureOffset((int) b[0], (int) b[1]);
        this.mirror = b[9] != 0.0F;
        this.addBox(b[2], b[3], b[4], (int) b[5], (int) b[6], (int) b[7], b[8]);
        this.mirror = false;
    }

    void addNamedChild(String name, Part child) {
        this.named.put(name, child);
        this.addChild(child);
    }

    /** The first part with this name anywhere below this one. */
    public @Nullable Part find(String name) {
        Part child = this.named.get(name);
        if (child != null) {
            return child;
        }
        for (Part part : this.named.values()) {
            Part found = part.find(name);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    /** A direct child, or an empty part: a part that hangs from another part is drawn with its parent. */
    public Part childOrEmpty(String name) {
        Part child = this.named.get(name);
        return child != null ? child : new Part(64, 64, PartPose.ZERO);
    }

    public void forEachPart(Consumer<Part> action) {
        action.accept(this);
        this.named.values().forEach(part -> part.forEachPart(action));
    }

    public PartPose restPose() {
        return this.rest;
    }

    public void resetPose() {
        this.setRotationPoint(this.rest.x, this.rest.y, this.rest.z);
        this.rotateAngleX = this.rest.xRot;
        this.rotateAngleY = this.rest.yRot;
        this.rotateAngleZ = this.rest.zRot;
    }
}
