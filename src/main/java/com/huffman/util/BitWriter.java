package com.huffman.util;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Efficient bit-level writer that accumulates bits into a byte buffer
 * and flushes full bytes to the underlying OutputStream.
 *
 * <h3>Bit-Packing Logic</h3>
 * <p>
 * Bits are packed MSB-first into a byte buffer. A {@code bitPosition} counter
 * tracks how many bits are currently buffered (0-7). When 8 bits accumulate,
 * the byte is flushed to the output stream and the buffer resets.
 * </p>
 * <p>
 * On {@link #close()}, any remaining partial byte is padded with trailing zeros
 * and flushed. The number of <b>valid</b> bits in this last byte is returned by
 * {@link #getTrailingBits()}, which the file header stores so the decoder knows
 * where to stop.
 * </p>
 */
public class BitWriter implements AutoCloseable {

    private final OutputStream out;
    private int buffer;       // current byte being assembled
    private int bitPosition;  // number of bits written into buffer (0-7)
    private long totalBitsWritten;
    private int trailingBits; // valid bits in the last flushed byte (1-8), 0 if none

    public BitWriter(OutputStream out) {
        this.out = out;
        this.buffer = 0;
        this.bitPosition = 0;
        this.totalBitsWritten = 0;
        this.trailingBits = 0;
    }

    /**
     * Writes a single bit (0 or 1).
     * Bits are placed MSB-first: bit 0 goes to position 7, bit 1 to position 6, etc.
     */
    public void writeBit(int bit) throws IOException {
        if (bit != 0 && bit != 1) {
            throw new IllegalArgumentException("Bit must be 0 or 1, got: " + bit);
        }
        buffer = (buffer << 1) | bit;
        bitPosition++;
        totalBitsWritten++;

        if (bitPosition == 8) {
            out.write(buffer);
            buffer = 0;
            bitPosition = 0;
        }
    }

    /**
     * Writes a string of '0' and '1' characters as individual bits.
     * Used for writing Huffman prefix codes.
     */
    public void writeBits(String bitString) throws IOException {
        for (int i = 0; i < bitString.length(); i++) {
            char c = bitString.charAt(i);
            if (c == '0') {
                writeBit(0);
            } else if (c == '1') {
                writeBit(1);
            } else {
                throw new IllegalArgumentException("Invalid bit character: " + c);
            }
        }
    }

    /**
     * Writes a full byte (8 bits), MSB first.
     */
    public void writeByte(int b) throws IOException {
        for (int i = 7; i >= 0; i--) {
            writeBit((b >> i) & 1);
        }
    }

    /**
     * Returns the number of valid bits in the last partial byte (1-8).
     * Must be called AFTER close().
     * The decoder uses this to avoid interpreting padding zeros as data.
     */
    public int getTrailingBits() {
        return trailingBits;
    }

    /**
     * Returns total number of data bits written.
     */
    public long getTotalBitsWritten() {
        return totalBitsWritten;
    }

    /**
     * Flushes any remaining bits in the buffer, padding with trailing zeros.
     */
    @Override
    public void close() throws IOException {
        if (bitPosition > 0) {
            trailingBits = bitPosition;
            // Pad remaining bits with zeros to complete the byte
            buffer <<= (8 - bitPosition);
            out.write(buffer);
        } else {
            trailingBits = 8; // last byte was fully utilized
        }
        out.flush();
    }
}
