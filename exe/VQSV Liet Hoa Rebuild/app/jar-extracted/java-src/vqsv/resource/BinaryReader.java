/*
 * Decompiled with CFR 0.152.
 */
package vqsv.resource;

import java.nio.file.Path;
import java.util.Arrays;
import vqsv.resource.ResourceException;

public final class BinaryReader {
    private final byte[] data;
    private final String sourceName;
    private int position;

    public BinaryReader(byte[] byArray, String string) {
        this.data = Arrays.copyOf(byArray, byArray.length);
        this.sourceName = string;
    }

    public static BinaryReader of(byte[] byArray, Path path) {
        return new BinaryReader(byArray, path.toString());
    }

    public int length() {
        return this.data.length;
    }

    public int position() {
        return this.position;
    }

    public int remaining() {
        return this.data.length - this.position;
    }

    public boolean hasRemaining() {
        return this.remaining() > 0;
    }

    public void seek(int n) {
        if (n < 0 || n > this.data.length) {
            throw this.error("seek outside file: " + n);
        }
        this.position = n;
    }

    public void skip(int n) {
        this.seek(this.position + n);
    }

    public byte readByte() {
        this.require(1);
        return this.data[this.position++];
    }

    public int readUnsignedByte() {
        return this.readByte() & 0xFF;
    }

    public short readShort() {
        return (short)this.readUnsignedShort();
    }

    public int readUnsignedShort() {
        this.require(2);
        int n = (this.data[this.position] & 0xFF) << 8 | this.data[this.position + 1] & 0xFF;
        this.position += 2;
        return n;
    }

    public int readInt() {
        this.require(4);
        int n = (this.data[this.position] & 0xFF) << 24 | (this.data[this.position + 1] & 0xFF) << 16 | (this.data[this.position + 2] & 0xFF) << 8 | this.data[this.position + 3] & 0xFF;
        this.position += 4;
        return n;
    }

    public long readUnsignedInt() {
        return (long)this.readInt() & 0xFFFFFFFFL;
    }

    public byte[] readBytes(int n) {
        this.require(n);
        byte[] byArray = Arrays.copyOfRange(this.data, this.position, this.position + n);
        this.position += n;
        return byArray;
    }

    public BinaryReader slice(int n, String string) {
        return new BinaryReader(this.readBytes(n), this.sourceName + ":" + string);
    }

    private void require(int n) {
        if (n < 0) {
            throw this.error("negative read size: " + n);
        }
        if (this.remaining() < n) {
            throw this.error("unexpected EOF at " + this.position + ", need " + n + " bytes, remaining " + this.remaining());
        }
    }

    private ResourceException error(String string) {
        return new ResourceException(this.sourceName + ": " + string);
    }
}

