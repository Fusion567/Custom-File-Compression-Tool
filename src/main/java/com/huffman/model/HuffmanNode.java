package com.huffman.model;

import java.io.Serializable;

/**
 * Abstract base class for all nodes in a Huffman Tree.
 * Uses polymorphism to differentiate between leaf and internal nodes.
 * Implements Comparable for PriorityQueue ordering and Serializable for tree persistence.
 */
public abstract class HuffmanNode implements Comparable<HuffmanNode>, Serializable {

    private static final long serialVersionUID = 1L;

    protected final int frequency;

    protected HuffmanNode(int frequency) {
        this.frequency = frequency;
    }

    public int getFrequency() {
        return frequency;
    }

    /**
     * @return true if this node is a leaf (contains a byte value).
     */
    public abstract boolean isLeaf();

    /**
     * Natural ordering by frequency (ascending) for min-heap behavior in PriorityQueue.
     * Ties are broken by leaf-status to ensure deterministic tree construction.
     */
    @Override
    public int compareTo(HuffmanNode other) {
        int cmp = Integer.compare(this.frequency, other.frequency);
        if (cmp != 0) return cmp;
        // Prefer leaf nodes first when frequencies are equal for deterministic builds
        return Boolean.compare(other.isLeaf(), this.isLeaf());
    }

    @Override
    public String toString() {
        return String.format("[freq=%d, leaf=%b]", frequency, isLeaf());
    }
}
