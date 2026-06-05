package kit.handler;

import kit.exception.IllegalMoveException;
import kit.exception.InvalidParameterException;
import kit.exception.SkiException;
import kit.logic.TimeCalculator;
import kit.main.PlannerContext;
import kit.model.Lift;
import kit.model.SkiNode;
import kit.model.SkiSlope;

/**
 * Handles the {@code take} command.
 * <p>
 * Traverses the current segment of the active route (the node most recently
 * announced by {@code next}), advances the step index, and updates the internal
 * clock. Produces <em>no output</em>.
 * </p>
 *
 * @author uiumq
 */
public class TakeHandler implements CommandHandler {

    /**
     * Expected number of arguments for the take command.
     */
    private static final int EXPECTED_ARGS_LENGTH = 0;

    /**
     * Error message for incorrect usage.
     */
    private static final String MSG_USAGE = "usage: take";

    /**
     * Error message when no active route is present.
     */
    private static final String MSG_NO_ROUTE = "no active route";

    /**
     * Error message when next was not called prior to take.
     */
    private static final String MSG_NEXT_REQUIRED = "take requires next to have been called first";

    /**
     * The threshold below which time values are considered invalid.
     */
    private static final int MIN_VALID_TIME = 0;

    /**
     * Prefix for the error message when a lift is not operational.
     */
    private static final String MSG_LIFT_NOT_OPERATIONAL = "lift not operational at current time: ";

    /**
     * Executes the take command.
     *
     * @param args ignored (no arguments expected).
     * @param context the current planner state.
     * @throws SkiException if no active route or {@code next} was not the last command.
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
        final SkiNode node = context.getActiveRoute().getNodeAt(stepIndex);
        final int newTime = calcArrival(node, context);
        context.advanceStep(newTime);
        context.setLastCommandWasNext(false);
    }

    /**
     * Calculates the arrival time after traversing the given node.
     *
     * @param node the node to traverse (Lift or SkiSlope).
     * @param context the planner context (for current time and skill).
     * @return the new time in seconds from midnight after traversal.
     * @throws IllegalMoveException if a lift cannot be boarded at the current time.
     */
    private static int calcArrival(final SkiNode node,
            final PlannerContext context) throws IllegalMoveException {
        if (node instanceof Lift) {
            final int arrival = TimeCalculator.calcLiftArrivalSeconds(
                    (Lift) node, context.getCurrentTimeSec());
            if (arrival < MIN_VALID_TIME) {
                throw new IllegalMoveException(MSG_LIFT_NOT_OPERATIONAL + node.getId());
            }
            return arrival;
        }
        final int slopeTime = TimeCalculator.calcSlopeTimeSeconds(
                (SkiSlope) node, context.getProfile().getSkill());
        return context.getCurrentTimeSec() + slopeTime;
    }
}