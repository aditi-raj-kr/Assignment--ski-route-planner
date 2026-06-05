package kit.handler;

import kit.exception.IllegalMoveException;
import kit.exception.InvalidParameterException;
import kit.exception.SkiException;
import kit.io.Output;
import kit.logic.RoutePlanner;
import kit.main.PlannerContext;
import kit.model.Lift;
import kit.model.Route;
import kit.model.SkiNode;

/**
 * Handles the {@code alternative} command.
 * <p>
 * Finds an alternative route from the skier's current position that avoids the
 * segment announced by the most recent {@code next} command. Always prints
 * either {@code avoided <id>} or {@code no alternative found}; never throws an
 * exception for a missing alternative.
 * </p>
 *
 * @author uiumq
 */
public class AlternativeHandler implements CommandHandler {

    /**
     * Expected number of arguments for the alternative command.
     */
    private static final int EXPECTED_ARGS_LENGTH = 0;

    /**
     * Minimum number of steps that must have been taken.
     */
    private static final int MIN_REQUIRED_STEPS = 1;

    /**
     * Offset to subtract from the step index to find the previous step.
     */
    private static final int PREVIOUS_STEP_OFFSET = 1;

    /**
     * Error message for incorrect usage.
     */
    private static final String MSG_USAGE = "usage: alternative";

    /**
     * Error message when no active route is present.
     */
    private static final String MSG_NO_ROUTE = "no active route";

    /**
     * Error message when next was not called prior.
     */
    private static final String MSG_NEXT_REQUIRED = "alternative requires next to have been called first";

    /**
     * Error message when no steps have been taken.
     */
    private static final String MSG_STEP_REQUIRED = "alternative requires at least one step taken";

    /**
     * Message printed when no alternative route can be found.
     */
    private static final String MSG_NO_ALTERNATIVE = "no alternative found";

    /**
     * Prefix for the message printed when an alternative route successfully avoids a node.
     */
    private static final String MSG_AVOIDED_PREFIX = "avoided ";

    /**
     * Executes the alternative command.
     *
     * @param args ignored (no arguments expected).
     * @param context the current planner state.
     * @throws SkiException if preconditions are not met (no route, next not last, etc.).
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
        if (!context.isLastCommandWasNext()) {
            throw new IllegalMoveException(MSG_NEXT_REQUIRED);
        }
        final int stepIndex = context.getCurrentStepIndex();
        if (stepIndex < MIN_REQUIRED_STEPS) {
            throw new IllegalMoveException(MSG_STEP_REQUIRED);
        }
        final String avoidId
                = context.getActiveRoute().getNodeAt(stepIndex).getId();
        final SkiNode fromNode
                = context.getActiveRoute().getNodeAt(stepIndex - PREVIOUS_STEP_OFFSET);
        context.setLastCommandWasNext(false);
        final Lift fromLift;
        if (fromNode instanceof Lift) {
            fromLift = (Lift) fromNode;
        } else {
            fromLift = context.getLastTransitLift();
        }
        if (fromLift == null) {
            Output.printMessage(MSG_NO_ALTERNATIVE);
            return;
        }
        final Route newRoute = findAlternative(context, fromLift, avoidId);
        if (newRoute == null) {
            Output.printMessage(MSG_NO_ALTERNATIVE);
        } else {
            context.replaceActiveRoute(newRoute);
            context.advanceStep(context.getCurrentTimeSec());
            Output.printMessage(MSG_AVOIDED_PREFIX + avoidId);
        }
    }

    /**
     * Attempts to plan a route from {@code fromLift} avoiding {@code avoidId}
     * as the first hop.
     *
     * @param context the planner context.
     * @param fromLift the lift to start replanning from.
     * @param avoidId the node id to exclude as the first hop.
     * @return a new Route, or {@code null} if none found.
     * @throws InvalidParameterException (propagated from planner).
     */
    private static Route findAlternative(final PlannerContext context,
            final Lift fromLift, final String avoidId)
            throws InvalidParameterException {
        return RoutePlanner.plan(
                context.getProfile(), fromLift,
                context.getCurrentTimeSec(), context.getPlanEndTimeSec(), avoidId);
    }
}
