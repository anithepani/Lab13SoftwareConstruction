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
 * An implementation of Graph using a list of Vertex objects.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    /*
     * Abstraction function:
     *   AF(vertices) = a weighted directed graph G where:
     *     - the set of vertices of G is { v.getLabel() | v in vertices }
     *     - for each v in vertices, and each entry (target, weight) in v.getTargets(),
     *       G contains a directed edge from v.getLabel() to target with weight `weight`.
     *
     * Representation invariant:
     *   - vertices != null
     *   - no element in vertices is null
     *   - all vertex labels in vertices are distinct
     *   - for every vertex v in vertices, every target label in v.getTargets().keySet()
     *     is the label of some vertex in vertices
     *
     * Safety from rep exposure:
     *   - The field `vertices` is private and final.
     *   - Vertex objects are never returned to callers.
     *   - vertices() returns Collections.unmodifiableSet(...) of newly created HashSet<String>,
     *     and String is immutable.
     *   - sources() and targets() return newly allocated HashMaps with immutable String
     *     keys and Integer values.
     */

    /**
     * Create an empty ConcreteVerticesGraph.
     */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    /**
     * Verify the representation invariant.
     */
    private void checkRep() {
        assert vertices != null : "vertices list must be non-null";
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null : "vertex must be non-null";
            assert labels.add(v.getLabel()) : "duplicate vertex label: " + v.getLabel();
        }
        for (Vertex v : vertices) {
            for (String target : v.getTargets().keySet()) {
                assert labels.contains(target) : "target vertex must exist in graph: " + target;
            }
        }
    }

    /**
     * Find the Vertex object with the given label, or null if not present.
     */
    private Vertex findVertex(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex must be non-null");
        }
        if (findVertex(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must be non-null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be non-negative");
        }

        Vertex sourceVertex = findVertex(source);
        Vertex targetVertex = findVertex(target);

        if (weight == 0) {
            if (sourceVertex == null || targetVertex == null) {
                return 0;
            }
            int prev = sourceVertex.removeTarget(target);
            checkRep();
            return prev;
        }

        if (sourceVertex == null) {
            sourceVertex = new Vertex(source);
            vertices.add(sourceVertex);
        }
        if (targetVertex == null && !source.equals(target)) {
            targetVertex = new Vertex(target);
            vertices.add(targetVertex);
        }

        int prev = sourceVertex.setTarget(target, weight);
        checkRep();
        return prev;
    }

    @Override
    public boolean remove(String vertex) {
        if (vertex == null) {
            return false;
        }
        boolean removed = false;
        Iterator<Vertex> it = vertices.iterator();
        while (it.hasNext()) {
            Vertex v = it.next();
            if (v.getLabel().equals(vertex)) {
                it.remove();
                removed = true;
            } else {
                v.removeTarget(vertex);
            }
        }
        if (removed) {
            checkRep();
        }
        return removed;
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
        if (target == null) {
            return result;
        }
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
        if (source == null) {
            return new HashMap<>();
        }
        Vertex v = findVertex(source);
        if (v == null) {
            return new HashMap<>();
        }
        return v.getTargets();
    }

    /**
     * Returns a human-readable string representation of this graph,
     * listing each vertex and its outgoing weighted edges.
     *
     * @return string representation of this graph
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vertices: ").append(vertices()).append("\nAdjacency:");
        if (vertices.isEmpty()) {
            sb.append(" (none)");
        } else {
            for (Vertex v : vertices) {
                sb.append("\n  ").append(v.toString());
            }
        }
        return sb.toString();
    }
}

/**
 * A mutable vertex in a directed weighted graph, storing its label and
 * outgoing edges (target label -> positive weight).
 *
 * <p>This class is internal to the rep of ConcreteVerticesGraph.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();

    /*
     * Abstraction function:
     *   AF(label, targets) = a vertex with label `label` and outgoing directed edges
     *     { (label -> target, weight) | (target, weight) in targets }.
     *
     * Representation invariant:
     *   - label != null
     *   - targets != null
     *   - for every entry (target, weight) in targets:
     *       target != null, weight != null, and weight > 0
     *
     * Safety from rep exposure:
     *   - `label` is private, final, and immutable (String).
     *   - `targets` is private and final, and never returned directly.
     *   - getTargets() returns a defensive copy (new HashMap<>(targets)).
     */

    /**
     * Construct a new Vertex with the given label and no outgoing edges.
     *
     * @param label non-null vertex label
     * @throws IllegalArgumentException if label is null
     */
    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("vertex label must be non-null");
        }
        this.label = label;
        checkRep();
    }

    /**
     * Verify the representation invariant.
     */
    private void checkRep() {
        assert label != null : "vertex label must be non-null";
        assert targets != null : "targets map must be non-null";
        for (Map.Entry<String, Integer> entry : targets.entrySet()) {
            assert entry.getKey() != null : "target label must be non-null";
            assert entry.getValue() != null && entry.getValue() > 0 : "edge weight must be positive";
        }
    }

    /**
     * @return the label of this vertex
     */
    public String getLabel() {
        return label;
    }

    /**
     * Add or update an outgoing edge from this vertex to target with positive weight.
     *
     * @param target non-null target vertex label
     * @param weight positive edge weight
     * @return previous weight of the edge, or 0 if there was no such edge
     * @throws IllegalArgumentException if target is null or weight <= 0
     */
    public int setTarget(String target, int weight) {
        if (target == null || weight <= 0) {
            throw new IllegalArgumentException("target must be non-null and weight must be positive");
        }
        Integer prev = targets.put(target, weight);
        checkRep();
        return prev == null ? 0 : prev;
    }

    /**
     * Remove the outgoing edge from this vertex to target, if present.
     *
     * @param target target vertex label
     * @return previous weight of the edge, or 0 if there was no such edge
     */
    public int removeTarget(String target) {
        if (target == null) {
            return 0;
        }
        Integer prev = targets.remove(target);
        checkRep();
        return prev == null ? 0 : prev;
    }

    /**
     * @return a defensive copy of the outgoing edges map (target -> weight)
     */
    public Map<String, Integer> getTargets() {
        return new HashMap<>(targets);
    }

    /**
     * Returns a human-readable string representation of this vertex and its outgoing edges.
     *
     * @return formatted vertex string
     */
    @Override
    public String toString() {
        if (targets.isEmpty()) {
            return label + " -> []";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(label).append(" -> ");
        boolean first = true;
        for (Map.Entry<String, Integer> entry : targets.entrySet()) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(entry.getKey()).append(" (").append(entry.getValue()).append(")");
            first = false;
        }
        return sb.toString();
    }
}
