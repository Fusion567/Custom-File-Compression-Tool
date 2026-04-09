package com.huffman.service;

import com.huffman.model.HuffmanNode;
import com.huffman.model.InternalNode;
import com.huffman.model.LeafNode;
import org.junit.jupiter.api.*;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for HuffmanTreeBuilder: tree construction and code generation.
 */
@DisplayName("HuffmanTreeBuilder Tests")
class HuffmanTreeBuilderTest {

    private HuffmanTreeBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new HuffmanTreeBuilder();
    }

    @Test
    @DisplayName("Empty frequency map should produce null tree")
    void testEmptyMap() {
        assertNull(builder.buildTree(new HashMap<>()));
        assertNull(builder.buildTree(null));
    }

    @Test
    @DisplayName("Single symbol should produce valid tree and code '0'")
    void testSingleSymbol() {
        Map<Byte, Integer> freq = Map.of((byte) 'A', 5);
        HuffmanNode root = builder.buildTree(freq);

        assertNotNull(root);
        assertFalse(root.isLeaf(), "Root should be internal for single symbol");

        Map<Byte, String> codes = builder.generateCodes(root);
        assertEquals(1, codes.size());
        assertTrue(codes.containsKey((byte) 'A'));
        assertEquals("0", codes.get((byte) 'A'));
    }

    @Test
    @DisplayName("Two symbols should produce codes of length 1")
    void testTwoSymbols() {
        Map<Byte, Integer> freq = Map.of((byte) 'A', 3, (byte) 'B', 7);
        HuffmanNode root = builder.buildTree(freq);

        assertNotNull(root);
        Map<Byte, String> codes = builder.generateCodes(root);
        assertEquals(2, codes.size());

        // Both codes should be length 1 ("0" and "1")
        for (String code : codes.values()) {
            assertEquals(1, code.length());
        }

        // Codes should be different
        assertNotEquals(codes.get((byte) 'A'), codes.get((byte) 'B'));
    }

    @Test
    @DisplayName("More frequent symbols should have shorter or equal codes")
    void testFrequencyOptimality() {
        Map<Byte, Integer> freq = new HashMap<>();
        freq.put((byte) 'A', 100);  // most frequent
        freq.put((byte) 'B', 50);
        freq.put((byte) 'C', 10);
        freq.put((byte) 'D', 5);    // least frequent

        HuffmanNode root = builder.buildTree(freq);
        Map<Byte, String> codes = builder.generateCodes(root);

        // 'A' should have the shortest code, 'D' the longest (or equal)
        assertTrue(codes.get((byte) 'A').length() <= codes.get((byte) 'D').length(),
                "High-frequency symbol should have shorter or equal code");
    }

    @Test
    @DisplayName("Generated codes should be prefix-free")
    void testPrefixFreeProperty() {
        Map<Byte, Integer> freq = new HashMap<>();
        freq.put((byte) 'A', 45);
        freq.put((byte) 'B', 13);
        freq.put((byte) 'C', 12);
        freq.put((byte) 'D', 16);
        freq.put((byte) 'E', 9);
        freq.put((byte) 'F', 5);

        HuffmanNode root = builder.buildTree(freq);
        Map<Byte, String> codes = builder.generateCodes(root);

        // No code should be a prefix of another
        String[] codeArray = codes.values().toArray(new String[0]);
        for (int i = 0; i < codeArray.length; i++) {
            for (int j = 0; j < codeArray.length; j++) {
                if (i != j) {
                    assertFalse(codeArray[j].startsWith(codeArray[i]),
                            "Code '" + codeArray[i] + "' is a prefix of '" + codeArray[j] + "'");
                }
            }
        }
    }

    @Test
    @DisplayName("Root frequency should equal sum of all symbol frequencies")
    void testRootFrequency() {
        Map<Byte, Integer> freq = Map.of(
                (byte) 'X', 10,
                (byte) 'Y', 20,
                (byte) 'Z', 30
        );

        HuffmanNode root = builder.buildTree(freq);
        assertEquals(60, root.getFrequency());
    }

    @Test
    @DisplayName("All 256 byte values should be handled correctly")
    void testAllByteValues() {
        Map<Byte, Integer> freq = new HashMap<>();
        for (int i = 0; i < 256; i++) {
            freq.put((byte) i, i + 1);
        }

        HuffmanNode root = builder.buildTree(freq);
        Map<Byte, String> codes = builder.generateCodes(root);

        assertEquals(256, codes.size(), "All 256 byte values should have codes");

        // Verify all codes are non-empty and contain only '0' and '1'
        for (Map.Entry<Byte, String> entry : codes.entrySet()) {
            assertFalse(entry.getValue().isEmpty(), "Code should not be empty");
            assertTrue(entry.getValue().matches("[01]+"),
                    "Code should only contain 0s and 1s: " + entry.getValue());
        }
    }
}
