package com.huffman.util;

import java.io.*;
import java.nio.file.*;

/**
 * Utility class for common file I/O operations.
 */
public final class FileUtils {

    public static final String HUFF_EXTENSION = ".huff";

    private FileUtils() {
        // Utility class — no instantiation
    }

    /**
     * Reads all bytes from a file into a byte array.
     */
    public static byte[] readAllBytes(String filePath) throws IOException {
        return Files.readAllBytes(Paths.get(filePath));
    }

    /**
     * Writes a byte array to a file, creating parent directories if needed.
     */
    public static void writeAllBytes(String filePath, byte[] data) throws IOException {
        Path path = Paths.get(filePath);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.write(path, data);
    }

    /**
     * Returns the file size in bytes.
     */
    public static long getFileSize(String filePath) throws IOException {
        return Files.size(Paths.get(filePath));
    }

    /**
     * Computes the default output path for compression.
     * e.g., "data.txt" -> "data.txt.huff"
     */
    public static String getCompressedPath(String inputPath) {
        return inputPath + HUFF_EXTENSION;
    }

    /**
     * Computes the default output path for decompression.
     * e.g., "data.txt.huff" -> "data.txt"
     * If the file doesn't end with .huff, appends ".decompressed"
     */
    public static String getDecompressedPath(String inputPath) {
        if (inputPath.endsWith(HUFF_EXTENSION)) {
            return inputPath.substring(0, inputPath.length() - HUFF_EXTENSION.length());
        }
        return inputPath + ".decompressed";
    }

    /**
     * Checks if a file exists.
     */
    public static boolean exists(String filePath) {
        return Files.exists(Paths.get(filePath));
    }

    /**
     * Returns a human-readable file size string.
     */
    public static String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format("%.2f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024) return String.format("%.2f MB", mb);
        double gb = mb / 1024.0;
        return String.format("%.2f GB", gb);
    }

    /**
     * Gets the file extension (e.g., "txt", "csv", "bin").
     */
    public static String getExtension(String filePath) {
        int lastDot = filePath.lastIndexOf('.');
        if (lastDot == -1 || lastDot == filePath.length() - 1) return "";
        return filePath.substring(lastDot + 1).toLowerCase();
    }
}
