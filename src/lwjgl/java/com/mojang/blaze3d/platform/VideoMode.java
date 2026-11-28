package com.mojang.blaze3d.platform;

/**
 * Immutable description of the video mode currently applied to a monitor, as
 * reported by GLFW. Mirrors the vanilla 1.19.2 API: the {@link #write()} string
 * form is persisted in {@code options.txt} and parsed back by {@link #read(String)}.
 */
public final class VideoMode {
    private final int width;
    private final int height;
    private final int redBits;
    private final int greenBits;
    private final int blueBits;
    private final int refreshRate;

    public VideoMode(int width, int height, int redBits, int greenBits, int blueBits, int refreshRate) {
        this.width = width;
        this.height = height;
        this.redBits = redBits;
        this.greenBits = greenBits;
        this.blueBits = blueBits;
        this.refreshRate = refreshRate;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public int getRedBits() {
        return this.redBits;
    }

    public int getGreenBits() {
        return this.greenBits;
    }

    public int getBlueBits() {
        return this.blueBits;
    }

    public int getRefreshRate() {
        return this.refreshRate;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else if (other != null && this.getClass() == other.getClass()) {
            VideoMode videomode = (VideoMode) other;
            if (this.width != videomode.width) {
                return false;
            } else if (this.height != videomode.height) {
                return false;
            } else if (this.redBits != videomode.redBits) {
                return false;
            } else if (this.greenBits != videomode.greenBits) {
                return false;
            } else {
                return this.blueBits != videomode.blueBits ? false : this.refreshRate == videomode.refreshRate;
            }
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int i = this.width;
        i = 31 * i + this.height;
        i = 31 * i + this.redBits;
        i = 31 * i + this.greenBits;
        i = 31 * i + this.blueBits;
        i = 31 * i + this.refreshRate;
        return i;
    }

    @Override
    public String toString() {
        return String.format("VideoMode(%dx%d@%dHz)", this.width, this.height, this.refreshRate);
    }

    /**
     * Serialises this mode into the compact {@code widthxheight@refresh} form used
     * by {@code options.txt}. The pixel depths are part of the stored value in
     * vanilla so that the exact framebuffer format can be selected again on load.
     */
    public String write() {
        return "" + this.width + "x" + this.height + "x" + this.redBits + "x" + this.greenBits + "x"
                + this.blueBits + "@" + this.refreshRate;
    }

    /**
     * Parses the value produced by {@link #write()}. Returns {@code null} when the
     * value is not a well formed video mode, which is how vanilla treats corrupt
     * {@code fullscreenResolution} entries.
     */
    public static VideoMode read(String value) {
        if (value == null) {
            return null;
        }
        String[] refreshParts = value.split("@");
        if (refreshParts.length != 2) {
            return null;
        }

        String[] sizeParts = refreshParts[0].split("x");
        if (sizeParts.length != 5) {
            return null;
        }

        try {
            return new VideoMode(Integer.parseInt(sizeParts[0]), Integer.parseInt(sizeParts[1]),
                    Integer.parseInt(sizeParts[2]), Integer.parseInt(sizeParts[3]),
                    Integer.parseInt(sizeParts[4]), Integer.parseInt(refreshParts[1]));
        } catch (NumberFormatException numberformatexception) {
            return null;
        }
    }
}
