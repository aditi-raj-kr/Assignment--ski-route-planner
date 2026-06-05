package kit.model;

import kit.model.Enums.Difficulty;
import kit.model.Enums.Surface;

/**
 * Represents a ski slope node in the ski area directed graph. A slope has a
 * difficulty level, surface condition, length, and altitude difference between
 * its start and end points.
 *
 * @author uiumq
 */
public class SkiSlope extends SkiNode {

    /**
     * Value indicating a slope length of zero.
     */
    private static final int ZERO_LENGTH = 0;

    /**
     * Value indicating a gradient of zero.
     */
    private static final double ZERO_GRADIENT = 0.0;

    /**
     * The difficulty level of this slope.
     */
    private final Difficulty difficulty;

    /**
     * The surface condition of this slope.
     */
    private final Surface surface;

    /**
     * The length of this slope in metres.
     */
    private final int length;

    /**
     * The altitude difference (delta h) between start and end in metres.
     */
    private final int altitudeDifference;

    /**
     * Constructs a SkiSlope node with all required attributes.
     *
     * @param id the unique identifier.
     * @param difficulty the difficulty level.
     * @param surface the surface condition.
     * @param length the slope length in metres.
     * @param altitudeDifference the altitude difference in metres.
     */
    public SkiSlope(final String id, final Difficulty difficulty,
            final Surface surface, final int length,
            final int altitudeDifference) {
        super(id);
        this.difficulty = difficulty;
        this.surface = surface;
        this.length = length;
        this.altitudeDifference = altitudeDifference;
    }

    /**
     * Returns the difficulty level of this slope.
     *
     * @return the Difficulty.
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    /**
     * Returns the surface condition of this slope.
     *
     * @return the Surface.
     */
    public Surface getSurface() {
        return surface;
    }

    /**
     * Returns the length of this slope in metres.
     *
     * @return length in metres.
     */
    public int getLength() {
        return length;
    }

    /**
     * Returns the altitude difference between start and end of this slope.
     *
     * @return altitude difference in metres.
     */
    public int getAltitudeDifference() {
        return altitudeDifference;
    }

    /**
     * Calculates the gradient of this slope: r = delta_h / L. Returns 0.0 if
     * the length is zero to avoid division by zero.
     *
     * @return the gradient as a dimensionless double.
     */
    public double getGradient() {
        if (length == ZERO_LENGTH) {
            return ZERO_GRADIENT;
        }
        return (double) altitudeDifference / length;
    }

    /**
     * Returns false since ski slopes are never transit stations.
     *
     * @return false always.
     */
    @Override
    public boolean isTransitStation() {
        return false;
    }
}
