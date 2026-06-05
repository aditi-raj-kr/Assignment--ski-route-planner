package kit.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for all nodes (lifts and slopes) in the ski area graph.
 * Each node has a unique identifier and a list of directed outgoing edges.
 *
 * @author uiumq
 */
public abstract class SkiNode {

    /**
     * The unique identifier of this node.
     */
    private final String id;

    /**
     * Directed outgoing edges to neighbouring nodes.
     */
    private final List<SkiNode> outgoing;

    /**
     * Constructs a SkiNode with the given unique identifier.
     *
     * @param id the unique identifier; must not be null or empty.
     */
    public SkiNode(final String id) {
        this.id = id;
        this.outgoing = new ArrayList<>();
    }

    /**
     * Returns the unique identifier of this node.
     *
     * @return the node ID.
     */
    public String getId() {
        return id;
    }

    /**
     * Adds a directed edge from this node to the given neighbour.
     *
     * @param neighbour the target node; must not be null.
     */
    public void addNeighbour(final SkiNode neighbour) {
        outgoing.add(neighbour);
    }

    /**
     * Returns the list of outgoing neighbours for this node.
     *
     * @return the list of directly reachable nodes.
     */
    public List<SkiNode> getOutgoing() {
        return outgoing;
    }

    /**
     * Returns whether this node is a transit (valley) station. Transit stations
     * are the entry and exit points of the ski area.
     *
     * @return true if this node is a Talstation, false otherwise.
     */
    public abstract boolean isTransitStation();
}
