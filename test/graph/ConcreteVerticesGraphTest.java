package graph;

import static org.junit.Assert.*;

import java.util.Map;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph and Vertex.
 *
 * The general Graph tests are inherited from GraphInstanceTest.
 * This file only covers things specific to this implementation.
 *
 * Testing strategy
 *
 * ConcreteVerticesGraph.toString():
 *   - empty graph
 *   - graph with several vertices and edges
 *   - vertex with no edges
 *
 * Vertex:
 *   - getLabel returns the label
 *   - new vertex has no targets
 *   - setTarget: new edge returns 0, update returns old weight,
 *     weight 0 removes the edge
 *   - getTargets returns a copy
 *   - toString format
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    // Tells the inherited tests to use this implementation.
    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    // ---- toString of the graph ----

    @Test
    public void testToStringEmptyGraph() {
        assertEquals("", emptyInstance().toString());
    }

    @Test
    public void testToStringWithEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("B", "C", 2);
        assertEquals("A -> {B=1}\nB -> {C=2}\nC -> {}", g.toString());
    }

    @Test
    public void testToStringVertexWithNoEdges() {
        Graph<String> g = emptyInstance();
        g.add("Z");
        assertEquals("Z -> {}", g.toString());
    }

    // ---- Vertex ----

    @Test
    public void testVertexLabel() {
        assertEquals("A", new Vertex("A").getLabel());
    }

    @Test
    public void testVertexStartsWithNoTargets() {
        assertTrue(new Vertex("A").getTargets().isEmpty());
    }

    @Test
    public void testVertexSetTargetNewEdge() {
        Vertex v = new Vertex("A");
        assertEquals(0, v.setTarget("B", 5));
        assertEquals(Map.of("B", 5), v.getTargets());
    }

    @Test
    public void testVertexSetTargetReturnsPrevious() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 5);
        assertEquals(5, v.setTarget("B", 9));
        assertEquals(Map.of("B", 9), v.getTargets());
    }

    @Test
    public void testVertexSetTargetZeroRemoves() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 5);
        assertEquals(5, v.setTarget("B", 0));
        assertTrue(v.getTargets().isEmpty());
    }

    @Test
    public void testVertexSetTargetZeroOnMissing() {
        Vertex v = new Vertex("A");
        assertEquals(0, v.setTarget("B", 0));
        assertTrue(v.getTargets().isEmpty());
    }

    // Changing the map we got back must not change the vertex itself.
    @Test
    public void testVertexGetTargetsIsACopy() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 5);
        Map<String, Integer> copy = v.getTargets();
        copy.put("C", 99);
        copy.remove("B");
        assertEquals(Map.of("B", 5), v.getTargets());
    }

    @Test
    public void testVertexToString() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 5);
        assertEquals("A -> {B=5}", v.toString());
    }
}