package com.huffman.service;

import com.huffman.model.HuffmanNode;
import com.huffman.model.InternalNode;
import com.huffman.model.LeafNode;
import com.huffman.util.BitReader;

import java.io.*;

/**
 * Decodes a .huff file back to its original byte content.
 *
 * <h3>Algorithm</h3>
 * <ol>
 *   <li>Read and validate the file header (magic number, version).</li>
 *   <li>Reconstruct the Huffman Tree from the serialized tree metadata.</li>
 *   <li>Walk the tree bit-by-bit through the encoded payload:
 *       bit=0 → go left, bit=1 → go right.
 *       Upon reaching a leaf, emit its byte value and restart from root.</li>
 *   <li>Stop after exactly {@code originalSize} bytes have been emitted.</li>
 * </ol>
 *
 * <p>Complexity: O(n) where n = original file size.</p>
 */
public class HuffmanDecoder {

    private static final byte[] MAGIC = {'H', 'U', 'F', 'F'};
    private static final byte EXPECTED_VERSION = 0x01;

    /**
     * Decompresses a .huff file to the original byte array.
     *
     * @param inputPath path to the .huff file
     * @return the original uncompressed byte data
     * @throws IOException if the file is corrupt or unreadable
     */
    public byte[] decode(String inputPath) throws IOException {
        try (DataInputStream dis = new DataInputStream(
                new BufferedInputStream(new FileInputStream(inputPath)))) {

            // --- Read Header ---
            byte[] magic = new byte[4];
            dis.readFully(magic);
            validateMagic(magic);

            byte version = dis.readByte();
            if (version != EXPECTED_VERSION) {
                throw new IOException("Unsupported .huff version: " + version);
            }

            long originalSize = dis.readLong();
            long totalEncodedBits = dis.readLong();
            int trailingBits = dis.readUnsignedByte();
            int treeSize = dis.readInt();

            // --- Reconstruct Tree ---
            byte[] treeData = new byte[treeSize];
            dis.readFully(treeData);
            HuffmanNode root = deserializeTree(treeData);

            // --- Handle empty file ---
            if (originalSize == 0) {
                return new byte[0];
            }

            // --- Decode Payload ---
            BitReader bitReader = new BitReader(dis, totalEncodedBits);
            byte[] output = new byte[(int) originalSize];

            // Check for single-symbol tree (root is internal with one real leaf)
            if (isSingleSymbolTree(root)) {
                byte symbol = getSingleSymbol(root);
                for (int i = 0; i < originalSize; i++) {
                    output[i] = symbol;
                    // Consume one bit per symbol
                    bitReader.readBit();
                }
            } else {
                int outputIndex = 0;
                HuffmanNode current = root;

                while (outputIndex < originalSize && bitReader.hasMoreBits()) {
                    int bit = bitReader.readBit();
                    if (bit == -1) break;

                    if (bit == 0) {
                        current = ((InternalNode) current).getLeft();
                    } else {
                        current = ((InternalNode) current).getRight();
                    }

                    if (current.isLeaf()) {
                        output[outputIndex++] = ((LeafNode) current).getValue();
                        current = root; // restart from root
                    }
                }

                if (outputIndex != originalSize) {
                    throw new IOException(
                            "Data integrity error: expected " + originalSize +
                            " bytes but decoded " + outputIndex);
                }
            }

            return output;
        }
    }

    /**
     * Reconstructs the Huffman Tree from its serialized byte array.
     */
    public HuffmanNode deserializeTree(byte[] treeData) throws IOException {
        int[] index = {0}; // mutable index for recursive parsing
        return deserializeNode(treeData, index);
    }

    private HuffmanNode deserializeNode(byte[] data, int[] index) throws IOException {
        if (index[0] >= data.length) {
            throw new IOException("Corrupt tree data: unexpected end");
        }

        int marker = data[index[0]++];

        if (marker == 1) {
            // Leaf node: next byte is the value
            if (index[0] >= data.length) {
                throw new IOException("Corrupt tree data: missing leaf value");
            }
            byte value = data[index[0]++];
            return new LeafNode(value, 0); // frequency not needed for decoding
        } else if (marker == 0) {
            // Internal node: recurse left then right
            HuffmanNode left = deserializeNode(data, index);
            HuffmanNode right = deserializeNode(data, index);
            return new InternalNode(left, right);
        } else {
            throw new IOException("Corrupt tree data: invalid marker " + marker);
        }
    }

    /**
     * Detects the single-symbol edge case where one child is a dummy node.
     */
    private boolean isSingleSymbolTree(HuffmanNode root) {
        if (root.isLeaf()) return true;
        InternalNode internal = (InternalNode) root;
        // Single symbol tree: one child is a real leaf, the other is a dummy leaf with freq 0
        if (internal.getLeft().isLeaf() && internal.getRight().isLeaf()) {
            LeafNode left = (LeafNode) internal.getLeft();
            LeafNode right = (LeafNode) internal.getRight();
            return left.getFrequency() == 0 || right.getFrequency() == 0;
        }
        return false;
    }

    /**
     * Gets the single real symbol from a single-symbol tree.
     */
    private byte getSingleSymbol(HuffmanNode root) {
        if (root.isLeaf()) return ((LeafNode) root).getValue();
        InternalNode internal = (InternalNode) root;
        LeafNode left = (LeafNode) internal.getLeft();
        LeafNode right = (LeafNode) internal.getRight();
        // The real symbol is the one with frequency > 0
        // During deserialization freq is 0, so we pick the left child (original symbol)
        return left.getValue();
    }

    private void validateMagic(byte[] magic) throws IOException {
        for (int i = 0; i < 4; i++) {
            if (magic[i] != MAGIC[i]) {
                throw new IOException(
                        "Not a valid .huff file: invalid magic number. " +
                        "Expected 'HUFF', got '" + new String(magic) + "'");
            }
        }
    }
}
