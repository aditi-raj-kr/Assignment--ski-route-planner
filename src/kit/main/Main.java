package kit.main;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import kit.exception.SkiException;
import kit.handler.AbortHandler;
import kit.handler.AlternativeHandler;
import kit.handler.CommandHandler;
import kit.handler.DislikeHandler;
import kit.handler.LikeHandler;
import kit.handler.ListLiftsHandler;
import kit.handler.ListSlopesHandler;
import kit.handler.LoadAreaHandler;
import kit.handler.NextHandler;
import kit.handler.PlanRouteHandler;
import kit.handler.ResetPreferencesHandler;
import kit.handler.SetGoalHandler;
import kit.handler.SetSkillHandler;
import kit.handler.ShowRouteHandler;
import kit.handler.TakeHandler;
import kit.io.Output;

/**
 * Entry point for the Ski Route Planner application.
 * <p>
 * Reads commands from standard input line by line and delegates them to the
 * {@link CommandParser}. The session ends when {@code quit} is entered or the
 * input stream is exhausted.
 * </p>
 *
 * @author uiumq
 */
public final class Main {

    /**
     * Exception message for utility class instantiation.
     */
    private static final String UTILITY_CLASS_MSG = "Utility class.";

    /**
     * Command string to quit the application.
     */
    private static final String CMD_QUIT = "quit";

    /**
     * Command string to load a ski area.
     */
    private static final String CMD_LOAD_AREA = "load area";

    /**
     * Command string to list lifts.
     */
    private static final String CMD_LIST_LIFTS = "list lifts";

    /**
     * Command string to list slopes.
     */
    private static final String CMD_LIST_SLOPES = "list slopes";

    /**
     * Command string to set skill.
     */
    private static final String CMD_SET_SKILL = "set skill";

    /**
     * Command string to set goal.
     */
    private static final String CMD_SET_GOAL = "set goal";

    /**
     * Command string to like a difficulty or surface.
     */
    private static final String CMD_LIKE = "like";

    /**
     * Command string to dislike a difficulty or surface.
     */
    private static final String CMD_DISLIKE = "dislike";

    /**
     * Command string to reset preferences.
     */
    private static final String CMD_RESET_PREFS = "reset preferences";

    /**
     * Command string to plan a route.
     */
    private static final String CMD_PLAN = "plan";

    /**
     * Command string to show the current route.
     */
    private static final String CMD_SHOW_ROUTE = "show route";

    /**
     * Command string to take the next step.
     */
    private static final String CMD_NEXT = "next";

    /**
     * Command string to take a specific node.
     */
    private static final String CMD_TAKE = "take";

    /**
     * Command string to abort the current route.
     */
    private static final String CMD_ABORT = "abort";

    /**
     * Command string to find an alternative route.
     */
    private static final String CMD_ALTERNATIVE = "alternative";

    /**
     * Private constructor: utility class, not instantiable.
     */
    private Main() {
        throw new UnsupportedOperationException(UTILITY_CLASS_MSG);
    }

    /**
     * Starts the REPL loop: reads input, dispatches commands, prints errors.
     *
     * @param args command-line arguments (not used).
     */
    public static void main(final String[] args) {
        final Scanner scanner = new Scanner(System.in);
        final PlannerContext context = new PlannerContext();
        final Map<String, CommandHandler> handlerMap = new HashMap<>();
        registerHandlers(handlerMap);
        final CommandParser parser = new CommandParser(handlerMap);

        while (scanner.hasNextLine()) {
            final String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            if (CMD_QUIT.equals(line)) {
                break;
            }
            try {
                parser.processInput(line, context);
            } catch (SkiException e) {
                Output.printMessage(e.getMessage());
            }
        }
        scanner.close();
    }

    /**
     * Registers all available command handlers into the given map.
     *
     * @param handlerMap the map to populate.
     */
    private static void registerHandlers(
            final Map<String, CommandHandler> handlerMap) {
        handlerMap.put(CMD_LOAD_AREA, new LoadAreaHandler());
        handlerMap.put(CMD_LIST_LIFTS, new ListLiftsHandler());
        handlerMap.put(CMD_LIST_SLOPES, new ListSlopesHandler());
        handlerMap.put(CMD_SET_SKILL, new SetSkillHandler());
        handlerMap.put(CMD_SET_GOAL, new SetGoalHandler());
        handlerMap.put(CMD_LIKE, new LikeHandler());
        handlerMap.put(CMD_DISLIKE, new DislikeHandler());
        handlerMap.put(CMD_RESET_PREFS, new ResetPreferencesHandler());
        handlerMap.put(CMD_PLAN, new PlanRouteHandler());
        handlerMap.put(CMD_SHOW_ROUTE, new ShowRouteHandler());
        handlerMap.put(CMD_NEXT, new NextHandler());
        handlerMap.put(CMD_TAKE, new TakeHandler());
        handlerMap.put(CMD_ABORT, new AbortHandler());
        handlerMap.put(CMD_ALTERNATIVE, new AlternativeHandler());
    }
}
