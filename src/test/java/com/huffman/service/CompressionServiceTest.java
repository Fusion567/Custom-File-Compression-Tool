package com.huffman.service;

import com.huffman.model.CompressionResult;
import com.huffman.util.FileUtils;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-end compression/decompression tests ensuring 100% data integrity.
 */
@DisplayName("CompressionService End-to-End Tests")
class CompressionServiceTest {

    private CompressionService service;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        service = new CompressionService();
    }

    // ─── Helper ───

    private void roundTripTest(byte[] originalData, String filename) throws IOException {
        Path inputPath = tempDir.resolve(filename);
        Files.write(inputPath, originalData);

        String huffPath = inputPath.toString() + ".huff";
        String restoredPath = inputPath.toString() + ".restored";

        // Compress
        CompressionResult compressResult = service.compress(inputPath.toString(), huffPath);
        assertTrue(compressResult.isSuccess(), "Compression should succeed: " + compressResult.getMessage());
        assertTrue(Files.exists(Path.of(huffPath)), ".huff file should exist");

        // Decompress
        CompressionResult decompressResult = service.decompress(huffPath, restoredPath);
        assertTrue(decompressResult.isSuccess(), "Decompression should succeed: " + decompressResult.getMessage());
        assertTrue(Files.exists(Path.of(restoredPath)), "Restored file should exist");

        // Verify byte-for-byte equality
        byte[] restored = Files.readAllBytes(Path.of(restoredPath));
        assertArrayEquals(originalData, restored,
                "Decompressed data must be byte-for-byte identical to original");
    }

    // ─── Test Cases ───

    @Test
    @DisplayName("Empty file round-trip")
    void testEmptyFile() throws IOException {
        roundTripTest(new byte[0], "empty.txt");
    }

    @Test
    @DisplayName("Single byte file")
    void testSingleByte() throws IOException {
        roundTripTest(new byte[]{0x42}, "single.bin");
    }

    @Test
    @DisplayName("Highly repetitive data (best case for Huffman)")
    void testRepetitiveData() throws IOException {
        byte[] data = new byte[10_000];
        java.util.Arrays.fill(data, (byte) 'A');
        roundTripTest(data, "repetitive.txt");
    }

    @Test
    @DisplayName("English text compression")
    void testEnglishText() throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            sb.append("The quick brown fox jumps over the lazy dog. ");
            sb.append("Huffman coding provides optimal prefix-free codes. ");
        }
        roundTripTest(sb.toString().getBytes(), "english.txt");
    }

    @Test
    @DisplayName("CSV data compression")
    void testCSVData() throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("id,name,value,category\n");
        Random rand = new Random(42);
        for (int i = 0; i < 500; i++) {
            sb.append(i).append(",item_").append(i)
              .append(",").append(rand.nextInt(10000))
              .append(",cat_").append(rand.nextInt(5))
              .append("\n");
        }
        roundTripTest(sb.toString().getBytes(), "data.csv");
    }

    @Test
    @DisplayName("Random binary data (worst case for Huffman)")
    void testRandomBinaryData() throws IOException {
        Random rand = new Random(12345);
        byte[] data = new byte[5_000];
        rand.nextBytes(data);
        roundTripTest(data, "random.bin");
    }

    @Test
    @DisplayName("All 256 byte values present")
    void testAllByteValues() throws IOException {
        byte[] data = new byte[256 * 10];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 256);
        }
        roundTripTest(data, "all_bytes.bin");
    }

    @Test
    @DisplayName("Two unique symbols")
    void testTwoSymbols() throws IOException {
        byte[] data = new byte[1000];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 2 == 0 ? 'X' : 'Y');
        }
        roundTripTest(data, "two_symbols.bin");
    }

    @Test
    @DisplayName("Large file (1MB) round-trip")
    void testLargeFile() throws IOException {
        // Generate 1MB of semi-random text data
        StringBuilder sb = new StringBuilder();
        Random rand = new Random(999);
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 \n\t,.!?";
        for (int i = 0; i < 1_000_000; i++) {
            sb.append(chars.charAt(rand.nextInt(chars.length())));
        }
        roundTripTest(sb.toString().getBytes(), "large.txt");
    }

    @Test
    @DisplayName("Binary data with null bytes")
    void testNullBytes() throws IOException {
        byte[] data = new byte[500];
        // Mix of null bytes and other data
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 3 == 0 ? 0 : i);
        }
        roundTripTest(data, "nullbytes.bin");
    }

    @Test
    @DisplayName("File not found should return error result")
    void testFileNotFound() {
        CompressionResult result = service.compress("nonexistent_file.txt", null);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("not found"));
    }

    @Test
    @DisplayName("Invalid .huff file should fail gracefully")
    void testCorruptHuffFile() throws IOException {
        Path fakePath = tempDir.resolve("fake.huff");
        Files.write(fakePath, "This is not a valid huff file".getBytes());

        CompressionResult result = service.decompress(fakePath.toString(), null);
        assertFalse(result.isSuccess());
    }

    @Test
    @DisplayName("Compression should reduce size for text data")
    void testCompressionRatio() throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 500; i++) {
            sb.append("Huffman coding is an efficient lossless compression algorithm. ");
        }
        byte[] data = sb.toString().getBytes();

        Path inputPath = tempDir.resolve("ratio_test.txt");
        Files.write(inputPath, data);

        String huffPath = inputPath.toString() + ".huff";
        CompressionResult result = service.compress(inputPath.toString(), huffPath);

        assertTrue(result.isSuccess());
        assertTrue(result.getCompressionRatio() > 0,
                "Compression ratio should be positive for text data");
        assertTrue(result.getResultSize() < result.getOriginalSize(),
                "Compressed size should be smaller than original for text data");
    }

    @Test
    @DisplayName("Metrics should report valid processing time")
    void testProcessingTime() throws IOException {
        byte[] data = "Performance test data.".getBytes();
        Path inputPath = tempDir.resolve("perf.txt");
        Files.write(inputPath, data);

        CompressionResult result = service.compress(inputPath.toString(), null);
        assertTrue(result.isSuccess());
        assertTrue(result.getProcessingTimeMs() >= 0,
                "Processing time should be non-negative");
    }
}
