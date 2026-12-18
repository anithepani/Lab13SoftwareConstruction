/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 *
 * <p>This class runs the GraphInstanceTest tests against ConcreteVerticesGraph, as
 * well as tests for that particular implementation.
 *
 * <p>Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    /*
     * Testing ConcreteVerticesGraph.toString() and Vertex:
     *   - Empty graph toString()
     *   - Non-empty graph with vertices and edges toString()
     *   - Vertex construction, setTarget, removeTarget, defensive copy of getTargets(), toString()
     */

    @Test
    public void testToStringEmpty() {
        Graph<String> graph = emptyInstance();
        String str = graph.toString();
        assertTrue("expected empty vertices in toString", str.contains("Vertices: []"));
        assertTrue("expected no adjacency indicator in toString", str.contains("(none)"));
    }

    @Test
    public void testToStringWithVerticesAndEdges() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.set("A", "B", 6);
        String str = graph.toString();
        assertTrue(str.contains("A"));
        assertTrue(str.contains("B"));
        assertTrue(str.contains("A -> B (6)"));
    }

    @Test
    public void testVertexOperationsAndDefensiveCopy() {
        Vertex v = new Vertex("A");
        assertEquals("A", v.getLabel());
        assertEquals(Collections.emptyMap(), v.getTargets());
        assertEquals("A -> []", v.toString());

        assertEquals(0, v.setTarget("B", 5));
        assertEquals(5, v.setTarget("B", 9));
        assertEquals(Collections.singletonMap("B", 9), v.getTargets());
        assertEquals("A -> B (9)", v.toString());

        // Mutating the returned map must not affect Vertex internal state
        v.getTargets().put("C", 100);
        assertFalse(v.getTargets().containsKey("C"));

        assertEquals(9, v.removeTarget("B"));
        assertEquals(0, v.removeTarget("B"));
        assertEquals(Collections.emptyMap(), v.getTargets());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexNullLabelThrows() {
        new Vertex(null);
    }
}
