package com.huffman.util;

import org.junit.jupiter.api.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for BitWriter and BitReader — the bit-level I/O layer.
 */
@DisplayName("Bit I/O Tests")
class BitIOTest {

    @Test
    @DisplayName("Write and read individual bits")
    void testSingleBits() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        BitWriter writer = new BitWriter(baos);

        // Write: 1 0 1 1 0 0 1 0 = 0xB2
        writer.writeBit(1);
        writer.writeBit(0);
        writer.writeBit(1);
        writer.writeBit(1);
        writer.writeBit(0);
        writer.writeBit(0);
        writer.writeBit(1);
        writer.writeBit(0);
        writer.close();

        byte[] result = baos.toByteArray();
        assertEquals(1, result.length);
        assertEquals((byte) 0xB2, result[0]);
        assertEquals(8, writer.getTrailingBits());
    }

    @Test
    @DisplayName("Partial byte should be padded with zeros")
    void testPartialByte() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        BitWriter writer = new BitWriter(baos);

        // Write 3 bits: 1 1 0
        writer.writeBit(1);
        writer.writeBit(1);
        writer.writeBit(0);
        writer.close();

        byte[] result = baos.toByteArray();
        assertEquals(1, result.length);
        // 1 1 0 00000 → 0b11000000 = 0xC0
        assertEquals((byte) 0xC0, result[0]);
        assertEquals(3, writer.getTrailingBits());
    }

    @Test
    @DisplayName("Write bit string")
    void testWriteBitString() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        BitWriter writer = new BitWriter(baos);

        writer.writeBits("10110010");
        writer.close();

        byte[] result = baos.toByteArray();
        assertEquals(1, result.length);
        assertEquals((byte) 0xB2, result[0]);
    }

    @Test
    @DisplayName("BitWriter and BitReader round-trip")
    void testRoundTrip() throws IOException {
        String bits = "101100101110001";  // 15 bits → 2 bytes with 1 bit padding

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        BitWriter writer = new BitWriter(baos);
        writer.writeBits(bits);
        writer.close();

        long totalBits = writer.getTotalBitsWritten();
        assertEquals(15, totalBits);

        byte[] encoded = baos.toByteArray();
        assertEquals(2, encoded.length);

        // Read back
        BitReader reader = new BitReader(new ByteArrayInputStream(encoded), totalBits);
        StringBuilder readBits = new StringBuilder();
        while (reader.hasMoreBits()) {
            int bit = reader.readBit();
            if (bit == -1) break;
            readBits.append(bit);
        }
        reader.close();

        assertEquals(bits, readBits.toString());
    }

    @Test
    @DisplayName("BitReader should stop at totalBits boundary")
    void testBitReaderBoundary() throws IOException {
        // Write 5 bits, pad to 1 byte
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        BitWriter writer = new BitWriter(baos);
        writer.writeBits("10101");
        writer.close();

        byte[] encoded = baos.toByteArray();

        // Reader should only read 5 valid bits, not 8
        BitReader reader = new BitReader(new ByteArrayInputStream(encoded), 5);
        int count = 0;
        while (reader.hasMoreBits()) {
            int bit = reader.readBit();
            if (bit == -1) break;
            count++;
        }
        reader.close();

        assertEquals(5, count, "Should read exactly 5 bits, not the padding");
    }

    @Test
    @DisplayName("Empty bit stream")
    void testEmptyStream() throws IOException {
        BitReader reader = new BitReader(new ByteArrayInputStream(new byte[0]), 0);
        assertFalse(reader.hasMoreBits());
        assertEquals(-1, reader.readBit());
        reader.close();
    }

    @Test
    @DisplayName("Multi-byte write and read")
    void testMultiByteRoundTrip() throws IOException {
        String longBits = "11001010" + "01101001" + "111";  // 19 bits

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        BitWriter writer = new BitWriter(baos);
        writer.writeBits(longBits);
        writer.close();

        assertEquals(19, writer.getTotalBitsWritten());
        byte[] encoded = baos.toByteArray();
        assertEquals(3, encoded.length);  // 19 bits → 3 bytes

        BitReader reader = new BitReader(new ByteArrayInputStream(encoded), 19);
        StringBuilder sb = new StringBuilder();
        while (reader.hasMoreBits()) {
            int bit = reader.readBit();
            if (bit == -1) break;
            sb.append(bit);
        }
        reader.close();

        assertEquals(longBits, sb.toString());
    }

    @Test
    @DisplayName("Invalid bit value should throw exception")
    void testInvalidBit() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        BitWriter writer = new BitWriter(baos);

        assertThrows(IllegalArgumentException.class, () -> writer.writeBit(2));
        assertThrows(IllegalArgumentException.class, () -> writer.writeBit(-1));
    }
}
