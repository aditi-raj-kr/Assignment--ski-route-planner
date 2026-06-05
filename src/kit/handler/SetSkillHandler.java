package kit.handler;

import kit.exception.InvalidParameterException;
import kit.exception.SkiException;
import kit.main.PlannerContext;
import kit.model.Enums.Skill;

/**
 * Handles the {@code set skill <skill>} command.
 * <p>
 * Sets the skier's skill level. If a route is currently active, the route is
 * dynamically re-planned from the current position.
 * </p>
 *
 * @author uiumq
 */
public class SetSkillHandler implements CommandHandler {

    /**
     * Expected number of arguments for the set skill command.
     */
    private static final int EXPECTED_ARGS_LENGTH = 1;

    /**
     * Index of the skill argument in the arguments array.
     */
    private static final int ARG_INDEX_SKILL = 0;

    /**
     * Error message for incorrect usage.
     */
    private static final String MSG_USAGE = "usage: set skill <skill>";

    /**
     * Prefix for the unknown skill error message.
     */
    private static final String MSG_UNKNOWN_PREFIX = "unknown skill: ";

    /**
     * Executes the set skill command.
     *
     * @param args must contain exactly one element: the skill name.
     * @param context the current planner state.
     * @throws SkiException if the argument is missing or not a valid skill.
     */
    @Override
    public void execute(final String[] args,
            final PlannerContext context) throws SkiException {
        if (args.length < EXPECTED_ARGS_LENGTH || args[ARG_INDEX_SKILL].isEmpty()) {
            throw new InvalidParameterException(MSG_USAGE);
        }
        if (args.length > EXPECTED_ARGS_LENGTH) {
            throw new InvalidParameterException(MSG_USAGE);
        }
        Skill skill = null;
        for (final Skill s : Skill.values()) {
            if (s.name().equals(args[ARG_INDEX_SKILL].toUpperCase())) {
                skill = s;
                break;
            }
        }
        if (skill == null) {
            throw new InvalidParameterException(MSG_UNKNOWN_PREFIX + args[ARG_INDEX_SKILL]);
        }
        context.getProfile().setSkill(skill);
        context.replanIfActive();
    }
}
