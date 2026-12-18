/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 *
 * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {

    /*
     * Testing strategy for Graph<String> instance methods:
     *
     * add(vertex):
     *   - Partition on graph state: empty graph, non-empty graph
     *   - Partition on vertex presence: vertex not in graph (returns true),
     *     vertex already in graph (returns false, graph unchanged)
     *
     * set(source, target, weight):
     *   - Partition on weight: weight == 0 (delete), weight > 0 (add/update)
     *   - Partition on edge existence: edge does not exist (returns 0),
     *     edge already exists (returns previous weight)
     *   - Partition on vertex existence when weight > 0:
     *     neither source nor target in graph (both added),
     *     only source in graph, only target in graph, both in graph
     *   - Partition on vertex existence when weight == 0:
     *     edge exists (removed, vertices remain), edge does not exist (no-op, vertices not added)
     *   - Self-loop: source.equals(target) with weight > 0 and weight == 0
     *
     * remove(vertex):
     *   - Partition on vertex presence: vertex not in graph (returns false),
     *     vertex in graph (returns true)
     *   - Partition on incident edges: isolated vertex (no edges),
     *     vertex with only outgoing edges, only incoming edges,
     *     both incoming and outgoing edges, and self-loop
     *
     * vertices():
     *   - Partition on number of vertices: 0, 1, multiple
     *   - Verify returned set is unmodifiable (throws UnsupportedOperationException on add/remove)
     *   - Verify modifications to graph are not broken by/reflected unexpectedly
     *
     * sources(target):
     *   - Partition on target: target not in graph (empty map),
     *     target in graph with 0 incoming edges, 1 incoming edge, multiple incoming edges,
     *     including self-loop
     *
     * targets(source):
     *   - Partition on source: source not in graph (empty map),
     *     source in graph with 0 outgoing edges, 1 outgoing edge, multiple outgoing edges,
     *     including self-loop
     */

    /**
     * Overridden by implementation-specific test classes.
     *
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    // --- Tests for add(vertex) ---

    @Test
    public void testAddSingleVertex() {
        Graph<String> graph = emptyInstance();
        assertTrue("expected add to return true for new vertex", graph.add("A"));
        assertEquals(Collections.singleton("A"), graph.vertices());
    }

    @Test
    public void testAddDuplicateVertexPrevented() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add("A"));
        assertFalse("expected add to return false for duplicate vertex", graph.add("A"));
        assertEquals(Collections.singleton("A"), graph.vertices());
    }

    @Test
    public void testAddMultipleVertices() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add("A"));
        assertTrue(graph.add("B"));
        assertTrue(graph.add("C"));
        assertFalse(graph.add("B"));

        Set<String> expected = new HashSet<>();
        expected.add("A");
        expected.add("B");
        expected.add("C");
        assertEquals(expected, graph.vertices());
    }

    // --- Tests for set(source, target, weight) ---

    @Test
    public void testSetAddEdgeCreatesMissingVertices() {
        Graph<String> graph = emptyInstance();
        int prev = graph.set("A", "B", 5);
        assertEquals("expected previous weight 0 for new edge", 0, prev);

        Set<String> expectedVertices = new HashSet<>();
        expectedVertices.add("A");
        expectedVertices.add("B");
        assertEquals(expectedVertices, graph.vertices());

        assertEquals(Collections.singletonMap("B", 5), graph.targets("A"));
        assertEquals(Collections.singletonMap("A", 5), graph.sources("B"));
    }

    @Test
    public void testSetUpdateExistingEdge() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("A", "B", 5));
        int prev = graph.set("A", "B", 10);
        assertEquals("expected previous weight 5", 5, prev);
        assertEquals(Collections.singletonMap("B", 10), graph.targets("A"));
        assertEquals(Collections.singletonMap("A", 10), graph.sources("B"));
    }

    @Test
    public void testSetZeroWeightRemovesExistingEdgeKeepsVertices() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 5);
        int prev = graph.set("A", "B", 0);
        assertEquals("expected previous weight 5 when removing edge", 5, prev);

        Set<String> expectedVertices = new HashSet<>();
        expectedVertices.add("A");
        expectedVertices.add("B");
        assertEquals("vertices should remain after edge removal", expectedVertices, graph.vertices());
        assertEquals(Collections.emptyMap(), graph.targets("A"));
        assertEquals(Collections.emptyMap(), graph.sources("B"));
    }

    @Test
    public void testSetZeroWeightNonExistentEdgeNoOp() {
        Graph<String> graph = emptyInstance();
        int prev = graph.set("X", "Y", 0);
        assertEquals(0, prev);
        assertEquals("vertices should not be added when weight is 0",
                Collections.emptySet(), graph.vertices());
    }

    @Test
    public void testSetSelfLoop() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("A", "A", 7));
        assertEquals(Collections.singleton("A"), graph.vertices());
        assertEquals(Collections.singletonMap("A", 7), graph.targets("A"));
        assertEquals(Collections.singletonMap("A", 7), graph.sources("A"));

        assertEquals(7, graph.set("A", "A", 0));
        assertEquals(Collections.singleton("A"), graph.vertices());
        assertEquals(Collections.emptyMap(), graph.targets("A"));
        assertEquals(Collections.emptyMap(), graph.sources("A"));
    }

    // --- Tests for remove(vertex) ---

    @Test
    public void testRemoveNonExistentVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertFalse("expected false when removing non-existent vertex", graph.remove("Z"));
        assertEquals(Collections.singleton("A"), graph.vertices());
    }

    @Test
    public void testRemoveIsolatedVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.add("B");
        assertTrue(graph.remove("A"));
        assertEquals(Collections.singleton("B"), graph.vertices());
    }

    @Test
    public void testRemoveVertexRemovesIncidentEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        graph.set("B", "C", 4);
        graph.set("B", "B", 2);
        graph.set("A", "C", 1);

        assertTrue(graph.remove("B"));

        Set<String> expectedVertices = new HashSet<>();
        expectedVertices.add("A");
        expectedVertices.add("C");
        assertEquals(expectedVertices, graph.vertices());

        assertEquals(Collections.singletonMap("C", 1), graph.targets("A"));
        assertEquals(Collections.singletonMap("A", 1), graph.sources("C"));
        assertEquals(Collections.emptyMap(), graph.targets("B"));
        assertEquals(Collections.emptyMap(), graph.sources("B"));
    }

    // --- Tests for vertices() ---

    @Test(expected = UnsupportedOperationException.class)
    public void testVerticesUnmodifiable() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        Set<String> verts = graph.vertices();
        verts.add("B");
    }

    // --- Tests for sources() and targets() ---

    @Test
    public void testSourcesAndTargetsMultipleEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "C", 2);
        graph.set("B", "C", 5);
        graph.set("C", "D", 8);
        graph.set("C", "E", 1);

        Map<String, Integer> expectedSourcesC = new HashMap<>();
        expectedSourcesC.put("A", 2);
        expectedSourcesC.put("B", 5);
        assertEquals(expectedSourcesC, graph.sources("C"));

        Map<String, Integer> expectedTargetsC = new HashMap<>();
        expectedTargetsC.put("D", 8);
        expectedTargetsC.put("E", 1);
        assertEquals(expectedTargetsC, graph.targets("C"));

        assertEquals(Collections.emptyMap(), graph.sources("A"));
        assertEquals(Collections.emptyMap(), graph.targets("D"));
        assertEquals(Collections.emptyMap(), graph.sources("Missing"));
        assertEquals(Collections.emptyMap(), graph.targets("Missing"));
    }
}
