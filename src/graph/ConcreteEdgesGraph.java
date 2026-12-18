/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph using an edge list and a vertex set.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    /*
     * Abstraction function:
     *   AF(vertices, edges) = a weighted directed graph G where:
     *     - the set of vertices of G is { v | v in vertices }
     *     - the set of directed edges of G is { (e.getSource(), e.getTarget()) with weight e.getWeight() | e in edges }
     *
     * Representation invariant:
     *   - vertices != null and edges != null
     *   - no element in vertices is null
     *   - no element in edges is null
     *   - for every edge e in edges:
     *       e.getWeight() > 0,
     *       vertices.contains(e.getSource()), and
     *       vertices.contains(e.getTarget())
     *   - no two edges in edges have the same (source, target) pair
     *
     * Safety from rep exposure:
     *   - All fields (vertices, edges) are private and final.
     *   - String is immutable, and Edge is immutable.
     *   - vertices() returns Collections.unmodifiableSet(new HashSet<>(vertices)),
     *     so callers cannot mutate the internal vertices set.
     *   - sources() and targets() return newly allocated HashMaps with immutable String
     *     keys and Integer values.
     *   - Internal Edge objects are never exposed to callers.
     */

    /**
     * Create an empty ConcreteEdgesGraph.
     */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    /**
     * Verify the representation invariant.
     */
    private void checkRep() {
        assert vertices != null : "vertices set must be non-null";
        assert edges != null : "edges list must be non-null";

        for (String v : vertices) {
            assert v != null : "vertex label must be non-null";
        }

        Set<String> seenPairs = new HashSet<>();
        for (Edge e : edges) {
            assert e != null : "edge must be non-null";
            assert e.getWeight() > 0 : "edge weight must be positive";
            assert vertices.contains(e.getSource()) : "edge source must be in vertices";
            assert vertices.contains(e.getTarget()) : "edge target must be in vertices";
            String pairKey = e.getSource() + "\0" + e.getTarget();
            assert seenPairs.add(pairKey) : "duplicate edge (" + e.getSource() + " -> " + e.getTarget() + ")";
        }
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex must be non-null");
        }
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must be non-null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be non-negative");
        }

        int previousWeight = 0;
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                previousWeight = e.getWeight();
                it.remove();
                break;
            }
        }

        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }

        checkRep();
        return previousWeight;
    }

    @Override
    public boolean remove(String vertex) {
        if (vertex == null) {
            return false;
        }
        if (!vertices.remove(vertex)) {
            return false;
        }

        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(vertex) || e.getTarget().equals(vertex)) {
                it.remove();
            }
        }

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
        if (target == null) {
            return result;
        }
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
        if (source == null) {
            return result;
        }
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }

    /**
     * Returns a human-readable string representation of this graph,
     * listing its vertices and directed weighted edges.
     *
     * @return string representation of this graph
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vertices: ").append(vertices).append("\nEdges:");
        if (edges.isEmpty()) {
            sb.append(" (none)");
        } else {
            for (Edge e : edges) {
                sb.append("\n  ").append(e.toString());
            }
        }
        return sb.toString();
    }
}

/**
 * An immutable directed weighted edge between two String-labeled vertices.
 *
 * <p>This class is internal to the rep of ConcreteEdgesGraph.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    /*
     * Abstraction function:
     *   AF(source, target, weight) = a directed edge from vertex `source` to
     *     vertex `target` with weight `weight`.
     *
     * Representation invariant:
     *   - source != null
     *   - target != null
     *   - weight >= 0
     *
     * Safety from rep exposure:
     *   - All fields (source, target, weight) are private and final.
     *   - String and int are immutable, so getters cannot expose mutable state.
     */

    /**
     * Construct a new Edge.
     *
     * @param source non-null label of the source vertex
     * @param target non-null label of the target vertex
     * @param weight non-negative weight of the edge
     * @throws IllegalArgumentException if source or target is null, or weight is negative
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException(
                    "Edge requires non-null source and target and non-negative weight");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    /**
     * Verify the representation invariant.
     */
    private void checkRep() {
        assert source != null : "source must be non-null";
        assert target != null : "target must be non-null";
        assert weight >= 0 : "weight must be non-negative";
    }

    /**
     * @return the source vertex label
     */
    public String getSource() {
        return source;
    }

    /**
     * @return the target vertex label
     */
    public String getTarget() {
        return target;
    }

    /**
     * @return the weight of this edge
     */
    public int getWeight() {
        return weight;
    }

    /**
     * Returns a string representation of this edge in the format:
     * "source -> target (weight)".
     *
     * @return formatted edge string
     */
    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}
