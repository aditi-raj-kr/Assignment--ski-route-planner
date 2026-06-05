package kit.logic;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import kit.model.Lift;
import kit.model.Route;
import kit.model.SkiNode;
import kit.model.SkiSlope;
import kit.model.SkierProfile;

/**
 * Finds the optimal ski route from a transit station back to a transit station
 * using depth-first search with time-based pruning.
 * <p>
 * Nodes may be visited multiple times within a single route to allow multi-lap
 * skiing. Termination is ensured by lift closing times and the plan end-time
 * bound. A route is recorded whenever the DFS reaches any transit station (path
 * size &gt; 1) within the time window. The best route according to
 * {@link RouteEvaluator#isBetter} is returned.
 * </p>
 *
 * @author uiumq
 */
public final class RoutePlanner {

    /**
     * Exception message for utility class instantiation.
     */
    private static final String UTILITY_CLASS_MSG = "Utility class.";

    /**
     * Integer value zero.
     */
    private static final int ZERO = 0;

    /**
     * Index of the first element.
     */
    private static final int FIRST_INDEX = 0;

    /**
     * Offset to access the last element.
     */
    private static final int LAST_INDEX_OFFSET = 1;

    /**
     * Offset to access the second to last element.
     */
    private static final int SECOND_TO_LAST_OFFSET = 2;

    /**
     * Offset to access the third to last element.
     */
    private static final int THIRD_TO_LAST_OFFSET = 3;

    /**
     * Minimum path size indicating the first hop.
     */
    private static final int MIN_HOP_SIZE = 1;

    /**
     * Minimum path size to access the previous node.
     */
    private static final int PREV_NODE_MIN_SIZE = 2;

    /**
     * Value indicating an invalid time or unreachable node.
     */
    private static final int INVALID_TIME = -1;

    /**
     * Private constructor: utility class, not instantiable.
     */
    private RoutePlanner() {
        throw new UnsupportedOperationException(UTILITY_CLASS_MSG);
    }

    /**
     * Immutable search context bundling the state shared across all DFS
     * recursion levels to keep each helper's parameter count within limits.
     */
    private static final class DfsContext {

        /**
         * Upper bound for arrival time at any transit station.
         */
        final int endTimeSec;

        /**
         * The skier profile driving route evaluation.
         */
        final SkierProfile profile;

        /**
         * First-hop node ID to skip, or {@code null}.
         */
        final String avoidFirstId;

        /**
         * Single-element array holding the best route found so far.
         */
        final Route[] bestHolder;

        /**
         * Constructs a new search context.
         *
         * @param endTimeSec upper bound for arrival time.
         * @param profile the skier profile.
         * @param avoidFirstId first-hop node ID to skip, or {@code null}.
         * @param bestHolder single-element array for the best route.
         */
        DfsContext(final int endTimeSec, final SkierProfile profile,
                final String avoidFirstId, final Route[] bestHolder) {
            this.endTimeSec = endTimeSec;
            this.profile = profile;
            this.avoidFirstId = avoidFirstId;
            this.bestHolder = bestHolder;
        }
    }

    /**
     * Plans the optimal route from {@code startTransit} starting at
     * {@code startTimeSec} seconds from midnight.
     * <p>
     * If {@code avoidFirstId} is non-null, the node with that identifier is
     * skipped as the very first hop from the start transit (used by the
     * {@code alternative} command).
     * </p>
     *
     * @param profile the skier profile (skill, goal, preferences); must not be null.
     * @param startTransit the transit station to depart from; must not be null.
     * @param startTimeSec the departure time in seconds from midnight.
     * @param avoidFirstId identifier of the first-hop node to skip, or {@code null}.
     * @return the best route found, or {@code null} if none exists.
     */
    public static Route plan(final SkierProfile profile, final Lift startTransit,
            final int startTimeSec, final String avoidFirstId) {
        return plan(profile, startTransit, startTimeSec, Integer.MAX_VALUE, avoidFirstId);
    }

    /**
     * Plans the optimal route within an explicit end-time bound.
     *
     * @param profile the skier profile; must not be null.
     * @param startTransit the transit station to depart from; must not be null.
     * @param startTimeSec the departure time in seconds from midnight.
     * @param endTimeSec the latest arrival time at the final transit (exclusive).
     * @param avoidFirstId identifier of the first-hop node to skip, or {@code null}.
     * @return the best route found, or {@code null} if none exists.
     */
    public static Route plan(final SkierProfile profile, final Lift startTransit,
            final int startTimeSec, final int endTimeSec,
            final String avoidFirstId) {
        final List<SkiNode> path = new ArrayList<>();
        final Set<String> visited = new HashSet<>();
        final DfsContext ctx = new DfsContext(
                endTimeSec, profile, avoidFirstId, new Route[]{null});
        path.add(startTransit);
        dfs(path, visited, startTimeSec, ctx);
        return ctx.bestHolder[FIRST_INDEX];
    }

    /**
     * Recursive DFS step. Explores outgoing neighbours of the last node in
     * {@code path}, recording complete routes and updating
     * {@code ctx.bestHolder}.
     *
     * @param path current path being built (mutable, restored after recursion).
     * @param visited set of node IDs already in the current path.
     * @param timeSec arrival time at the current (last) node in seconds.
     * @param ctx shared search context.
     */
    private static void dfs(final List<SkiNode> path, final Set<String> visited,
            final int timeSec, final DfsContext ctx) {
        final SkiNode current = path.get(path.size() - LAST_INDEX_OFFSET);
        final boolean isFirstHop = path.size() == MIN_HOP_SIZE;
        for (final SkiNode neighbour : current.getOutgoing()) {
            if (visited.contains(neighbour.getId())) {
                continue;
            }
            if (isFirstHop && ctx.avoidFirstId != null
                    && neighbour.getId().equals(ctx.avoidFirstId)) {
                continue;
            }
            path.add(neighbour);
            if (neighbour.isTransitStation()) {
                final int topArrival
                        = calcArrivalTime(neighbour, timeSec, ctx.profile);
                visitTransit(path, timeSec, topArrival, ctx);
            } else {
                final int newTime
                        = calcArrivalTime(neighbour, timeSec, ctx.profile);
                if (newTime >= ZERO) {
                    if (neighbour instanceof Lift) {
                        visitLift(path, visited, (Lift) neighbour, newTime, ctx);
                    } else {
                        dfs(path, visited, newTime, ctx);
                    }
                }
            }
            path.remove(path.size() - LAST_INDEX_OFFSET);
        }
    }

    /**
     * Handles a transit-station neighbour: records the route if within the time
     * window, then continues exploring with a fresh visited set.
     *
     * @param path current DFS path (transit neighbour already appended).
     * @param timeSec arrival time at the transit base (before boarding).
     * @param newTime arrival time after the lift ride completes.
     * @param ctx shared search context.
     */
    private static void visitTransit(final List<SkiNode> path,
            final int timeSec, final int topArrival, final DfsContext ctx) {
        final SkiNode startNode = path.get(FIRST_INDEX);
        final SkiNode endNode = path.get(path.size() - LAST_INDEX_OFFSET);
        final boolean isValidEnd = !startNode.isTransitStation()
                || endNode.getId().equals(startNode.getId());
        if (isValidEnd && timeSec <= ctx.endTimeSec) {
            updateBest(path, ctx.profile, ctx.bestHolder);
        }
        if (topArrival > ZERO && topArrival <= ctx.endTimeSec) {
            dfs(path, new HashSet<>(), topArrival, ctx);
        }
    }

    /**
     * Handles a non-transit lift neighbour. When arrived from a slope and a
     * loop is detected, delegates to {@link #visitLoopingLift}. When arrived
     * from a slope without a loop, recurses freely (multi-lap allowed). When
     * arrived from a transit or another lift, adds the lift to {@code visited}
     * to prevent lift-chain cycles, then recurses.
     *
     * @param path current DFS path (lift already appended).
     * @param visited current visited set.
     * @param lift the non-transit lift being visited.
     * @param newTime arrival time at the lift top.
     * @param ctx shared search context.
     */
    private static void visitLift(final List<SkiNode> path,
            final Set<String> visited, final Lift lift,
            final int newTime, final DfsContext ctx) {
        final SkiNode prev = path.size() >= PREV_NODE_MIN_SIZE ? path.get(path.size() - SECOND_TO_LAST_OFFSET) : null;
        final boolean prevIsSlope = prev instanceof SkiSlope;
        if (prevIsSlope && isLooping(path, lift.getId(), prev.getId())) {
            visited.add(lift.getId());
            visitLoopingLift(path, visited, prev, lift, newTime, ctx);
            visited.remove(lift.getId());
        } else if (prevIsSlope) {
            dfs(path, visited, newTime, ctx);
        } else {
            if (!visited.contains(lift.getId())) {
                visited.add(lift.getId());
                dfs(path, visited, newTime, ctx);
                visited.remove(lift.getId());
            }
        }
    }

    /**
     * Enumerates all valid additional lap counts (maxLaps down to 0) for a
     * detected slope-lift loop, recursing once per count. The lift is already
     * in {@code visited} (added by {@code visitLift}), which prevents re-entry
     * from any slope while still allowing the incoming slope to exit via other
     * neighbours (e.g. to a transit station).
     *
     * @param path current DFS path (lift already appended).
     * @param visited current visited set (lift already present).
     * @param prev the incoming slope node preceding the lift.
     * @param lift the looping non-transit lift.
     * @param newTime arrival time at the lift top after the first loop.
     * @param ctx shared search context.
     */
    private static void visitLoopingLift(final List<SkiNode> path,
            final Set<String> visited, final SkiNode prev, final Lift lift,
            final int newTime, final DfsContext ctx) {
        final SkiSlope incomingSlope = (SkiSlope) prev;
        final int slopeTime = TimeCalculator.calcSlopeTimeSeconds(
                incomingSlope, ctx.profile.getSkill());
        final int cycleTime = lift.getQueueTime() + lift.getDuration() + slopeTime;
        final int maxLaps = cycleTime > ZERO ? (ctx.endTimeSec - newTime) / cycleTime : ZERO;
        for (int lap = maxLaps; lap >= ZERO; lap--) {
            final int lapTime = newTime + lap * cycleTime;
            for (int j = FIRST_INDEX; j < lap; j++) {
                path.add(prev);
                path.add(lift);
            }
            dfs(path, visited, lapTime, ctx);
            for (int j = FIRST_INDEX; j < lap; j++) {
                path.remove(path.size() - LAST_INDEX_OFFSET);
                path.remove(path.size() - LAST_INDEX_OFFSET);
            }
        }
    }

    /**
     * Returns {@code true} if the current transit segment (since the last
     * transit station) already contains a previous occurrence of the
     * {@code liftId} immediately preceded by a node with {@code incomingId}.
     *
     * @param path the current DFS path.
     * @param liftId the non-transit lift id being (re-)visited.
     * @param incomingId the slope id that precedes this lift visit.
     * @return {@code true} if a loop is detected within the current segment.
     */
    private static boolean isLooping(final List<SkiNode> path,
            final String liftId, final String incomingId) {
        int segmentStart = FIRST_INDEX;
        for (int i = path.size() - THIRD_TO_LAST_OFFSET; i >= FIRST_INDEX; i--) {
            if (path.get(i).isTransitStation()) {
                segmentStart = i + LAST_INDEX_OFFSET;
                break;
            }
        }
        for (int i = path.size() - THIRD_TO_LAST_OFFSET; i >= segmentStart + LAST_INDEX_OFFSET; i--) {
            if (path.get(i).getId().equals(liftId)
                    && path.get(i - LAST_INDEX_OFFSET).getId().equals(incomingId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Creates a route from the current path snapshot and updates
     * {@code bestHolder} if the new route is better.
     *
     * @param path the current path (including start and end transit).
     * @param profile the skier profile.
     * @param bestHolder single-element array holding the best route so far.
     */
    private static void updateBest(final List<SkiNode> path,
            final SkierProfile profile, final Route[] bestHolder) {
        final Route candidate = new Route(new ArrayList<>(path));
        if (bestHolder[FIRST_INDEX] == null
                || RouteEvaluator.isBetter(candidate, bestHolder[FIRST_INDEX], profile)) {
            bestHolder[FIRST_INDEX] = candidate;
        }
    }

    /**
     * Computes the arrival time in seconds at {@code node} given the skier
     * departs from the previous node at {@code currentTimeSec}.
     *
     * @param node the node to travel to.
     * @param currentTimeSec current time in seconds from midnight.
     * @param profile the skier profile (for skill modifier).
     * @return arrival time in seconds, or {@code -1} if the node is unreachable.
     */
    private static int calcArrivalTime(final SkiNode node,
            final int currentTimeSec, final SkierProfile profile) {
        if (node instanceof SkiSlope) {
            final SkiSlope slope = (SkiSlope) node;
            return currentTimeSec
                    + TimeCalculator.calcSlopeTimeSeconds(slope, profile.getSkill());
        }
        if (node instanceof Lift) {
            return TimeCalculator.calcLiftArrivalSeconds((Lift) node, currentTimeSec);
        }
        return INVALID_TIME;
    }
}
