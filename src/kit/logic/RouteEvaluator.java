package kit.logic;

import kit.model.Enums.Goal;
import kit.model.Route;
import kit.model.SkierProfile;
import kit.model.SkiNode;
import kit.model.SkiSlope;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Utility class for comparing and scoring planned routes.
 * <p>
 * Routes are ranked first by primary goal score, then by preference score, and
 * finally by the lexicographic order of the first node identifier.
 * </p>
 *
 * @author uiumq
 */
public final class RouteEvaluator {

    /**
     * Exception message for utility class instantiation.
     */
    private static final String UTILITY_CLASS_MSG = "Utility class.";

    /**
     * Value representing equality in a comparison.
     */
    private static final int COMPARISON_EQUAL = 0;

    /**
     * Initial value for calculating scores.
     */
    private static final int INITIAL_SCORE = 0;

    /**
     * Score increment for counting goals.
     */
    private static final int SCORE_INCREMENT = 1;

    /**
     * Starting index for loops.
     */
    private static final int START_INDEX = 0;

    /**
     * Offset used to exclude the final transit node from path size.
     */
    private static final int FINAL_NODE_OFFSET = 1;

    /**
     * Private constructor: utility class, not instantiable.
     */
    private RouteEvaluator() {
        throw new UnsupportedOperationException(UTILITY_CLASS_MSG);
    }

    /**
     * Returns {@code true} if {@code candidate} is strictly better than
     * {@code best} for the given skier profile.
     * <p>
     * Comparison order:
     * <ol>
     * <li>Higher primary goal score wins.</li>
     * <li>On tie: higher preference score wins.</li>
     * <li>On further tie: lexicographically smaller first-node ID wins.</li>
     * </ol>
     * </p>
     *
     * @param candidate the route to test; must not be null.
     * @param best the current best route; must not be null.
     * @param profile the skier profile providing goal and preferences; must not be null.
     * @return {@code true} if {@code candidate} outranks {@code best}.
     */
    public static boolean isBetter(final Route candidate, final Route best,
            final SkierProfile profile) {
        final int candPrimary = calcPrimaryScore(candidate, profile.getGoal());
        final int bestPrimary = calcPrimaryScore(best, profile.getGoal());
        if (candPrimary != bestPrimary) {
            return candPrimary > bestPrimary;
        }
        final int candPref = calcPreferenceScore(candidate, profile);
        final int bestPref = calcPreferenceScore(best, profile);
        if (candPref != bestPref) {
            return candPref > bestPref;
        }
        // final String candId = candidate.getPath().get(0).getId();
        // final String bestId = best.getPath().get(0).getId();
        // return candId.compareTo(bestId) < 0;
        return compareRoutesLexicographically(candidate, best) < COMPARISON_EQUAL;
    }

    /**
     * Computes the primary goal score for the given route.
     * <ul>
     * <li>ALTITUDE: sum of altitude differences over all slopes.</li>
     * <li>DISTANCE: sum of lengths over all slopes.</li>
     * <li>NUMBER: count of slope nodes in the path.</li>
     * <li>UNIQUE: count of distinct slope identifiers in the path.</li>
     * </ul>
     *
     * @param route the route to score; must not be null.
     * @param goal the optimization goal; must not be null.
     * @return the primary score (non-negative integer).
     */
    public static int calcPrimaryScore(final Route route, final Goal goal) {
        if (goal == Goal.UNIQUE) {
            return calcUniqueScore(route);
        }
        int score = INITIAL_SCORE;
        for (final SkiNode node : route.getPath()) {
            if (node instanceof SkiSlope) {
                final SkiSlope slope = (SkiSlope) node;
                switch (goal) {
                    case ALTITUDE:
                        score += slope.getAltitudeDifference();
                        break;
                    case DISTANCE:
                        score += slope.getLength();
                        break;
                    case NUMBER:
                        score += SCORE_INCREMENT;
                        break;
                    default:
                        break;
                }
            }
        }
        return score;
    }

    /**
     * Computes the preference score for the given route. For each slope node:
     * +1 per liked difficulty/surface, -1 per disliked.
     *
     * @param route the route to score; must not be null.
     * @param profile the skier profile; must not be null.
     * @return the preference score (may be negative).
     */
    public static int calcPreferenceScore(final Route route, final SkierProfile profile) {
        int score = INITIAL_SCORE;
        for (final SkiNode node : route.getPath()) {
            if (node instanceof SkiSlope) {
                final SkiSlope slope = (SkiSlope) node;
                if (profile.getLikedDifficulties().contains(slope.getDifficulty())) {
                    score++;
                } else if (profile.getDislikedDifficulties().contains(slope.getDifficulty())) {
                    score--;
                }
                if (profile.getLikedSurfaces().contains(slope.getSurface())) {
                    score++;
                } else if (profile.getDislikedSurfaces().contains(slope.getSurface())) {
                    score--;
                }
            }
        }
        return score;
    }

    /**
     * Compares two routes lexicographically based on their node identifiers.
     *
     * @param a the first route to compare.
     * @param b the second route to compare.
     * @return an integer
     */
    private static int compareRoutesLexicographically(final Route a, final Route b) {
        final List<SkiNode> pathA = a.getPath();
        final List<SkiNode> pathB = b.getPath();
        final int lenA = pathA.size() - FINAL_NODE_OFFSET;
        final int lenB = pathB.size() - FINAL_NODE_OFFSET;
        final int minLen = Math.min(lenA, lenB);
        for (int i = START_INDEX; i < minLen; i++) {
            final int cmp = pathA.get(i).getId().compareTo(pathB.get(i).getId());
            if (cmp != COMPARISON_EQUAL) {
                return cmp;
            }
        }
        return Integer.compare(lenA, lenB);
    }

    /**
     * Counts the number of distinct slope identifiers in the route path.
     *
     * @param route the route to inspect; must not be null.
     * @return count of unique slope IDs.
     */
    private static int calcUniqueScore(final Route route) {
        final Set<String> uniqueIds = new HashSet<>();
        for (final SkiNode node : route.getPath()) {
            if (node instanceof SkiSlope) {
                uniqueIds.add(node.getId());
            }
        }
        return uniqueIds.size();
    }
}
