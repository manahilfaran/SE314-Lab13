package graph;

import java.util.*;

/**
 * An implementation of Graph<String>.
 *
 * Stores the graph as a set of vertices plus a list of edges.
 * Edge objects are immutable, so the graph is the only thing that changes.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   Represents a weighted directed graph whose vertices are the strings in
    //   `vertices`, and which has an edge s -> t with weight w for every
    //   Edge(s, t, w) in `edges`.
    //
    // Representation invariant:
    //   - vertices and edges are never null
    //   - the source and target of every edge are in `vertices`
    //   - no two edges have the same source and target (one edge per pair)
    //   - every edge has weight > 0
    //
    // Safety from rep exposure:
    //   - both fields are private and final
    //   - Edge is immutable and String is immutable
    //   - vertices() returns an unmodifiable copy, never the real set
    //   - sources() and targets() build and return brand new maps
    //   - the edges list is never returned to the client

    public ConcreteEdgesGraph() {
        checkRep();
    }

    // Makes sure the rep invariant still holds. Needs -ea to actually do anything.
    private void checkRep() {
        assert vertices != null;
        assert edges != null;
        Set<String> seenPairs = new HashSet<>();
        for (Edge e : edges) {
            assert vertices.contains(e.getSource());
            assert vertices.contains(e.getTarget());
            assert e.getWeight() > 0;
            // "\0" is just a separator so "ab"+"c" isn't confused with "a"+"bc"
            assert seenPairs.add(e.getSource() + "\0" + e.getTarget());
        }
    }

    @Override
    public boolean add(String vertex) {
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        // Look for an existing edge between these two vertices.
        // If there is one, remove it and remember its weight.
        int previous = 0;
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                previous = e.getWeight();
                it.remove();
                break;
            }
        }

        // Weight 0 means "no edge", so only add a new one when weight > 0.
        // Adding an edge also makes sure both endpoints are vertices.
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }

        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        if (!vertices.remove(vertex)) {
            return false;
        }
        // Drop every edge going into or out of the removed vertex.
        edges.removeIf(e -> e.getSource().equals(vertex)
                         || e.getTarget().equals(vertex));
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }

    /**
     * Returns a readable description of the graph, in this format:
     *   Vertices: [A, B, C]
     *   Edges: [A -> B (1), B -> C (2)]
     * Vertices are in alphabetical order, edges in the order they were added.
     */
    @Override
    public String toString() {
        return "Vertices: " + new TreeSet<>(vertices)
             + "\nEdges: " + edges;
    }
}

/**
 * An immutable directed edge with a positive weight.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   Represents a directed edge from `source` to `target` with the given weight.
    //
    // Representation invariant:
    //   source and target are not null, and weight > 0.
    //
    // Safety from rep exposure:
    //   All fields are private and final, and String and int are immutable,
    //   so nothing can change after construction.

    /**
     * Makes a new edge.
     * @param source where the edge starts, not null
     * @param target where the edge ends, not null
     * @param weight must be positive
     * @throws IllegalArgumentException if source or target is null, or weight <= 0
     */
    Edge(String source, String target, int weight) {
        if (source == null || target == null || weight <= 0) {
            throw new IllegalArgumentException("invalid edge");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    private void checkRep() {
        assert source != null;
        assert target != null;
        assert weight > 0;
    }

    /** @return the vertex this edge starts at */
    String getSource() {
        return source;
    }

    /** @return the vertex this edge points to */
    String getTarget() {
        return target;
    }

    /** @return the weight of this edge */
    int getWeight() {
        return weight;
    }

    /** @return the edge as "source -> target (weight)" */
    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}