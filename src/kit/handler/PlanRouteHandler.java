package kit.handler;

import kit.exception.IllegalMoveException;
import kit.exception.InvalidParameterException;
import kit.exception.SkiException;
import kit.io.Output;
import kit.logic.RoutePlanner;
import kit.logic.TimeCalculator;
import kit.main.PlannerContext;
import kit.model.Lift;
import kit.model.Route;
import kit.model.SkiNode;

/**
 * Handles the {@code plan <id> <time> <time>} command.
 * <p>
 * Plans an optimal route starting and ending at the named TRANSIT lift within
 * the given time window. Preconditions: a ski area is loaded, skill and goal
 * have been set, no route is currently active, and {@code t_end > t_start}.
 * </p>
 *
 * @author uiumq
 */
public class PlanRouteHandler implements CommandHandler {

    /**
     * Seconds per hour.
     */
    private static final int SECONDS_PER_HOUR = 3600;
    /**
     * Seconds per minute.
     */
    private static final int SECONDS_PER_MINUTE = 60;

    /**
     * Expected number of arguments for the plan command.
     */
    private static final int EXPECTED_ARGS_LENGTH = 3;

    /**
     * Index of the node ID argument.
     */
    private static final int ARG_INDEX_ID = 0;

    /**
     * Index of the start time argument.
     */
    private static final int ARG_INDEX_START = 1;

    /**
     * Index of the end time argument.
     */
    private static final int ARG_INDEX_END = 2;

    /**
     * Error message for incorrect usage.
     */
    private static final String MSG_USAGE = "usage: plan <id> <HH:MM> <HH:MM>";

    /**
     * Error message for invalid time range.
     */
    private static final String MSG_INVALID_TIME_RANGE = "end time must be after start time";

    /**
     * Error message for invalid transit station.
     */
    private static final String MSG_INVALID_TRANSIT = "not a valid transit station: ";

    /**
     * Minimum valid time value.
     */
    private static final int MIN_VALID_TIME = 0;

    /**
     * Message when no route is found.
     */
    private static final String MSG_NO_ROUTE = "no route found within the given time window";

    /**
     * Minimum number of nodes for a valid route.
     */
    private static final int MIN_ROUTE_SIZE = 2;

    /**
     * Success message when a route is planned.
     */
    private static final String MSG_ROUTE_PLANNED = "route planned";

    /**
     * Error message when no ski area is loaded.
     */
    private static final String MSG_NO_AREA = "no ski area loaded";

    /**
     * Error message when skill level is not set.
     */
    private static final String MSG_NO_SKILL = "skill level not set";

    /**
     * Error message when goal is not set.
     */
    private static final String MSG_NO_GOAL = "goal not set";

    /**
     * Error message when a route is already active.
     */
    private static final String MSG_ROUTE_ACTIVE = "a route is already active";

    /**
     * Time separator character.
     */
    private static final String TIME_SEPARATOR = ":";

    /**
     * Expected number of parts when splitting a time string.
     */
    private static final int EXPECTED_TIME_PARTS = 2;

    /**
     * Error message prefix for invalid time format.
     */
    private static final String MSG_INVALID_TIME_FORMAT = "invalid time format: ";

    /**
     * Index of hours in the parsed time array.
     */
    private static final int INDEX_HOURS = 0;

    /**
     * Index of minutes in the parsed time array.
     */
    private static final int INDEX_MINUTES = 1;

    /**
     * Minimum valid hours.
     */
    private static final int MIN_HOURS = 0;

    /**
     * Maximum valid hours.
     */
    private static final int MAX_HOURS = 23;

    /**
     * Minimum valid minutes.
     */
    private static final int MIN_MINUTES = 0;

    /**
     * Maximum valid minutes.
     */
    private static final int MAX_MINUTES = 59;

    /**
     * Error message for invalid hours.
     */
    private static final String MSG_INVALID_HOURS = "invalid time (hours out of range 0-23): ";

    /**
     * Error message for invalid minutes.
     */
    private static final String MSG_INVALID_MINUTES = "invalid time (minutes out of range 0-59): ";

    /**
     * Executes the plan command.
     *
     * @param args must contain exactly three elements: transit id, start time (HH:MM), end time (HH:MM).
     * @param context the current planner state.
     * @throws SkiException if any precondition is violated or no route found.
     */
    @Override
    public void execute(final String[] args,
            final PlannerContext context) throws SkiException {
        if (args.length < EXPECTED_ARGS_LENGTH) {
            throw new InvalidParameterException(MSG_USAGE);
        }
        if (args.length > EXPECTED_ARGS_LENGTH) {
            throw new InvalidParameterException(MSG_USAGE);
        }
        checkPreconditions(context);
        final String nodeId = args[ARG_INDEX_ID];
        final int startSec = parseTime(args[ARG_INDEX_START]);
        final int endSec = parseTime(args[ARG_INDEX_END]);
        if (endSec <= startSec) {
            throw new InvalidParameterException(MSG_INVALID_TIME_RANGE);
        }
        final SkiNode node = context.getSkiArea().getNode(nodeId);
        if (node == null || !(node instanceof Lift)
                || !((Lift) node).isTransitStation()) {
            throw new InvalidParameterException(MSG_INVALID_TRANSIT + nodeId);
        }
        final Lift startLift = (Lift) node;
        final int dfsStartTime =
            TimeCalculator.calcLiftArrivalSeconds(
                startLift, startSec);
        if (dfsStartTime < MIN_VALID_TIME) {
            throw new IllegalMoveException(MSG_NO_ROUTE);
        }        
        final Route route = RoutePlanner.plan(
                context.getProfile(), startLift, dfsStartTime, endSec, null);
        if (route == null || route.size() < MIN_ROUTE_SIZE) {
            throw new IllegalMoveException(MSG_NO_ROUTE);
        }
        context.setActiveRoute(route, startSec, endSec);
        Output.printMessage(MSG_ROUTE_PLANNED);
    }

    /**
     * Checks all preconditions for the plan command.
     *
     * @param context the planner context.
     * @throws SkiException if any precondition is violated.
     */
    private static void checkPreconditions(
            final PlannerContext context) throws SkiException {
        if (context.getSkiArea() == null) {
            throw new IllegalMoveException(MSG_NO_AREA);
        }
        if (!context.getProfile().isSkillSet()) {
            throw new IllegalMoveException(MSG_NO_SKILL);
        }
        if (!context.getProfile().isGoalSet()) {
            throw new IllegalMoveException(MSG_NO_GOAL);
        }
        if (context.hasActiveRoute()) {
            throw new IllegalMoveException(MSG_ROUTE_ACTIVE);
        }
    }

    /**
     * Parses a {@code HH:MM} string into seconds from midnight.
     *
     * @param hhMm the time string in HH:MM format.
     * @return total seconds from midnight.
     * @throws InvalidParameterException if the format is invalid.
     */
    private static int parseTime(final String hhMm)
            throws InvalidParameterException {
        final String[] parts = hhMm.split(TIME_SEPARATOR);
        if (parts.length != EXPECTED_TIME_PARTS) {
            throw new InvalidParameterException(MSG_INVALID_TIME_FORMAT + hhMm);
        }
        try {
            final int hours = Integer.parseInt(parts[INDEX_HOURS]);
            final int minutes = Integer.parseInt(parts[INDEX_MINUTES]);
            if (hours < MIN_HOURS || hours > MAX_HOURS) {
                throw new InvalidParameterException(MSG_INVALID_HOURS + hhMm);
            }
            if (minutes < MIN_MINUTES || minutes > MAX_MINUTES) {
                throw new InvalidParameterException(MSG_INVALID_MINUTES + hhMm);
            }
            return hours * SECONDS_PER_HOUR + minutes * SECONDS_PER_MINUTE;
        } catch (NumberFormatException e) {
            throw new InvalidParameterException(MSG_INVALID_TIME_FORMAT + hhMm);
        }
    }
}
