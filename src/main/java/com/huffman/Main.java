package com.huffman;

import com.huffman.ui.ConsoleUI;

/**
 * Entry point for the Huffman Compression Tool.
 */
public class Main {

    public static void main(String[] args) {
        // If command-line arguments are provided, run in non-interactive mode
        if (args.length >= 2) {
            handleCommandLine(args);
            return;
        }

        // Otherwise, launch the interactive console UI
        ConsoleUI ui = new ConsoleUI();
        ui.start();
    }

    /**
     * Non-interactive CLI mode.
     * Usage:
     *   java -cp ... com.huffman.Main compress   <inputFile> [outputFile]
     *   java -cp ... com.huffman.Main decompress <inputFile> [outputFile]
     */
    private static void handleCommandLine(String[] args) {
        String command = args[0].toLowerCase();
        String inputPath = args[1];
        String outputPath = args.length >= 3 ? args[2] : null;

        com.huffman.service.CompressionService service = new com.huffman.service.CompressionService();
        com.huffman.model.CompressionResult result;

        switch (command) {
            case "compress":
            case "c":
                result = service.compress(inputPath, outputPath);
                break;
            case "decompress":
            case "d":
                result = service.decompress(inputPath, outputPath);
                break;
            default:
                System.err.println("Unknown command: " + command);
                System.err.println("Usage: compress|decompress <input> [output]");
                System.exit(1);
                return;
        }

        if (result.isSuccess()) {
            System.out.printf("[%s] %s -> %s%n", result.getOperation(),
                    result.getInputPath(), result.getOutputPath());
            System.out.printf("  Original: %d bytes | Result: %d bytes | Ratio: %.2f%% | Time: %d ms%n",
                    result.getOriginalSize(), result.getResultSize(),
                    result.getCompressionRatio(), result.getProcessingTimeMs());
        } else {
            System.err.println("FAILED: " + result.getMessage());
            System.exit(1);
        }
    }
}
