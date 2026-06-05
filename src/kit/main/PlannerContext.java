package kit.main;

import java.util.List;

import kit.exception.InvalidParameterException;
import kit.logic.RoutePlanner;
import kit.logic.TimeCalculator;
import kit.model.Lift;
import kit.model.Route;
import kit.model.SkiArea;
import kit.model.SkiNode;
import kit.model.SkierProfile;

/**
 * Holds the complete mutable runtime state of the ski route planner.
 *
 * @author uiumq
 */
public class PlannerContext {

    /**
     * Index representing the first step or node in a route.
     */
    private static final int FIRST_INDEX = 0;

    /**
     * Index representing the second step or node in a route.
     */
    private static final int SECOND_INDEX = 1;

    /**
     * Default initial value for time properties.
     */
    private static final int DEFAULT_TIME = 0;

    /**
     * The threshold below which time values are considered invalid.
     */
    private static final int MIN_VALID_TIME = 0;

    /**
     * The currently loaded ski area, or {@code null} if none.
     */
    private SkiArea skiArea;

    /**
     * The skier's persistent profile (skill, goal, preferences).
     */
    private final SkierProfile profile;

    /**
     * The currently active route, or {@code null} if none.
     */
    private Route activeRoute;

    /**
     * Index of the next node to be shown by {@code next}.
     */
    private int currentStepIndex;

    /**
     * The skier's current time in seconds from midnight.
     */
    private int currentTimeSec;

    /**
     * The planned end time of the route in seconds from midnight.
     */
    private int planEndTimeSec;

    /**
     * True only after {@code next} printed a node id.
     */
    private boolean lastCommandWasNext;

    /**
     * The most recently taken transit lift, or {@code null} if no transit has
     * been taken yet in the current route. Used by the alternative command to
     * find the replan start when the current node is a slope.
     */
    private Lift lastTransitLift;

    /**
     * The most recently taken lift (transit or non-transit), or {@code null} if
     * no lift has been taken yet in the current route. Used as the replan start
     * point for dynamic replanning.
     */
    private Lift lastTakenLift;

    /**
     * The time in seconds from midnight when {@code lastTakenLift} was arrived
     * at (lift top after ride). Valid whenever {@code lastTakenLift} is
     * non-null.
     */
    private int lastTakenLiftTimeSec;

    /**
     * Constructs a PlannerContext with a fresh skier profile and no active
     * state.
     */
    public PlannerContext() {
        this.profile = new SkierProfile();
        this.currentTimeSec = DEFAULT_TIME;
        this.currentStepIndex = FIRST_INDEX;
        this.lastCommandWasNext = false;
    }

    /**
     * Returns the currently loaded ski area.
     *
     * @return the loaded {@link SkiArea}, or {@code null}.
     */
    public SkiArea getSkiArea() {
        return skiArea;
    }

    /**
     * Sets a new ski area and aborts any currently active route.
     *
     * @param area the new ski area; must not be null.
     */
    public void setSkiArea(final SkiArea area) {
        this.skiArea = area;
        clearRoute();
    }

    /**
     * Returns the skier's profile.
     *
     * @return the {@link SkierProfile}.
     */
    public SkierProfile getProfile() {
        return profile;
    }

    /**
     * Returns whether a route is currently active.
     *
     * @return {@code true} if a route has been planned and not yet finished.
     */
    public boolean hasActiveRoute() {
        return activeRoute != null;
    }

    /**
     * Returns the active route.
     *
     * @return the current {@link Route}, or {@code null}.
     */
    public Route getActiveRoute() {
        return activeRoute;
    }

    /**
     * Sets a new active route and resets navigation state.
     *
     * @param route the newly planned route.
     * @param startSec start time in seconds from midnight.
     * @param endSec end time in seconds from midnight.
     */
    public void setActiveRoute(final Route route,
            final int startSec, final int endSec) {
        this.activeRoute = route;
        this.currentStepIndex = FIRST_INDEX;
        this.currentTimeSec = startSec;
        this.planEndTimeSec = endSec;
        this.lastCommandWasNext = false;
        this.lastTransitLift = null;
        this.lastTakenLift = null;
        this.lastTakenLiftTimeSec = DEFAULT_TIME;
    }

    /**
     * Replaces the active route without resetting the clock. Used by
     * {@code alternative} to replan from the current position.
     *
     * @param route the new route; must not be null.
     */
    public void replaceActiveRoute(final Route route) {
        this.activeRoute = route;
        this.currentStepIndex = FIRST_INDEX;
        this.lastCommandWasNext = false;
        this.lastTransitLift = null;
        this.lastTakenLift = null;
        this.lastTakenLiftTimeSec = DEFAULT_TIME;
    }

    /**
     * Clears the active route, resetting all navigation state.
     */
    public void clearRoute() {
        this.activeRoute = null;
        this.currentStepIndex = FIRST_INDEX;
        this.lastCommandWasNext = false;
        this.lastTransitLift = null;
        this.lastTakenLift = null;
        this.lastTakenLiftTimeSec = DEFAULT_TIME;
    }

    /**
     * Returns the current step index.
     *
     * @return step index.
     */
    public int getCurrentStepIndex() {
        return currentStepIndex;
    }

    /**
     * Returns the skier's current time in seconds from midnight.
     *
     * @return current time in seconds.
     */
    public int getCurrentTimeSec() {
        return currentTimeSec;
    }

    /**
     * Returns the planned route end time in seconds from midnight.
     *
     * @return end time in seconds.
     */
    public int getPlanEndTimeSec() {
        return planEndTimeSec;
    }

    /**
     * Advances the step index by one and updates the current time. If the node
     * just taken is a transit lift, records it as the last known transit
     * position for dynamic replanning.
     *
     * @param newTimeSec the new current time after completing this step.
     */
    public void advanceStep(final int newTimeSec) {
        if (activeRoute != null) {
            final SkiNode taken = activeRoute.getNodeAt(currentStepIndex);
            if (taken instanceof Lift) {
                this.lastTakenLift = (Lift) taken;
                this.lastTakenLiftTimeSec = newTimeSec;
                if (((Lift) taken).isTransitStation()) {
                    this.lastTransitLift = (Lift) taken;
                }
            }
        }
        this.currentStepIndex++;
        this.currentTimeSec = newTimeSec;
    }

    /**
     * Returns the most recently taken transit lift, or {@code null}.
     *
     * @return the last transit lift, or {@code null}.
     */
    public Lift getLastTransitLift() {
        return lastTransitLift;
    }

    /**
     * Returns whether the last command was a {@code next} that printed a node
     * id.
     *
     * @return {@code true} if the flag is set.
     */
    public boolean isLastCommandWasNext() {
        return lastCommandWasNext;
    }

    /**
     * Sets the lastCommandWasNext flag.
     *
     * @param value the new flag value.
     */
    public void setLastCommandWasNext(final boolean value) {
        this.lastCommandWasNext = value;
    }

    /**
     * Re-plans the active route from the current position and time. Replaces
     * the active route if successful; clears it if no route found. Does nothing
     * when no route is active.
     *
     * @throws InvalidParameterException if planning fails structurally.
     */
    public void replanIfActive() throws InvalidParameterException {
        if (activeRoute == null) {
            return;
        }
// Find the transit lift to replan from. If the skier has already
// taken at least one transit lift in this route, use that recorded
// transit and its arrival time (already post-ride). Otherwise use
// the route's start node (step 0) with the plan start time.
        final Lift startLift;
        final int dfsStartTime;
        if (lastTakenLift != null) {
            startLift = lastTakenLift;
            dfsStartTime = lastTakenLiftTimeSec;
        } else {
            final List<SkiNode> path = activeRoute.getPath();
            final SkiNode startNode = path.get(FIRST_INDEX);
            if (!(startNode instanceof Lift)) {
                clearRoute();
                return;
            }
            startLift = (Lift) startNode;
            final int t = TimeCalculator.calcLiftArrivalSeconds(
                    startLift, currentTimeSec);
            if (t < MIN_VALID_TIME) {
                clearRoute();
                return;
            }
            dfsStartTime = t;
        }
        final Route newRoute = RoutePlanner.plan(
                profile, startLift, dfsStartTime, planEndTimeSec, null);
        if (newRoute != null) {
            this.activeRoute = newRoute;
            this.currentStepIndex = lastTakenLift != null ? SECOND_INDEX : FIRST_INDEX;
        } else {
            clearRoute();
        }
    }
}