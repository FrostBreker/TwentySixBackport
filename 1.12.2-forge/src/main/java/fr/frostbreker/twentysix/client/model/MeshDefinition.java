package fr.frostbreker.twentysix.client.model;

import fr.frostbreker.twentysix.client.model.CubeListBuilder;
import fr.frostbreker.twentysix.client.model.PartDefinition;
import fr.frostbreker.twentysix.client.model.PartPose;

/** The part tree of a model. */
public final class MeshDefinition {
    private final PartDefinition root = new PartDefinition(CubeListBuilder.create(), PartPose.ZERO);

    public PartDefinition getRoot() {
        return this.root;
    }
}
