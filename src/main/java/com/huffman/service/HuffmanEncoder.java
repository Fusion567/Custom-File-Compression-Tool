package com.huffman.service;

import com.huffman.model.HuffmanNode;
import com.huffman.model.InternalNode;
import com.huffman.model.LeafNode;
import com.huffman.util.BitWriter;

import java.io.*;
import java.util.Map;

/**
 * Encodes raw data into the custom .huff binary format.
 *
 * <h3>.huff File Format</h3>
 * <pre>
 * ┌─────────────────────────────────────────────────────────────┐
 * │  MAGIC NUMBER           │  4 bytes: "HUFF" (0x48 55 46 46) │
 * │  VERSION                │  1 byte:  0x01                    │
 * │  ORIGINAL FILE SIZE     │  8 bytes: long (big-endian)       │
 * │  TOTAL ENCODED BITS     │  8 bytes: long (big-endian)       │
 * │  TRAILING BITS          │  1 byte:  valid bits in last byte │
 * │  TREE SIZE              │  4 bytes: int  (big-endian)       │
 * │  SERIALIZED TREE        │  variable: recursive tree bytes   │
 * │  ENCODED DATA           │  variable: bit-packed payload     │
 * └─────────────────────────────────────────────────────────────┘
 * </pre>
 *
 * <h3>Tree Serialization</h3>
 * <ul>
 *   <li>Leaf node: write byte {@code 1} followed by the leaf's byte value.</li>
 *   <li>Internal node: write byte {@code 0}, then serialize left, then right.</li>
 * </ul>
 */
public class HuffmanEncoder {

    private static final byte[] MAGIC = {'H', 'U', 'F', 'F'};
    private static final byte VERSION = 0x01;

    /**
     * Compresses data and writes the .huff file.
     *
     * @param data        raw input bytes
     * @param root        root of the Huffman Tree
     * @param codeMap     byte → prefix code mapping
     * @param outputPath  path for the output .huff file
     * @throws IOException if writing fails
     */
    public void encode(byte[] data, HuffmanNode root, Map<Byte, String> codeMap,
                       String outputPath) throws IOException {

        // Phase 1: Serialize the tree to a byte array
        byte[] serializedTree = serializeTree(root);

        // Phase 2: Calculate total encoded bits
        long totalEncodedBits = 0;
        for (byte b : data) {
            String code = codeMap.get(b);
            if (code == null) {
                throw new IOException("No Huffman code found for byte: " + Byte.toUnsignedInt(b));
            }
            totalEncodedBits += code.length();
        }

        // Phase 3: Encode data bits into a temporary buffer to determine trailing bits
        ByteArrayOutputStream encodedBytesStream = new ByteArrayOutputStream();
        BitWriter bitWriter = new BitWriter(encodedBytesStream);

        for (byte b : data) {
            bitWriter.writeBits(codeMap.get(b));
        }
        bitWriter.close();

        byte[] encodedBytes = encodedBytesStream.toByteArray();
        int trailingBits = bitWriter.getTrailingBits();

        // Phase 4: Write the complete .huff file
        try (DataOutputStream dos = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(outputPath)))) {

            // Header
            dos.write(MAGIC);                       // 4 bytes: magic number
            dos.writeByte(VERSION);                  // 1 byte:  version
            dos.writeLong(data.length);              // 8 bytes: original size
            dos.writeLong(totalEncodedBits);         // 8 bytes: total encoded bits
            dos.writeByte(trailingBits);             // 1 byte:  trailing bits in last byte
            dos.writeInt(serializedTree.length);     // 4 bytes: tree data size

            // Tree metadata
            dos.write(serializedTree);

            // Encoded payload
            dos.write(encodedBytes);

            dos.flush();
        }
    }

    /**
     * Serializes the Huffman Tree to a byte array using pre-order traversal.
     * Format: leaf → [1, byteValue], internal → [0, left..., right...]
     */
    public byte[] serializeTree(HuffmanNode node) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        serializeNode(node, baos);
        return baos.toByteArray();
    }

    private void serializeNode(HuffmanNode node, ByteArrayOutputStream baos) {
        if (node == null) return;

        if (node.isLeaf()) {
            baos.write(1);  // leaf marker
            baos.write(((LeafNode) node).getValue());
        } else {
            baos.write(0);  // internal marker
            InternalNode internal = (InternalNode) node;
            serializeNode(internal.getLeft(), baos);
            serializeNode(internal.getRight(), baos);
        }
    }
}
