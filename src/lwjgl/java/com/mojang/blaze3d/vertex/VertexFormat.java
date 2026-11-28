package com.mojang.blaze3d.vertex;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.GL_LINES;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.GL_LINE_STRIP;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.GL_TRIANGLES;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.GL_TRIANGLE_FAN;
import static net.lax1dude.eaglercraft.v1_8.opengl.RealOpenGLEnums.GL_TRIANGLE_STRIP;

public final class VertexFormat {
    public enum Mode {
        LINES(GL_LINES, 2, 2, false, true),
        LINE_STRIP(GL_LINE_STRIP, 1, 2, true, false),
        DEBUG_LINES(GL_LINES, 2, 2, false, false),
        DEBUG_LINE_STRIP(GL_LINE_STRIP, 1, 2, true, false),
        TRIANGLES(GL_TRIANGLES, 3, 3, false, true),
        TRIANGLE_STRIP(GL_TRIANGLE_STRIP, 1, 3, true, false),
        TRIANGLE_FAN(GL_TRIANGLE_FAN, 1, 3, true, false),
        QUADS(GL_TRIANGLES, 4, 6, false, true);

        private final int mode;
        private final int primitiveLength;
        private final int primitiveCount;
        private final boolean connected;
        private final boolean shareVertices;

        Mode(int mode, int primitiveLength, int primitiveCount, boolean connected, boolean shareVertices) {
            this.mode = mode;
            this.primitiveLength = primitiveLength;
            this.primitiveCount = primitiveCount;
            this.connected = connected;
            this.shareVertices = shareVertices;
        }

        public int asGLMode() {
            return this.mode;
        }

        public int primitiveLength() {
            return this.primitiveLength;
        }

        public int primitiveCount() {
            return this.primitiveCount;
        }

        public boolean connectedPrimitives() {
            return this.connected;
        }

        public boolean shareVertices() {
            return this.shareVertices;
        }

        public int indexCount(int vertices) {
            if (this.primitiveLength == 1) {
                return Math.max(0, this.primitiveCount * (vertices - this.primitiveCount + 1));
            }
            return vertices / this.primitiveLength * this.primitiveCount;
        }
    }

    private final List<VertexFormatElement> elements;
    private final List<String> elementAttributeNames;
    private final Map<String, VertexFormatElement> elementMapping;
    private final int vertexSize;

    public VertexFormat(List<VertexFormatElement> elements) {
        this.elements = Collections.unmodifiableList(new ArrayList<>(elements));
        List<String> names = new ArrayList<>(elements.size());
        Map<String, VertexFormatElement> mapping = new LinkedHashMap<>();
        int size = 0;
        for (VertexFormatElement element : elements) {
            String name = element.getName();
            names.add(name);
            mapping.put(name, element);
            size += element.getByteSize();
        }
        this.elementAttributeNames = Collections.unmodifiableList(names);
        this.elementMapping = Collections.unmodifiableMap(mapping);
        this.vertexSize = size;
    }

    public List<VertexFormatElement> getElements() {
        return this.elements;
    }

    public List<String> getElementAttributeNames() {
        return this.elementAttributeNames;
    }

    public Map<String, VertexFormatElement> getElementMapping() {
        return this.elementMapping;
    }

    public int getVertexSize() {
        return this.vertexSize;
    }

    public int getIntegerSize() {
        return this.vertexSize / 4;
    }

    public int getOffset(VertexFormatElement element) {
        int offset = 0;
        for (VertexFormatElement current : this.elements) {
            if (current == element) {
                return offset;
            }
            offset += current.getByteSize();
        }
        return -1;
    }

    public boolean hasPosition() {
        return this.elements.stream().anyMatch(element -> element.getUsage() == VertexFormatElement.Usage.POSITION);
    }

    public boolean contains(VertexFormatElement element) {
        return this.elements.contains(element);
    }

    public String toString() {
        return "VertexFormat" + this.elements;
    }
}
