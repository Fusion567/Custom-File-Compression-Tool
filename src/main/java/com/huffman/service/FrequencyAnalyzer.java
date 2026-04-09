package com.huffman.service;

import java.util.HashMap;
import java.util.Map;

/**
 * Analyzes raw byte data to produce a frequency table.
 * Operates on bytes (0-255) to support Text, CSV, and arbitrary Binary files.
 *
 * <p>Complexity: O(n) where n = number of bytes in the input.</p>
 */
public class FrequencyAnalyzer {

    /**
     * Counts the frequency of each byte value in the input data.
     *
     * @param data raw byte array
     * @return map from byte value to its frequency count
     */
    public Map<Byte, Integer> analyze(byte[] data) {
        Map<Byte, Integer> frequencyMap = new HashMap<>();

        for (byte b : data) {
            frequencyMap.merge(b, 1, Integer::sum);
        }

        return frequencyMap;
    }

    /**
     * Returns the number of unique symbols (byte values) in the data.
     */
    public int getUniqueSymbolCount(Map<Byte, Integer> frequencyMap) {
        return frequencyMap.size();
    }

    /**
     * Returns the most frequent byte and its count as a formatted string.
     */
    public String getMostFrequent(Map<Byte, Integer> frequencyMap) {
        return frequencyMap.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> {
                    int unsigned = Byte.toUnsignedInt(e.getKey());
                    char displayChar = (unsigned >= 32 && unsigned < 127) ? (char) unsigned : '.';
                    return String.format("0x%02X '%c' (count: %d)", unsigned, displayChar, e.getValue());
                })
                .orElse("N/A");
    }
}
