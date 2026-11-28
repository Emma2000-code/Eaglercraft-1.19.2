package com.mojang.blaze3d.platform;

import java.util.ArrayList;
import java.util.List;
import org.lwjgl.opengles.GLES;
import org.lwjgl.opengles.GLES20;
import org.lwjgl.opengles.KHRDebug;
import org.lwjgl.system.MemoryUtil;

/**
 * Captures OpenGL debug output. When the user raises {@code glDebugVerbosity} in
 * {@code options.txt} the driver is asked to route KHR_debug messages here, and
 * the most recent messages are surfaced alongside crash reports and inside the
 * "unsupported resolution" dialogue.
 *
 * <p>Debug output is only wired up when the context actually exposes the
 * KHR_debug extension; otherwise {@link #isDebugEnabled()} reports false and the
 * capture list stays empty rather than fabricating messages.
 */
public class GlDebug {
    private static final int MAX_MESSAGES = 10;
    private static final List<GlDebug.DebugMessage> MESSAGES = new ArrayList<>();
    private static boolean debugEnabled;
    private static int verbosity = -1;
    private static int lastDebugMessageId;

    /**
     * Enables debug output capture at the requested verbosity.
     *
     * @param verbosity 0 for notifications, 1 for all messages, 2 for all messages
     *                  including those from the {@code third-party} source.
     */
    public static void enableDebug(int verbosity) {
        if (verbosity > 0 && verbosity <= 2) {
            debugEnabled = true;
            GlDebug.verbosity = verbosity;
            MESSAGES.clear();
            if (!GLES.getCapabilities().GL_KHR_debug) {
                return;
            }

            GLES20.glEnable(KHRDebug.GL_DEBUG_OUTPUT_KHR);
            GLES20.glEnable(KHRDebug.GL_DEBUG_OUTPUT_SYNCHRONOUS_KHR);
            KHRDebug.glDebugMessageCallbackKHR(GlDebug::onDebugMessage, MemoryUtil.NULL);
            int mask = verbosity == 2 ? KHRDebug.GL_DEBUG_SEVERITY_MEDIUM_KHR
                    : KHRDebug.GL_DEBUG_SEVERITY_HIGH_KHR;
            KHRDebug.nglDebugMessageControlKHR(GLES20.GL_DONT_CARE, GLES20.GL_DONT_CARE, GLES20.GL_DONT_CARE, 0, MemoryUtil.NULL, false);
            KHRDebug.nglDebugMessageControlKHR(GLES20.GL_DONT_CARE, GLES20.GL_DONT_CARE, mask, 0, MemoryUtil.NULL, true);
        } else {
            debugEnabled = false;
            verbosity = -1;
            if (GLES.getCapabilities().GL_KHR_debug) {
                GLES20.glDisable(KHRDebug.GL_DEBUG_OUTPUT_KHR);
            }
        }
    }

    private static void onDebugMessage(int source, int type, int id, int severity, int length,
            long message, long userParam) {
        String text = MemoryUtil.memUTF8(MemoryUtil.memByteBuffer(message, length));
        GlDebug.DebugMessage entry = new GlDebug.DebugMessage(GlDebug.verbosity, source, type, id,
                severity, text);
        if (severity == KHRDebug.GL_DEBUG_SEVERITY_HIGH_KHR || severity == KHRDebug.GL_DEBUG_SEVERITY_MEDIUM_KHR) {
            MESSAGES.add(entry);
            if (MESSAGES.size() > MAX_MESSAGES) {
                MESSAGES.remove(0);
            }
        }

        lastDebugMessageId = id;
    }

    public static boolean isDebugEnabled() {
        return debugEnabled;
    }

    /** @return the most recent debug messages, or an empty list when disabled. */
    public static List<String> getLastOpenGlDebugMessages() {
        if (!debugEnabled) {
            return List.of();
        }
        List<String> list = new ArrayList<>(MESSAGES.size());
        for (GlDebug.DebugMessage message : MESSAGES) {
            list.add(message.toString());
        }
        return list;
    }

    /** @return the id of the most recently received debug message. */
    public static int getLastOpenGlDebugMessageId() {
        return lastDebugMessageId;
    }

    /** Immutable record of a single driver debug message. */
    public static class DebugMessage {
        private final int verbosity;
        private final int source;
        private final int type;
        private final int id;
        private final int severity;
        private final String message;

        DebugMessage(int verbosity, int source, int type, int id, int severity, String message) {
            this.verbosity = verbosity;
            this.source = source;
            this.type = type;
            this.id = id;
            this.severity = severity;
            this.message = message;
        }

        public int getVerbosity() {
            return this.verbosity;
        }

        public int getSource() {
            return this.source;
        }

        public int getType() {
            return this.type;
        }

        public int getId() {
            return this.id;
        }

        public int getSeverity() {
            return this.severity;
        }

        public String getMessage() {
            return this.message;
        }

        @Override
        public String toString() {
            return "GL DEBUG " + this.id + ": " + this.message;
        }
    }
}
