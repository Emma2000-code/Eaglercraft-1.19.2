package com.mojang.blaze3d.platform;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.function.Supplier;

public final class PngInfo {
    private static final int PNG_SIGNATURE = 0x89504E47;
    public final int width;
    public final int height;

    public PngInfo(Supplier<String> resourceName, InputStream input) throws IOException {
        DataInputStream data = new DataInputStream(input);
        int signature = data.readInt();
        int signatureTail = data.readInt();
        int headerLength = data.readInt();
        int headerType = data.readInt();
        if (signature != PNG_SIGNATURE || signatureTail != 0x0D0A1A0A
                || headerLength != 13 || headerType != 0x49484452) {
            throw new IOException("Invalid PNG header for " + resourceName.get());
        }

        this.width = data.readInt();
        this.height = data.readInt();
        if (this.width <= 0 || this.height <= 0) {
            throw new IOException("Invalid PNG dimensions for " + resourceName.get());
        }
    }
}
