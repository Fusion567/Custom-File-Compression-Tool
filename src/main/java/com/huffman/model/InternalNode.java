package com.huffman.model;

/**
 * Represents an internal (branch) node in the Huffman Tree.
 * Stores references to left and right children but no byte value.
 */
public class InternalNode extends HuffmanNode {

    private static final long serialVersionUID = 1L;

    private final HuffmanNode left;
    private final HuffmanNode right;

    public InternalNode(HuffmanNode left, HuffmanNode right) {
        super(left.getFrequency() + right.getFrequency());
        this.left = left;
        this.right = right;
    }

    public HuffmanNode getLeft() {
        return left;
    }

    public HuffmanNode getRight() {
        return right;
    }

    @Override
    public boolean isLeaf() {
        return false;
    }

    @Override
    public String toString() {
        return String.format("Internal[freq=%d]", frequency);
    }
}
