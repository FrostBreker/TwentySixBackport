package fr.frostbreker.twentysix.client.model;

import net.minecraft.client.renderer.model.ModelRenderer;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** A model part that knows its children by name and its rest pose, like the ones of the later versions. */
public final class Part extends ModelRenderer {
    private final PartPose rest;
    private final Map<String, Part> named = new LinkedHashMap<>();

    Part(int texWidth, int texHeight, PartPose rest) {
        super(texWidth, texHeight, 0, 0);
        this.rest = rest;
        this.resetPose();
    }

    void addNamedChild(String name, Part child) {
        this.named.put(name, child);
        this.addChild(child);
    }

    public Part getChild(String name) {
        Part child = this.named.get(name);
        if (child == null) {
            throw new IllegalArgumentException("Can't find part " + name);
        }
        return child;
    }

    /** The first part with this name anywhere below this one. */
    @Nullable
    public Part find(String name) {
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

    public void forEachPart(Consumer<Part> action) {
        action.accept(this);
        this.named.values().forEach(part -> part.forEachPart(action));
    }

    public PartPose restPose() {
        return this.rest;
    }

    public void resetPose() {
        this.x = this.rest.x;
        this.y = this.rest.y;
        this.z = this.rest.z;
        this.xRot = this.rest.xRot;
        this.yRot = this.rest.yRot;
        this.zRot = this.rest.zRot;
    }
}
