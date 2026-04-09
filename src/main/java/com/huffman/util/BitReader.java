package com.huffman.util;

import java.io.IOException;
import java.io.InputStream;

/**
 * Efficient bit-level reader that reads bytes from the underlying InputStream
 * and dispenses individual bits MSB-first.
 *
 * <h3>Bit-Unpacking Logic</h3>
 * <p>
 * Each byte read from the stream is cached in {@code buffer}. Bits are extracted
 * from bit 7 (MSB) down to bit 0 (LSB) via shifting. When all 8 bits are consumed,
 * the next byte is fetched.
 * </p>
 * <p>
 * The reader is aware of the total number of encoded bits (from the file header)
 * so it stops at exactly the right point, ignoring any padding zeros in the last byte.
 * </p>
 */
public class BitReader implements AutoCloseable {

    private final InputStream in;
    private int buffer;       // current byte being read from
    private int bitsRemaining; // bits left in current buffer byte (0-8)
    private long totalBitsRead;
    private final long totalBits; // total valid bits in the stream

    /**
     * @param in         the input stream to read bytes from
     * @param totalBits  total number of valid encoded bits (used to stop before padding)
     */
    public BitReader(InputStream in, long totalBits) {
        this.in = in;
        this.buffer = 0;
        this.bitsRemaining = 0;
        this.totalBitsRead = 0;
        this.totalBits = totalBits;
    }

    /**
     * Reads the next bit from the stream.
     *
     * @return 0 or 1, or -1 if all valid bits have been read
     */
    public int readBit() throws IOException {
        if (totalBitsRead >= totalBits) {
            return -1; // end of encoded data
        }

        if (bitsRemaining == 0) {
            int nextByte = in.read();
            if (nextByte == -1) {
                return -1; // unexpected end of stream
            }
            buffer = nextByte;
            bitsRemaining = 8;
        }

        bitsRemaining--;
        totalBitsRead++;
        return (buffer >> bitsRemaining) & 1;
    }

    /**
     * @return true if there are still valid bits to read
     */
    public boolean hasMoreBits() {
        return totalBitsRead < totalBits;
    }

    /**
     * @return the number of bits read so far
     */
    public long getTotalBitsRead() {
        return totalBitsRead;
    }

    @Override
    public void close() throws IOException {
        in.close();
    }
}
