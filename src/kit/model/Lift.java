package kit.model;

import kit.model.Enums.LiftType;

/**
 * Represents a ski lift node in the ski area directed graph. A lift can be a
 * GONDOLA or a CHAIRLIFT, and may be marked as a transit (Talstation) valley
 * station — the entry and exit point of the ski area.
 *
 * @author uiumq
 */
public class Lift extends SkiNode {

    /**
     * The type of this lift (GONDOLA or CHAIRLIFT).
     */
    private final LiftType type;

    /**
     * The opening time of this lift in seconds from midnight.
     */
    private final int startTime;

    /**
     * The closing time of this lift in seconds from midnight.
     */
    private final int endTime;

    /**
     * The ride duration of this lift in seconds.
     */
    private final int duration;

    /**
     * The queue waiting time for this lift in seconds.
     */
    private final int queueTime;

    /**
     * Whether this lift is a transit (Talstation) station.
     */
    private final boolean transit;

    /**
     * Constructs a Lift node with all required attributes.
     *
     * @param id the unique identifier.
     * @param type the lift type (GONDOLA or CHAIRLIFT).
     * @param startTime the opening time in seconds from midnight.
     * @param endTime the closing time in seconds from midnight.
     * @param duration the ride duration in seconds.
     * @param queueTime the queue waiting time in seconds.
     * @param transit true if this is a Talstation entry/exit point.
     */
    public Lift(final String id, final LiftType type, final int startTime,
            final int endTime, final int duration, final int queueTime,
            final boolean transit) {
        super(id);
        this.type = type;
        this.startTime = startTime;
        this.endTime = endTime;
        this.duration = duration;
        this.queueTime = queueTime;
        this.transit = transit;
    }

    /**
     * Returns the type of this lift.
     *
     * @return the LiftType (GONDOLA or CHAIRLIFT).
     */
    public LiftType getType() {
        return type;
    }

    /**
     * Returns the opening time of this lift.
     *
     * @return opening time in seconds from midnight.
     */
    public int getStartTime() {
        return startTime;
    }

    /**
     * Returns the closing time of this lift.
     *
     * @return closing time in seconds from midnight.
     */
    public int getEndTime() {
        return endTime;
    }

    /**
     * Returns the ride duration of this lift.
     *
     * @return ride duration in seconds.
     */
    public int getDuration() {
        return duration;
    }

    /**
     * Returns the queue waiting time before boarding this lift.
     *
     * @return queue time in seconds.
     */
    public int getQueueTime() {
        return queueTime;
    }

    /**
     * Returns whether this lift is a transit (valley) station.
     *
     * @return true if this is a Talstation.
     */
    @Override
    public boolean isTransitStation() {
        return transit;
    }
}
