package com.huffman.model;

/**
 * Immutable container for compression/decompression result metrics.
 */
public class CompressionResult {

    private final String operation;       // "COMPRESS" or "DECOMPRESS"
    private final String inputPath;
    private final String outputPath;
    private final long originalSize;      // bytes
    private final long resultSize;        // bytes
    private final double compressionRatio; // percentage
    private final long processingTimeMs;  // milliseconds
    private final boolean success;
    private final String message;

    private CompressionResult(Builder builder) {
        this.operation = builder.operation;
        this.inputPath = builder.inputPath;
        this.outputPath = builder.outputPath;
        this.originalSize = builder.originalSize;
        this.resultSize = builder.resultSize;
        this.compressionRatio = builder.compressionRatio;
        this.processingTimeMs = builder.processingTimeMs;
        this.success = builder.success;
        this.message = builder.message;
    }

    // --- Getters ---

    public String getOperation() { return operation; }
    public String getInputPath() { return inputPath; }
    public String getOutputPath() { return outputPath; }
    public long getOriginalSize() { return originalSize; }
    public long getResultSize() { return resultSize; }
    public double getCompressionRatio() { return compressionRatio; }
    public long getProcessingTimeMs() { return processingTimeMs; }
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }

    // --- Builder ---

    public static class Builder {
        private String operation;
        private String inputPath;
        private String outputPath;
        private long originalSize;
        private long resultSize;
        private double compressionRatio;
        private long processingTimeMs;
        private boolean success;
        private String message;

        public Builder operation(String operation) { this.operation = operation; return this; }
        public Builder inputPath(String inputPath) { this.inputPath = inputPath; return this; }
        public Builder outputPath(String outputPath) { this.outputPath = outputPath; return this; }
        public Builder originalSize(long originalSize) { this.originalSize = originalSize; return this; }
        public Builder resultSize(long resultSize) { this.resultSize = resultSize; return this; }
        public Builder compressionRatio(double compressionRatio) { this.compressionRatio = compressionRatio; return this; }
        public Builder processingTimeMs(long processingTimeMs) { this.processingTimeMs = processingTimeMs; return this; }
        public Builder success(boolean success) { this.success = success; return this; }
        public Builder message(String message) { this.message = message; return this; }

        public CompressionResult build() {
            return new CompressionResult(this);
        }
    }
}
