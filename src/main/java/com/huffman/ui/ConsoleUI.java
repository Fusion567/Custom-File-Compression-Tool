package com.huffman.ui;

import com.huffman.model.CompressionResult;
import com.huffman.service.CompressionService;
import com.huffman.util.FileUtils;

import java.util.Scanner;

/**
 * Console-based user interface for the Huffman Compression Tool.
 * Displays a styled menu, collects input, and renders real-time metrics.
 */
public class ConsoleUI {

    // ANSI escape codes for terminal colors
    private static final String RESET   = "\033[0m";
    private static final String BOLD    = "\033[1m";
    private static final String DIM     = "\033[2m";
    private static final String CYAN    = "\033[36m";
    private static final String GREEN   = "\033[32m";
    private static final String YELLOW  = "\033[33m";
    private static final String RED     = "\033[31m";
    private static final String MAGENTA = "\033[35m";
    private static final String BLUE    = "\033[34m";
    private static final String WHITE   = "\033[97m";
    private static final String BG_DARK = "\033[48;5;234m";

    private final CompressionService service;
    private final Scanner scanner;

    public ConsoleUI() {
        this.service = new CompressionService();
        this.scanner = new Scanner(System.in);
    }

    /**
     * Starts the interactive console application.
     */
    public void start() {
        printBanner();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Select option");

            switch (choice.trim()) {
                case "1":
                    handleCompress();
                    break;
                case "2":
                    handleDecompress();
                    break;
                case "3":
                    handleVerify();
                    break;
                case "4":
                    handleFileInfo();
                    break;
                case "0":
                    running = false;
                    printExitMessage();
                    break;
                default:
                    printError("Invalid option. Please enter 0-4.");
            }
        }

        scanner.close();
    }

    // ─────────────────────────────────────────────────────────
    // Menu Handlers
    // ─────────────────────────────────────────────────────────

    private void handleCompress() {
        printSectionHeader("COMPRESSION");

        String inputPath = prompt("Input file path");
        if (inputPath.isEmpty()) {
            printError("Path cannot be empty.");
            return;
        }
        // Remove surrounding quotes if the user drags a file into the terminal
        inputPath = inputPath.replace("\"", "").trim();

        if (!FileUtils.exists(inputPath)) {
            printError("File not found: " + inputPath);
            return;
        }

        String outputPath = prompt("Output path (Enter for default)");
        outputPath = outputPath.isEmpty() ? null : outputPath.replace("\"", "").trim();

        printProcessing("Compressing");

        CompressionResult result = service.compress(inputPath, outputPath);
        printResult(result);
    }

    private void handleDecompress() {
        printSectionHeader("DECOMPRESSION");

        String inputPath = prompt("Input .huff file path");
        if (inputPath.isEmpty()) {
            printError("Path cannot be empty.");
            return;
        }
        inputPath = inputPath.replace("\"", "").trim();

        if (!FileUtils.exists(inputPath)) {
            printError("File not found: " + inputPath);
            return;
        }

        String outputPath = prompt("Output path (Enter for default)");
        outputPath = outputPath.isEmpty() ? null : outputPath.replace("\"", "").trim();

        printProcessing("Decompressing");

        CompressionResult result = service.decompress(inputPath, outputPath);
        printResult(result);
    }

    private void handleVerify() {
        printSectionHeader("INTEGRITY VERIFICATION");

        String originalPath = prompt("Original file path");
        String decompressedPath = prompt("Decompressed file path");

        originalPath = originalPath.replace("\"", "").trim();
        decompressedPath = decompressedPath.replace("\"", "").trim();

        try {
            byte[] original = FileUtils.readAllBytes(originalPath);
            byte[] decompressed = FileUtils.readAllBytes(decompressedPath);

            if (original.length != decompressed.length) {
                printError(String.format("SIZE MISMATCH: Original=%d bytes, Decompressed=%d bytes",
                        original.length, decompressed.length));
                return;
            }

            boolean identical = true;
            int firstDiff = -1;
            for (int i = 0; i < original.length; i++) {
                if (original[i] != decompressed[i]) {
                    identical = false;
                    firstDiff = i;
                    break;
                }
            }

            System.out.println();
            if (identical) {
                System.out.println(GREEN + BOLD +
                        "  ✓ VERIFIED: Files are byte-for-byte identical! 100% data integrity." +
                        RESET);
            } else {
                printError("DATA MISMATCH at byte offset " + firstDiff +
                        String.format(" (original=0x%02X, decompressed=0x%02X)",
                                Byte.toUnsignedInt(original[firstDiff]),
                                Byte.toUnsignedInt(decompressed[firstDiff])));
            }
            System.out.println();

        } catch (Exception e) {
            printError("Verification failed: " + e.getMessage());
        }
    }

    private void handleFileInfo() {
        printSectionHeader("FILE INFORMATION");

        String filePath = prompt("File path");
        filePath = filePath.replace("\"", "").trim();

        try {
            long size = FileUtils.getFileSize(filePath);
            String ext = FileUtils.getExtension(filePath);

            System.out.println();
            System.out.println(DIM + "  ┌─────────────────────────────────────────────┐" + RESET);
            System.out.printf(DIM + "  │" + RESET + "  Path       : " + WHITE + "%-28s" + DIM + "│%n" + RESET, filePath);
            System.out.printf(DIM + "  │" + RESET + "  Size       : " + CYAN + "%-28s" + DIM + "│%n" + RESET, FileUtils.formatSize(size) + " (" + size + " bytes)");
            System.out.printf(DIM + "  │" + RESET + "  Extension  : " + YELLOW + "%-28s" + DIM + "│%n" + RESET, ext.isEmpty() ? "none" : "." + ext);
            System.out.printf(DIM + "  │" + RESET + "  Type       : " + MAGENTA + "%-28s" + DIM + "│%n" + RESET, detectFileType(ext));
            System.out.println(DIM + "  └─────────────────────────────────────────────┘" + RESET);
            System.out.println();

        } catch (Exception e) {
            printError("Could not read file: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────
    // UI Rendering
    // ─────────────────────────────────────────────────────────

    private void printBanner() {
        System.out.println();
        System.out.println(CYAN + BOLD +
                "  ╔══════════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(CYAN + BOLD +
                "  ║                                                              ║" + RESET);
        System.out.println(CYAN + BOLD +
                "  ║       ██╗  ██╗██╗   ██╗███████╗███████╗                      ║" + RESET);
        System.out.println(CYAN + BOLD +
                "  ║       ██║  ██║██║   ██║██╔════╝██╔════╝                      ║" + RESET);
        System.out.println(CYAN + BOLD +
                "  ║       ███████║██║   ██║█████╗  █████╗                        ║" + RESET);
        System.out.println(CYAN + BOLD +
                "  ║       ██╔══██║██║   ██║██╔══╝  ██╔══╝                        ║" + RESET);
        System.out.println(CYAN + BOLD +
                "  ║       ██║  ██║╚██████╔╝██║     ██║                           ║" + RESET);
        System.out.println(CYAN + BOLD +
                "  ║       ╚═╝  ╚═╝ ╚═════╝ ╚═╝     ╚═╝                          ║" + RESET);
        System.out.println(CYAN + BOLD +
                "  ║                                                              ║" + RESET);
        System.out.println(CYAN +
                "  ║    " + WHITE + BOLD + "Huffman Compression Tool" + CYAN + "   v1.0                        ║" + RESET);
        System.out.println(CYAN +
                "  ║    " + DIM + "Lossless • Binary-Safe • O(n log n)" + CYAN + "                  ║" + RESET);
        System.out.println(CYAN + BOLD +
                "  ║                                                              ║" + RESET);
        System.out.println(CYAN + BOLD +
                "  ╚══════════════════════════════════════════════════════════════╝" + RESET);
        System.out.println();
    }

    private void printMenu() {
        System.out.println(DIM + "  ─────────────────────────────────────────────" + RESET);
        System.out.println(BOLD + "  MAIN MENU" + RESET);
        System.out.println(DIM + "  ─────────────────────────────────────────────" + RESET);
        System.out.println("  " + CYAN + "[1]" + RESET + "  Compress a file");
        System.out.println("  " + CYAN + "[2]" + RESET + "  Decompress a .huff file");
        System.out.println("  " + CYAN + "[3]" + RESET + "  Verify data integrity");
        System.out.println("  " + CYAN + "[4]" + RESET + "  File information");
        System.out.println("  " + RED  + "[0]" + RESET + "  Exit");
        System.out.println(DIM + "  ─────────────────────────────────────────────" + RESET);
    }

    private void printSectionHeader(String title) {
        System.out.println();
        System.out.println(BLUE + BOLD + "  ▸ " + title + RESET);
        System.out.println(DIM + "  ─────────────────────────────────────────────" + RESET);
    }

    private void printResult(CompressionResult result) {
        System.out.println();

        if (!result.isSuccess()) {
            printError(result.getMessage());
            return;
        }

        String borderColor = result.getOperation().equals("COMPRESS") ? GREEN : MAGENTA;

        System.out.println(borderColor + BOLD +
                "  ┌─────────────────────── RESULT ───────────────────────┐" + RESET);
        System.out.println(borderColor +
                "  │" + RESET + "                                                       " + borderColor + "│" + RESET);

        System.out.printf(borderColor + "  │" + RESET +
                "   Operation        : " + WHITE + BOLD + "%-22s" + RESET +
                "          " + borderColor + "│%n" + RESET, result.getOperation());

        System.out.printf(borderColor + "  │" + RESET +
                "   Original Size    : " + CYAN + "%-22s" + RESET +
                "          " + borderColor + "│%n" + RESET,
                FileUtils.formatSize(result.getOriginalSize()) +
                " (" + result.getOriginalSize() + " B)");

        String resultLabel = result.getOperation().equals("COMPRESS")
                ? "   Compressed Size  : "
                : "   Restored Size    : ";
        System.out.printf(borderColor + "  │" + RESET +
                resultLabel + CYAN + "%-22s" + RESET +
                "          " + borderColor + "│%n" + RESET,
                FileUtils.formatSize(result.getResultSize()) +
                " (" + result.getResultSize() + " B)");

        String ratioColor = result.getCompressionRatio() > 30 ? GREEN : YELLOW;
        System.out.printf(borderColor + "  │" + RESET +
                "   Compression Ratio: " + ratioColor + BOLD + "%-22s" + RESET +
                "          " + borderColor + "│%n" + RESET,
                String.format("%.2f%%", result.getCompressionRatio()));

        System.out.printf(borderColor + "  │" + RESET +
                "   Processing Time  : " + YELLOW + "%-22s" + RESET +
                "          " + borderColor + "│%n" + RESET,
                result.getProcessingTimeMs() + " ms");

        System.out.printf(borderColor + "  │" + RESET +
                "   Output File      : " + DIM + "%-22s" + RESET +
                "          " + borderColor + "│%n" + RESET,
                truncatePath(result.getOutputPath(), 22));

        System.out.println(borderColor +
                "  │" + RESET + "                                                       " + borderColor + "│" + RESET);
        System.out.println(borderColor +
                "  │" + RESET + "   " + GREEN + "✓ " + result.getMessage() + RESET +
                padRight("", 52 - result.getMessage().length() - 2) +
                borderColor + "│" + RESET);
        System.out.println(borderColor + BOLD +
                "  └─────────────────────────────────────────────────────┘" + RESET);
        System.out.println();
    }

    private String prompt(String label) {
        System.out.print("  " + YELLOW + "? " + RESET + label + ": ");
        return scanner.nextLine().trim();
    }

    private void printProcessing(String action) {
        System.out.println();
        System.out.println("  " + DIM + "⏳ " + action + "..." + RESET);
    }

    private void printError(String message) {
        System.out.println();
        System.out.println("  " + RED + BOLD + "✗ ERROR: " + RESET + RED + message + RESET);
        System.out.println();
    }

    private void printExitMessage() {
        System.out.println();
        System.out.println(DIM + "  Thank you for using Huffman Compression Tool. Goodbye!" + RESET);
        System.out.println();
    }

    private String detectFileType(String ext) {
        switch (ext.toLowerCase()) {
            case "txt":  return "Text File";
            case "csv":  return "CSV Data File";
            case "json": return "JSON File";
            case "xml":  return "XML File";
            case "html": return "HTML File";
            case "log":  return "Log File";
            case "bin":  return "Binary File";
            case "dat":  return "Data File";
            case "huff": return "Huffman Compressed File";
            case "jpg": case "jpeg": case "png": case "gif": return "Image File";
            case "pdf":  return "PDF Document";
            case "zip": case "gz": case "tar": return "Archive File";
            default:     return "Unknown / Binary";
        }
    }

    private String truncatePath(String path, int maxLen) {
        if (path == null) return "N/A";
        if (path.length() <= maxLen) return path;
        return "..." + path.substring(path.length() - maxLen + 3);
    }

    private String padRight(String str, int len) {
        if (len <= 0) return "";
        return String.format("%-" + len + "s", str);
    }
}
