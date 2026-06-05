package kit.model;

/**
 * Container for all enumerations used in the Skiroutenpl\u0430ner (Ski Route
 * Planner) — KIT Programmieren Abschlussaufgabe 2, WS 2025/26. Note: the task
 * name contains the symbol \u0430 (U+0430, Cyrillic small a).
 *
 * @author uiumq
 */
public final class Enums {

    /**
     * Exception message for utility class instantiation.
     */
    private static final String UTILITY_CLASS_MSG = "Utility class.";

    /**
     * Types of lift available in the ski area.
     */
    public enum LiftType {
        /**
         * Gondola cabin lift.
         */
        GONDOLA,
        /**
         * Open chairlift.
         */
        CHAIRLIFT
    }

    /**
     * Difficulty levels for ski slopes.
     */
    public enum Difficulty {
        /**
         * Easy blue slope (modifier 1.00).
         */
        BLUE,
        /**
         * Intermediate red slope (modifier 1.15).
         */
        RED,
        /**
         * Expert black slope (modifier 1.35).
         */
        BLACK
    }

    /**
     * Surface conditions of ski slopes.
     */
    public enum Surface {
        /**
         * Packed regular snow (modifier 1.00).
         */
        REGULAR,
        /**
         * Icy surface (modifier 1.30).
         */
        ICY,
        /**
         * Bumpy mogul field (modifier 1.20).
         */
        BUMPY
    }

    /**
     * Skill levels of the skier, affecting slope traversal time.
     */
    public enum Skill {
        /**
         * Beginner skier (modifier 1.35).
         */
        BEGINNER,
        /**
         * Intermediate skier (modifier 1.10).
         */
        INTERMEDIATE,
        /**
         * Expert skier (modifier 0.90).
         */
        EXPERT
    }

    /**
     * Optimization goals for route planning.
     */
    public enum Goal {
        /**
         * Maximize total altitude difference across all slope runs.
         */
        ALTITUDE,
        /**
         * Maximize total distance across all slope runs.
         */
        DISTANCE,
        /**
         * Maximize total number of slope runs (repetitions counted).
         */
        NUMBER,
        /**
         * Maximize number of distinct slopes skied (each counts once).
         */
        UNIQUE
    }

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private Enums() {
        throw new UnsupportedOperationException(UTILITY_CLASS_MSG);
    }
}
