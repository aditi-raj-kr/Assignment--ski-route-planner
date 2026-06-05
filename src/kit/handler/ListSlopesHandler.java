package kit.handler;

import kit.exception.IllegalMoveException;
import kit.exception.InvalidParameterException;
import kit.exception.SkiException;
import kit.io.Output;
import kit.main.PlannerContext;
import kit.model.SkiNode;
import kit.model.SkiSlope;

/**
 * Handles the {@code list slopes} command.
 * <p>
 * Prints all slopes in the loaded ski area sorted ascending by identifier. Each
 * slope is printed on one line:
 * {@code <id> <DIFFICULTY> <SURFACE> <length> <altitude>}
 * </p>
 *
 * @author uiumq
 */
public class ListSlopesHandler implements CommandHandler {

    /**
     * Expected number of arguments for the list slopes command.
     */
    private static final int EXPECTED_ARGS_LENGTH = 0;

    /**
     * Error message for incorrect usage.
     */
    private static final String MSG_USAGE = "usage: list slopes";

    /**
     * Error message when no ski area is loaded.
     */
    private static final String MSG_NO_AREA = "no ski area loaded";

    /**
     * Space separator for output formatting.
     */
    private static final String SPACE = " ";

    /**
     * Executes the list slopes command.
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
        for (final SkiNode node : context.getSkiArea().getAllNodes().values()) {
            if (!(node instanceof SkiSlope)) {
                continue;
            }
            final SkiSlope slope = (SkiSlope) node;
            final String line = slope.getId() + SPACE
                    + slope.getDifficulty() + SPACE
                    + slope.getSurface() + SPACE
                    + slope.getLength() + SPACE
                    + slope.getAltitudeDifference();
            Output.printMessage(line);
        }
    }
}
