package com.huffman.service;

import org.junit.jupiter.api.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for FrequencyAnalyzer.
 */
@DisplayName("FrequencyAnalyzer Tests")
class FrequencyAnalyzerTest {

    private FrequencyAnalyzer analyzer;

    @BeforeEach
    void setUp() {
        analyzer = new FrequencyAnalyzer();
    }

    @Test
    @DisplayName("Empty data should produce empty frequency map")
    void testEmptyData() {
        Map<Byte, Integer> result = analyzer.analyze(new byte[0]);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Single byte should have frequency 1")
    void testSingleByte() {
        Map<Byte, Integer> result = analyzer.analyze(new byte[]{42});
        assertEquals(1, result.size());
        assertEquals(1, result.get((byte) 42));
    }

    @Test
    @DisplayName("Repeated bytes should be counted correctly")
    void testRepeatedBytes() {
        byte[] data = "aaabbbcc".getBytes();
        Map<Byte, Integer> result = analyzer.analyze(data);

        assertEquals(3, result.size());
        assertEquals(3, result.get((byte) 'a'));
        assertEquals(3, result.get((byte) 'b'));
        assertEquals(2, result.get((byte) 'c'));
    }

    @Test
    @DisplayName("Binary data with all 256 byte values")
    void testAllByteValues() {
        byte[] data = new byte[256];
        for (int i = 0; i < 256; i++) {
            data[i] = (byte) i;
        }

        Map<Byte, Integer> result = analyzer.analyze(data);
        assertEquals(256, result.size());
        for (int i = 0; i < 256; i++) {
            assertEquals(1, result.get((byte) i));
        }
    }

    @Test
    @DisplayName("Uniform data should have single entry with correct count")
    void testUniformData() {
        byte[] data = new byte[1000];
        java.util.Arrays.fill(data, (byte) 0xFF);

        Map<Byte, Integer> result = analyzer.analyze(data);
        assertEquals(1, result.size());
        assertEquals(1000, result.get((byte) 0xFF));
    }

    @Test
    @DisplayName("Unique symbol count should match map size")
    void testUniqueSymbolCount() {
        byte[] data = "hello world".getBytes();
        Map<Byte, Integer> result = analyzer.analyze(data);
        assertEquals(result.size(), analyzer.getUniqueSymbolCount(result));
    }
}
