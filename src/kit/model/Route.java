package kit.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a planned route through the ski area as an ordered sequence of
 * nodes. The path always starts with the departure transit node at index 0 and
 * ends with the arrival transit node at index {@code size() - 1}.
 *
 * <p>
 * The route itself is immutable; the current position index is managed by
 * {@code PlannerContext} so that replanning can swap the route object without
 * mutating it.</p>
 *
 * @author uiumq
 */
public class Route {

    /**
     * Offset subtracted from the path size to exclude the final transit node.
     */
    private static final int FINAL_NODE_OFFSET = 1;

    /**
     * The ordered sequence of nodes from start transit to end transit.
     */
    private final List<SkiNode> path;

    /**
     * Constructs a Route from the given ordered node list. A defensive copy is
     * made so external changes do not affect this route.
     *
     * @param path the full node sequence; first and last elements must be transit nodes. Must contain at least two elements.
     */
    public Route(final List<SkiNode> path) {
        this.path = new ArrayList<>(path);
    }

    /**
     * Returns the full ordered path of this route, including the departure and
     * arrival transit nodes at the first and last positions respectively.
     *
     * @return the complete list of nodes.
     */
    public List<SkiNode> getPath() {
        return path;
    }

    /**
     * Returns the node at the specified index in the path.
     *
     * @param index the zero-based index.
     * @return the SkiNode at that position.
     */
    public SkiNode getNodeAt(final int index) {
        return path.get(index);
    }

    /**
     * Returns the total number of nodes in this route, including both transit
     * endpoints.
     *
     * @return the path size.
     */
    public int size() {
        return path.size();
    }

    /**
     * Returns a sub-list of nodes from {@code fromIndex} (inclusive) up to but
     * excluding the final transit node. This represents the remaining steps the
     * skier still needs to take, which is the content shown by the
     * {@code show route} command.
     *
     * @param fromIndex the index of the next step to display (the value of {@code currentStepIndex} held by {@code PlannerContext}).
     * @return the list of nodes still to be skied, not including final transit.
     */
    public List<SkiNode> getRemainingDisplay(final int fromIndex) {
        return path.subList(fromIndex, path.size() - FINAL_NODE_OFFSET);
    }

    /**
     * Returns whether the route is finished from the given step index. The
     * route is finished when the step index has reached the final transit node,
     * i.e., all intermediate nodes have been taken.
     *
     * @param stepIndex the current step index from {@code PlannerContext}.
     * @return true if {@code stepIndex >= path.size() - 1}.
     */
    public boolean isFinished(final int stepIndex) {
        return stepIndex >= path.size() - FINAL_NODE_OFFSET;
    }
}
