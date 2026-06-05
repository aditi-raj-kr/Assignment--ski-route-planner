package kit.model;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.TreeMap;

// TreeMap is used for alphabetical iteration; its NavigableMap API used below.
/**
 * Represents the ski area as a directed graph of lifts and slopes. Nodes are
 * stored in a TreeMap for deterministic alphabetical iteration, which satisfies
 * the sorted-output requirements of list commands.
 *
 * @author uiumq
 */
public class SkiArea {

    /**
     * All nodes in the ski area, keyed by identifier, sorted alphabetically.
     */
    private final TreeMap<String, SkiNode> nodes;

    /**
     * Constructs an empty SkiArea.
     */
    public SkiArea() {
        this.nodes = new TreeMap<>();
    }

    /**
     * Adds a node to the ski area. If a node with the same ID already exists it
     * is silently replaced; duplicate detection is done by the parser.
     *
     * @param node the SkiNode to add; must not be null.
     */
    public void addNode(final SkiNode node) {
        nodes.put(node.getId(), node);
    }

    /**
     * Retrieves a node by its unique identifier.
     *
     * @param id the identifier to look up.
     * @return the matching SkiNode, or null if not found.
     */
    public SkiNode getNode(final String id) {
        return nodes.get(id);
    }

    /**
     * Returns all nodes in the ski area, sorted alphabetically by ID.
     *
     * @return a map from node ID to SkiNode (read order is alphabetical).
     */
    public Map<String, SkiNode> getAllNodes() {
        return nodes;
    }

    /**
     * Validates that this ski area meets all structural requirements: at least
     * one transit (Talstation) lift, at least one slope, and the graph is
     * weakly connected (connected when edge directions are ignored).
     *
     * @return true if the area is structurally valid.
     */
    public boolean isValid() {
        if (nodes.isEmpty()) {
            return false;
        }
        boolean hasTransit = false;
        boolean hasSlope = false;
        for (SkiNode node : nodes.values()) {
            if (node.isTransitStation()) {
                hasTransit = true;
            }
            if (node instanceof SkiSlope) {
                hasSlope = true;
            }
        }
        if (!hasTransit || !hasSlope) {
            return false;
        }
        for (final SkiNode node : nodes.values()) {
            if (node.getOutgoing().contains(node)) {
                return false;
            }
        }
        for (final SkiNode node : nodes.values()) {
            for (final SkiNode neighbour : node.getOutgoing()) {
                if (neighbour.getOutgoing().contains(node)) {
                    final boolean bothLifts = (node instanceof Lift)
                            && (neighbour instanceof Lift);
                    final boolean bothSlopes = (node instanceof SkiSlope)
                            && (neighbour instanceof SkiSlope);
                    if (bothLifts || bothSlopes) {
                        return false;
                    }
                }
            }
        }
        return isWeaklyConnected();
    }

    /**
     * Checks whether the directed graph is weakly connected by performing a BFS
     * over an undirected version of the adjacency structure.
     *
     * @return true if every node is reachable from every other node when edge directions are ignored.
     */
    private boolean isWeaklyConnected() {
        if (nodes.isEmpty()) {
            return true;
        }
        final Map<String, Set<String>> undirected = buildUndirectedAdjacency();
        final Set<String> visited = new HashSet<>();
        final Queue<String> queue = new ArrayDeque<>();
        final String start = nodes.firstKey();
        queue.add(start);
        visited.add(start);
        while (!queue.isEmpty()) {
            final String current = queue.poll();
            for (String neighbour : undirected.get(current)) {
                if (!visited.contains(neighbour)) {
                    visited.add(neighbour);
                    queue.add(neighbour);
                }
            }
        }
        return visited.size() == nodes.size();
    }

    /**
     * Builds an undirected adjacency map from the directed edges of all nodes.
     * Each directed edge a -> b creates undirected entries for both a and b.
     *
     * @return a map from node ID to the set of adjacent node IDs.
     */
    private Map<String, Set<String>> buildUndirectedAdjacency() {
        final Map<String, Set<String>> adj = new HashMap<>();
        for (String id : nodes.keySet()) {
            adj.put(id, new HashSet<>());
        }
        for (SkiNode node : nodes.values()) {
            for (SkiNode neighbour : node.getOutgoing()) {
                adj.get(node.getId()).add(neighbour.getId());
                if (adj.containsKey(neighbour.getId())) {
                    adj.get(neighbour.getId()).add(node.getId());
                }
            }
        }
        return adj;
    }
}
