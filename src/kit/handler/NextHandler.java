package kit.handler;

import kit.exception.IllegalMoveException;
import kit.exception.InvalidParameterException;
import kit.exception.SkiException;
import kit.io.Output;
import kit.main.PlannerContext;

/**
 * Handles the {@code next} command.
 * <p>
 * Outputs the identifier of the next lift or slope in the active route. If the
 * route is complete (the skier has returned to the final transit station),
 * prints {@code route finished!} and clears the route. Sets
 * {@code lastCommandWasNext} to {@code true} when a node id is printed, and to
 * {@code false} when printing route finished.
 * </p>
 *
 * @author uiumq
 */
public class NextHandler implements CommandHandler {

    /**
     * Expected number of arguments for the next command.
     */
    private static final int EXPECTED_ARGS_LENGTH = 0;

    /**
     * Error message for incorrect usage.
     */
    private static final String MSG_USAGE = "usage: next";

    /**
     * Error message when no active route is present.
     */
    private static final String MSG_NO_ROUTE = "no active route";

    /**
     * Message printed when the route is finished.
     */
    private static final String MSG_ROUTE_FINISHED = "route finished!";

    /**
     * Executes the next command.
     *
     * @param args ignored (no arguments expected).
     * @param context the current planner state.
     * @throws SkiException if no route is currently active.
     */
    @Override
    public void execute(final String[] args,
            final PlannerContext context) throws SkiException {
        if (args.length > EXPECTED_ARGS_LENGTH) {
            throw new InvalidParameterException(MSG_USAGE);
        }
        if (!context.hasActiveRoute()) {
            throw new IllegalMoveException(MSG_NO_ROUTE);
        }
        final int stepIndex = context.getCurrentStepIndex();
        if (context.getActiveRoute().isFinished(stepIndex)) {
            Output.printMessage(MSG_ROUTE_FINISHED);
            context.clearRoute();
            return;
        }
        final String nodeId
                = context.getActiveRoute().getNodeAt(stepIndex).getId();
        Output.printMessage(nodeId);
        context.setLastCommandWasNext(true);
    }
}
