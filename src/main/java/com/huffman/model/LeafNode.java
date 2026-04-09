package com.huffman.model;

/**
 * Represents a leaf node in the Huffman Tree.
 * Each leaf stores a single byte value and its frequency.
 */
public class LeafNode extends HuffmanNode {

    private static final long serialVersionUID = 1L;

    private final byte value;

    public LeafNode(byte value, int frequency) {
        super(frequency);
        this.value = value;
    }

    public byte getValue() {
        return value;
    }

    @Override
    public boolean isLeaf() {
        return true;
    }

    @Override
    public String toString() {
        int unsigned = Byte.toUnsignedInt(value);
        char displayChar = (unsigned >= 32 && unsigned < 127) ? (char) unsigned : '.';
        return String.format("Leaf[byte=0x%02X '%c', freq=%d]", unsigned, displayChar, frequency);
    }
}
