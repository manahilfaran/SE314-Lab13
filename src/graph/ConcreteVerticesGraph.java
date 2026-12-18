package graph;

import java.util.*;

/**
 * An implementation of Graph<String>.
 *
 * Stores the graph as a list of Vertex objects. Each Vertex is mutable and
 * keeps track of its own outgoing edges.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   Represents a weighted directed graph with one vertex for each Vertex
    //   in `vertices`. There is an edge s -> t with weight w when the Vertex
    //   labelled s has t in its targets map with value w.
    //
    // Representation invariant:
    //   - vertices is never null
    //   - every Vertex has a unique label
    //   - every key in any Vertex's targets map is the label of a Vertex in the list
    //   - every edge weight is > 0
    //
    // Safety from rep exposure:
    //   - the field is private and final
    //   - Vertex objects are never returned to the client
    //   - vertices() builds a new set, sources() and targets() return new maps
    //   - Vertex.getTargets() returns a copy

    public ConcreteVerticesGraph() {
        checkRep();
    }

    // Makes sure the rep invariant still holds. Needs -ea to actually do anything.
    private void checkRep() {
        assert vertices != null;
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert labels.add(v.getLabel());
        }
        for (Vertex v : vertices) {
            for (Map.Entry<String, Integer> e : v.getTargets().entrySet()) {
                assert labels.contains(e.getKey());
                assert e.getValue() > 0;
            }
        }
    }

    // Returns the Vertex with this label, or null if there isn't one.
    private Vertex find(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    @Override
    public boolean add(String vertex) {
        if (find(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        // Weight 0 means "no edge", so only create vertices when weight > 0.
        if (weight > 0) {
            add(source);
            add(target);
        }
        Vertex s = find(source);
        if (s == null) {
            return 0; // weight was 0 and source isn't in the graph
        }
        int previous = s.setTarget(target, weight);
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        Vertex v = find(vertex);
        if (v == null) {
            return false;
        }
        vertices.remove(v);
        // Remove every edge that pointed at the removed vertex.
        for (Vertex other : vertices) {
            other.setTarget(vertex, 0);
        }
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> result = new HashSet<>();
        for (Vertex v : vertices) {
            result.add(v.getLabel());
        }
        return Collections.unmodifiableSet(result);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex v : vertices) {
            Integer w = v.getTargets().get(target);
            if (w != null) {
                result.put(v.getLabel(), w);
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Vertex v = find(source);
        if (v == null) {
            return new HashMap<>();
        }
        return v.getTargets(); // already a copy
    }

    /**
     * Returns one line per vertex, in the order they were added:
     *   A -> {B=1}
     *   B -> {C=2}
     *   C -> {}
     * An empty graph gives an empty string.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Vertex v : vertices) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append(v);
        }
        return sb.toString();
    }
}

/**
 * A mutable vertex that remembers its outgoing edges.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();

    // Abstraction function:
    //   Represents a graph vertex named `label`, with an edge to each key in
    //   `targets`, weighted by the matching value.
    //
    // Representation invariant:
    //   label is not null, and every weight in targets is > 0.
    //
    // Safety from rep exposure:
    //   - both fields are private and final
    //   - label is an immutable String
    //   - getTargets() returns a copy, never the real map

    Vertex(String label) {
        this.label = label;
        checkRep();
    }

    private void checkRep() {
        assert label != null;
        for (int w : targets.values()) {
            assert w > 0;
        }
    }

    /** @return this vertex's label */
    String getLabel() {
        return label;
    }

    /** @return a copy of the outgoing edges (target -> weight) */
    Map<String, Integer> getTargets() {
        return new HashMap<>(targets);
    }

    /**
     * Sets the weight of the edge from this vertex to target.
     * A weight of 0 removes the edge.
     * @return the previous weight, or 0 if there was no edge
     */
    int setTarget(String target, int weight) {
        Integer previous;
        if (weight == 0) {
            previous = targets.remove(target);
        } else {
            previous = targets.put(target, weight);
        }
        checkRep();
        return previous == null ? 0 : previous;
    }

    /** @return the vertex as "label -> {target=weight, ...}" */
    @Override
    public String toString() {
        return label + " -> " + targets;
    }
}