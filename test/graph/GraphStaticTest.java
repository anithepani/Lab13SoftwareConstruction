/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;

import org.junit.Test;

/**
 * Tests for static methods of Graph.
 *
 * <p>To facilitate testing multiple implementations of Graph, instance methods are
 * tested in GraphInstanceTest.
 */
public class GraphStaticTest {

    /*
     * Testing strategy for Graph.empty():
     *   - Verify that Graph.empty() returns a non-null Graph instance
     *   - Verify that the returned graph initially has no vertices (vertices().isEmpty())
     *   - Verify that calling Graph.empty() multiple times returns distinct, independent instances
     */

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void testEmptyVerticesEmpty() {
        assertEquals("expected empty() graph to have no vertices",
                Collections.emptySet(), Graph.empty().vertices());
    }

    @Test
    public void testEmptyReturnsIndependentInstances() {
        Graph<String> g1 = Graph.empty();
        Graph<String> g2 = Graph.empty();
        g1.add("A");
        assertTrue("expected g1 to contain A", g1.vertices().contains("A"));
        assertTrue("expected g2 to remain empty", g2.vertices().isEmpty());
    }
}
