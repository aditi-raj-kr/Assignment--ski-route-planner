package kit.logic;

import kit.model.Enums.Difficulty;
import kit.model.Enums.Skill;
import kit.model.Enums.Surface;
import kit.model.Lift;
import kit.model.SkiSlope;

/**
 * Utility class for computing travel times along slopes and lifts.
 * <p>
 * Slope time formula:
 * {@code T = ceil(L / 8 * Mdiff * Msurf * (1 + 2r) * Mskill)} where {@code r}
 * is the gradient (altitudeDiff / length). All returned values are in
 * <em>seconds</em>.
 * </p>
 *
 * @author uiumq
 */
public final class TimeCalculator {

    /**
     * Base descent speed in metres per second used by the slope formula.
     */
    private static final double BASE_SPEED = 8.0;

    // ---- Difficulty modifiers ----
    /**
     * Modifier for BLUE (easy) slopes.
     */
    private static final double MOD_BLUE = 1.00;
    /**
     * Modifier for RED (intermediate) slopes.
     */
    private static final double MOD_RED = 1.15;
    /**
     * Modifier for BLACK (difficult) slopes.
     */
    private static final double MOD_BLACK = 1.35;

    // ---- Surface modifiers ----
    /**
     * Modifier for REGULAR surface.
     */
    private static final double MOD_REGULAR = 1.00;
    /**
     * Modifier for BUMPY surface.
     */
    private static final double MOD_BUMPY = 1.20;
    /**
     * Modifier for ICY surface.
     */
    private static final double MOD_ICY = 1.30;

    // ---- Skill modifiers ----
    /**
     * Modifier for BEGINNER skill level.
     */
    private static final double MOD_BEGINNER = 1.35;
    /**
     * Modifier for INTERMEDIATE skill level.
     */
    private static final double MOD_INTERMEDIATE = 1.10;
    /**
     * Modifier for EXPERT skill level.
     */
    private static final double MOD_EXPERT = 0.90;

    /**
     * Exception message for utility class instantiation.
     */
    private static final String UTILITY_CLASS_MSG = "Utility class.";

    /**
     * Base constant offset used in the gradient multiplier formula.
     */
    private static final double GRADIENT_OFFSET = 1.0;

    /**
     * Constant multiplier for the gradient in the slope time formula.
     */
    private static final double GRADIENT_MULTIPLIER = 2.0;

    /**
     * Value indicating an invalid or unreachable time.
     */
    private static final int INVALID_TIME = -1;

    /**
     * Private constructor: utility class, not instantiable.
     */
    private TimeCalculator() {
        throw new UnsupportedOperationException(UTILITY_CLASS_MSG);
    }

    /**
     * Computes the time in seconds to descend the given slope for a skier with
     * the specified skill level.
     * <p>
     * Formula:
     * {@code ceil(length / 8 * Mdiff * Msurf * (1 + 2 * gradient) * Mskill)}.
     * </p>
     *
     * @param slope the slope to descend; must not be null.
     * @param skill the skier's skill level; must not be null.
     * @return descent time in seconds (always &ge; 1).
     */
    public static int calcSlopeTimeSeconds(final SkiSlope slope, final Skill skill) {
        final double diffMod = getDifficultyMod(slope.getDifficulty());
        final double surfMod = getSurfaceMod(slope.getSurface());
        final double skillMod = getSkillMod(skill);
        final double gradient = slope.getGradient();
        final double raw = (slope.getLength() / BASE_SPEED)
                * diffMod * surfMod * (GRADIENT_OFFSET + GRADIENT_MULTIPLIER * gradient) * skillMod;
        return (int) Math.ceil(raw);
    }

    /**
     * Computes the second-from-midnight at which the skier arrives at the top
     * of the given lift, given they arrive at the base at
     * {@code currentTimeSec}. Returns {@code -1} if the lift cannot be boarded
     * (already closed or the skier cannot reach the top before closing).
     *
     * @param lift the lift to board; must not be null.
     * @param currentTimeSec the skier's current time in seconds from midnight.
     * @return arrival time at the top in seconds from midnight, or {@code -1}.
     */
    public static int calcLiftArrivalSeconds(final Lift lift, final int currentTimeSec) {
        final int boardTime = currentTimeSec + lift.getQueueTime();
        if (boardTime > lift.getEndTime()) {
            return INVALID_TIME;
        }
        final int effectiveBoardTime = Math.max(boardTime, lift.getStartTime());
        if (effectiveBoardTime > lift.getEndTime()) {
            return INVALID_TIME;
        }
        return effectiveBoardTime + lift.getDuration();
    }

    // ---- Private modifier helpers ----
    private static double getDifficultyMod(final Difficulty difficulty) {
        switch (difficulty) {
            case RED:
                return MOD_RED;
            case BLACK:
                return MOD_BLACK;
            default:
                return MOD_BLUE;
        }
    }

    private static double getSurfaceMod(final Surface surface) {
        switch (surface) {
            case BUMPY:
                return MOD_BUMPY;
            case ICY:
                return MOD_ICY;
            default:
                return MOD_REGULAR;
        }
    }

    private static double getSkillMod(final Skill skill) {
        switch (skill) {
            case BEGINNER:
                return MOD_BEGINNER;
            case INTERMEDIATE:
                return MOD_INTERMEDIATE;
            default:
                return MOD_EXPERT;
        }
    }
}
