package fr.frostbreker.twentysix.common.gen;

/**
 * Where the Ice Caves and the Sulfur Caves are. Biomes have no height in this version, so both caves are underground zones
 * drawn from the world seed, below the biome of the surface.
 */
public final class CaveZones {
    public static final int MIN_Y = 5;
    private static final int SULFUR_TOP = 44;
    private static final int ICE_TOP = 50;
    private static final double SULFUR_THRESHOLD = 0.42D;
    private static final double ICE_THRESHOLD = 0.05D;
    private static volatile CaveZones current;

    private final long seed;
    private final Noise3 sulfurArea;
    private final Noise3 iceArea;
    private final Noise3 roof;
    private final Noise3 sulfurBands;
    private final Noise3 iceBands;
    private final Noise3 smallPatch;

    private CaveZones(long seed) {
        this.seed = seed;
        this.sulfurArea = new Noise3(seed ^ 0x53756C66757243L, -8, 1.0D, 0.5D);
        this.iceArea = new Noise3(seed ^ 0x496365436176L, -8, 1.0D, 0.5D);
        this.roof = new Noise3(seed ^ 0x526F6F66L, -5, 1.0D);
        this.sulfurBands = new Noise3(seed ^ 0x42616E6431L, -5, 1.0D, 0.0D, 1.0D);
        this.iceBands = new Noise3(seed ^ 0x42616E6432L, -4, 1.0D, 0.0D, 1.0D);
        this.smallPatch = new Noise3(seed ^ 0x5061746368L, -3, 3.0D);
    }

    public static CaveZones of(long seed) {
        CaveZones zones = current;
        if (zones == null || zones.seed != seed) {
            zones = new CaveZones(seed);
            current = zones;
        }
        return zones;
    }

    public boolean isSulfurColumn(int x, int z) {
        return this.sulfurArea.get(x, 0.0D, z) > SULFUR_THRESHOLD;
    }

    /** The column must also have a cold biome on the surface. */
    public boolean isIceColumn(int x, int z) {
        return this.iceArea.get(x, 0.0D, z) > ICE_THRESHOLD && !this.isSulfurColumn(x, z);
    }

    /** The highest block of the zone in this column. */
    public int top(int x, int z, boolean ice) {
        return (ice ? ICE_TOP : SULFUR_TOP) + (int) Math.round(this.roof.get(x, 0.0D, z) * 8.0D);
    }

    /** Material rule sulfur_cave_bands: 1 sulfur, 2 cinnabar, 0 nothing. */
    public int sulfurBand(int x, int y, int z) {
        double noise = this.sulfurBands.get(x, y, z);
        if (noise >= -0.4D && noise <= -0.1D || noise > 0.4D) {
            return 2;
        }
        return noise >= 0.0D && noise <= 0.4D ? 1 : 0;
    }

    /** Material rule ice_cave_bands: 1 packed ice, 2 calcite, 0 nothing. */
    public int iceBand(int x, int y, int z) {
        double noise = this.iceBands.get(x, y, z);
        if (noise >= -0.6D && noise <= -0.5D || noise > 0.2D && noise <= 0.3D || noise > 0.5D && noise <= 0.7D) {
            return 2;
        }
        return noise > -0.5D && noise <= 0.2D || noise > 0.3D && noise <= 0.5D ? 1 : 0;
    }

    /** Coarse dirt patches of the Dappled Forest. */
    public boolean isCoarseDirt(int x, int z) {
        return this.smallPatch.get(x, 0.0D, z) >= 1.2D;
    }
}
