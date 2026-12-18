/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 *
 * <p>This class runs the GraphInstanceTest tests against ConcreteEdgesGraph, as
 * well as tests for that particular implementation.
 *
 * <p>Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    /*
     * Testing ConcreteEdgesGraph.toString() and Edge:
     *   - Empty graph toString()
     *   - Non-empty graph with vertices and edges toString()
     *   - Edge constructor valid inputs and getters
     *   - Edge constructor invalid inputs (null source, null target, negative weight)
     *   - Edge.toString() format "source -> target (weight)"
     */

    @Test
    public void testToStringEmpty() {
        Graph<String> graph = emptyInstance();
        String str = graph.toString();
        assertTrue("expected empty vertices in toString", str.contains("Vertices: []"));
        assertTrue("expected no edges indicator in toString", str.contains("(none)"));
    }

    @Test
    public void testToStringWithVerticesAndEdges() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.set("A", "B", 4);
        String str = graph.toString();
        assertTrue(str.contains("A"));
        assertTrue(str.contains("B"));
        assertTrue(str.contains("A -> B (4)"));
    }

    @Test
    public void testEdgeGettersAndToString() {
        Edge e = new Edge("A", "B", 10);
        assertEquals("A", e.getSource());
        assertEquals("B", e.getTarget());
        assertEquals(10, e.getWeight());
        assertEquals("A -> B (10)", e.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullSourceThrows() {
        new Edge(null, "B", 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullTargetThrows() {
        new Edge("A", null, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNegativeWeightThrows() {
        new Edge("A", "B", -1);
    }
}
