package com.mojang.blaze3d.vertex;

import java.util.Locale;

public final class VertexFormatElement {
    public enum Type {
        FLOAT(4, "Float"),
        UINT(4, "Unsigned Int"),
        INT(4, "Int"),
        USHORT(2, "Unsigned Short"),
        SHORT(2, "Short"),
        UBYTE(1, "Unsigned Byte"),
        BYTE(1, "Byte");

        private final int size;
        private final String name;

        Type(int size, String name) {
            this.size = size;
            this.name = name;
        }

        public int getSize() {
            return this.size;
        }

        public String getName() {
            return this.name;
        }
    }

    public enum Usage {
        POSITION("Position"),
        NORMAL("Normal"),
        COLOR("Vertex Color"),
        UV("UV"),
        PADDING("Padding"),
        GENERIC("Generic");

        private final String name;

        Usage(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        public String getAttributeName(int index) {
            switch (this) {
                case POSITION: return "Position";
                case NORMAL: return "Normal";
                case COLOR: return "Color";
                case UV: return "UV" + index;
                case GENERIC: return "Generic" + index;
                default: return "Padding";
            }
        }
    }

    private final int id;
    private final int index;
    private final Type type;
    private final Usage usage;
    private final int count;

    public VertexFormatElement(int id, Type type, Usage usage, int count) {
        if (count < 1 || count > 4) {
            throw new IllegalArgumentException("Vertex attribute count must be between 1 and 4");
        }
        this.id = id;
        this.index = usage == Usage.UV ? id - 2 : 0;
        this.type = type;
        this.usage = usage;
        this.count = count;
    }

    public int getId() {
        return this.id;
    }

    public int getIndex() {
        return this.index;
    }

    public Type getType() {
        return this.type;
    }

    public Usage getUsage() {
        return this.usage;
    }

    public int getCount() {
        return this.count;
    }

    public int getByteSize() {
        return this.type.getSize() * this.count;
    }

    public String getName() {
        return this.usage.getAttributeName(this.index);
    }

    public String toString() {
        return this.count + "," + this.type.name().toLowerCase(Locale.ROOT) + "," + this.usage.name().toLowerCase(Locale.ROOT);
    }
}
