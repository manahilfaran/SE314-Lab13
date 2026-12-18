package graph;

import static org.junit.Assert.*;

import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for the instance methods of Graph<String>.
 *
 * Testing strategy
 *
 * add(v):
 *   - vertex is new
 *   - vertex is already in the graph
 *
 * set(s, t, w):
 *   - w > 0 or w = 0
 *   - edge already exists or it doesn't
 *   - s and t are already in the graph or they're new
 *
 * remove(v):
 *   - vertex is in the graph or it isn't
 *   - vertex has incoming edges, outgoing edges, or none
 *
 * vertices():
 *   - empty graph
 *   - graph with some vertices
 *
 * sources(t) / targets(s):
 *   - 0 edges, 1 edge, many edges
 *   - vertex isn't in the graph at all
 */
public abstract class GraphInstanceTest {

    // Each subclass (edges / vertices version) supplies its own empty graph,
    // so the same tests run against both implementations.
    public abstract Graph<String> emptyInstance();

    // Checks that -ea is on. If this fails, checkRep() is silently doing nothing.
    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false;
    }

    // A brand new graph shouldn't have any vertices.
    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Set.of(), emptyInstance().vertices());
    }

    // Adding a vertex that isn't there yet should work and return true.
    @Test
    public void testAddNewVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertEquals(Set.of("A"), g.vertices());
    }

    // Adding the same vertex twice shouldn't create a duplicate.
    @Test
    public void testAddDuplicateVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse(g.add("A"));
        assertEquals(1, g.vertices().size());
    }

    // A new edge returns 0 (no previous weight), and set() should also
    // add both endpoints as vertices if they weren't there already.
    @Test
    public void testSetNewEdgeReturnsZero() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "B", 5));
        assertEquals(Set.of("A", "B"), g.vertices());
        assertEquals(Map.of("B", 5), g.targets("A"));
        assertEquals(Map.of("A", 5), g.sources("B"));
    }

    // Setting an existing edge again should change the weight
    // and hand back the old one.
    @Test
    public void testSetUpdateEdgeReturnsPrevious() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 9));
        assertEquals(Map.of("B", 9), g.targets("A"));
    }

    // Weight 0 means "delete this edge", and it still returns the old weight.
    @Test
    public void testSetZeroRemovesEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 0));
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("B").isEmpty());
    }

    // Weight 0 on an edge that was never there: nothing to remove,
    // and it shouldn't sneak any vertices into the graph either.
    @Test
    public void testSetZeroOnMissingEdge() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "B", 0));
        assertTrue(g.vertices().isEmpty());
    }

    // Removing B should also wipe out A->B and B->C, but leave A and C alone.
    @Test
    public void testRemoveVertexRemovesEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("B", "C", 2);
        assertTrue(g.remove("B"));
        assertEquals(Set.of("A", "C"), g.vertices());
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("C").isEmpty());
    }

    // Removing something that isn't in the graph just returns false.
    @Test
    public void testRemoveAbsentVertex() {
        assertFalse(emptyInstance().remove("X"));
    }

    // C has two incoming edges (from A and B) and two outgoing (to D and E),
    // so this covers the "many" case for both sources and targets.
    @Test
    public void testSourcesAndTargetsMany() {
        Graph<String> g = emptyInstance();
        g.set("A", "C", 1);
        g.set("B", "C", 2);
        g.set("C", "D", 3);
        g.set("C", "E", 4);
        assertEquals(Map.of("A", 1, "B", 2), g.sources("C"));
        assertEquals(Map.of("D", 3, "E", 4), g.targets("C"));
    }

    // Asking about a vertex that doesn't exist should give empty maps,
    // not an exception.
    @Test
    public void testSourcesAndTargetsAbsentVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.sources("X").isEmpty());
        assertTrue(g.targets("X").isEmpty());
    }

    // The set from vertices() must not let outside code change the graph.
    // Either it throws, or it's a copy, and the graph stays the same.
    @Test
    public void testVerticesNotModifiable() {
        Graph<String> g = emptyInstance();
        g.add("A");
        try {
            g.vertices().add("Z");
        } catch (UnsupportedOperationException expected) {
            // an unmodifiable set throwing here is fine
        }
        assertEquals(Set.of("A"), g.vertices());
    }
}