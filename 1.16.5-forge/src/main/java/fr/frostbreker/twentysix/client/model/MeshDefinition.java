package fr.frostbreker.twentysix.client.model;

/** The part tree of a model. */
public final class MeshDefinition {
    private final PartDefinition root = new PartDefinition(CubeListBuilder.create(), PartPose.ZERO);

    public PartDefinition getRoot() {
        return this.root;
    }
}
