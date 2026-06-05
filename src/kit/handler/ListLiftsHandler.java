package kit.handler;

import java.util.Collection;

import kit.exception.IllegalMoveException;
import kit.exception.InvalidParameterException;
import kit.exception.SkiException;
import kit.io.Output;
import kit.main.PlannerContext;
import kit.model.Lift;
import kit.model.SkiNode;

/**
 * Handles the {@code list lifts} command.
 * <p>
 * Prints all lifts in the loaded ski area sorted ascending by identifier. Each
 * lift is printed on one line:
 * {@code <id> <TYPE> HH:MM HH:MM <duration_minutes> <queue_minutes> [TRANSIT]}
 * </p>
 *
 * @author uiumq
 */
public class ListLiftsHandler implements CommandHandler {

    /**
     * Divisor to convert seconds back to minutes for display.
     */
    private static final int SECONDS_TO_MINUTES = 60;

    /**
     * Expected number of arguments for the list lifts command.
     */
    private static final int EXPECTED_ARGS_LENGTH = 0;

    /**
     * Error message for incorrect usage.
     */
    private static final String MSG_USAGE = "usage: list lifts";

    /**
     * Error message when no ski area is loaded.
     */
    private static final String MSG_NO_AREA = "no ski area loaded";

    /**
     * Space separator for output formatting.
     */
    private static final String SPACE = " ";

    /**
     * Suffix appended for transit stations.
     */
    private static final String TRANSIT_SUFFIX = " TRANSIT";

    /**
     * Executes the list lifts command.
     *
     * @param args must be empty (no arguments expected).
     * @param context the current planner state.
     * @throws SkiException if no ski area is loaded.
     */
    @Override
    public void execute(final String[] args,
            final PlannerContext context) throws SkiException {
        if (args.length > EXPECTED_ARGS_LENGTH) {
            throw new InvalidParameterException(MSG_USAGE);
        }
        if (context.getSkiArea() == null) {
            throw new IllegalMoveException(MSG_NO_AREA);
        }
        final Collection<SkiNode> nodes
                = context.getSkiArea().getAllNodes().values();
        for (final SkiNode node : nodes) {
            if (!(node instanceof Lift)) {
                continue;
            }
            final Lift lift = (Lift) node;
            final StringBuilder sb = new StringBuilder();
            sb.append(lift.getId()).append(SPACE)
                    .append(lift.getType()).append(SPACE)
                    .append(Output.formatTime(lift.getStartTime())).append(SPACE)
                    .append(Output.formatTime(lift.getEndTime())).append(SPACE)
                    .append(lift.getDuration() / SECONDS_TO_MINUTES).append(SPACE)
                    .append(lift.getQueueTime() / SECONDS_TO_MINUTES);
            if (lift.isTransitStation()) {
                sb.append(TRANSIT_SUFFIX);
            }
            Output.printMessage(sb.toString());
        }
    }
}
