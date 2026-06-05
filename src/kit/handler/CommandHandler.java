package kit.handler;

import kit.exception.SkiException;
import kit.main.PlannerContext;

/**
 * Common interface for all ski route planner command handlers.
 * <p>
 * Each handler processes one parsed command line. The {@code args} array
 * contains the whitespace-split argument tokens after the command keyword(s).
 * </p>
 *
 * @author uiumq
 */
public interface CommandHandler {

    /**
     * Executes the command represented by this handler.
     *
     * @param args the argument tokens after the command keyword(s); never null.
     * @param context the current planner state; never null.
     * @throws SkiException if a semantic or syntactic error is detected.
     */
    void execute(String[] args, PlannerContext context) throws SkiException;
}
