package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph and Edge.
 *
 * The general Graph tests are inherited from GraphInstanceTest.
 * This file only covers things specific to this implementation.
 *
 * Testing strategy
 *
 * ConcreteEdgesGraph.toString():
 *   - empty graph
 *   - graph with several vertices and edges
 *   - vertex with no edges
 *
 * Edge:
 *   - getters return what the constructor was given
 *   - toString has the "source -> target (weight)" format
 *   - constructor rejects null source, null target, weight 0, negative weight
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    // Tells the inherited tests to use this implementation.
    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    // ---- toString of the graph ----

    @Test
    public void testToStringEmptyGraph() {
        assertEquals("Vertices: []\nEdges: []", emptyInstance().toString());
    }

    @Test
    public void testToStringWithEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("B", "C", 2);
        assertEquals("Vertices: [A, B, C]\nEdges: [A -> B (1), B -> C (2)]",
                g.toString());
    }

    @Test
    public void testToStringVertexWithNoEdges() {
        Graph<String> g = emptyInstance();
        g.add("Z");
        assertEquals("Vertices: [Z]\nEdges: []", g.toString());
    }

    // ---- Edge ----

    @Test
    public void testEdgeGetters() {
        Edge e = new Edge("A", "B", 7);
        assertEquals("A", e.getSource());
        assertEquals("B", e.getTarget());
        assertEquals(7, e.getWeight());
    }

    @Test
    public void testEdgeToString() {
        assertEquals("A -> B (7)", new Edge("A", "B", 7).toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge(null, "B", 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge("A", null, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeZeroWeight() {
        new Edge("A", "B", 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge("A", "B", -3);
    }
}