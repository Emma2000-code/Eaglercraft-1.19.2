package com.mojang.blaze3d.systems;

import java.util.Optional;
import java.util.function.LongSupplier;
import org.lwjgl.opengles.EXTDisjointTimerQuery;
import org.lwjgl.opengles.GLES;

/**
 * GPU timing via OpenGL timer query objects. When the context supports the
 * {@code GL_ARB_timer_query} entry points, this class measures how long the GPU
 * spends rendering a frame and reports the utilisation used by the F3 overlay
 * and the client metrics sampler.
 *
 * <p>{@link #getInstance()} returns an empty optional when timer queries are
 * unavailable, which is exactly how vanilla gates the "gpuUtilization" metric.
 */
public class TimerQuery {
    /**
     * A single in-flight frame measurement. Disjoint timer queries are used so the
     * result is only valid once the GPU has finished the commands between the two
     * timestamps; {@link #isDone()} polls the availability flag.
     */
    public static class FrameProfile {
        private final int queryId;
        private boolean started;
        private boolean ended;

        private FrameProfile(int queryId) {
            this.queryId = queryId;
        }

        /** Marks the beginning of the profiled frame. */
        public void beginProfile() {
            EXTDisjointTimerQuery.glBeginQueryEXT(EXTDisjointTimerQuery.GL_TIME_ELAPSED_EXT, this.queryId);
            this.started = true;
        }

        /** Marks the end of the profiled frame. Only valid after {@link #beginProfile()}. */
        public void endProfile() {
            if (this.started) {
                EXTDisjointTimerQuery.glEndQueryEXT(EXTDisjointTimerQuery.GL_TIME_ELAPSED_EXT);
                this.ended = true;
            }
        }

        /** @return true once the GPU has finished and the result can be read. */
        public boolean isDone() {
            if (!this.ended) {
                return false;
            }
            return EXTDisjointTimerQuery.glGetQueryObjectuiEXT(this.queryId, EXTDisjointTimerQuery.GL_QUERY_RESULT_AVAILABLE_EXT) != 0;
        }

        /** @return the elapsed GPU time in nanoseconds. */
        public long get() {
            return EXTDisjointTimerQuery.glGetQueryObjecti64EXT(this.queryId, EXTDisjointTimerQuery.GL_QUERY_RESULT_EXT);
        }

        /** Ends and releases an unfinished measurement when the client closes. */
        public void cancel() {
            if (this.started && !this.ended) {
                EXTDisjointTimerQuery.glEndQueryEXT(EXTDisjointTimerQuery.GL_TIME_ELAPSED_EXT);
                this.ended = true;
            }
            this.release();
        }

        private void release() {
            EXTDisjointTimerQuery.glDeleteQueriesEXT(this.queryId);
        }
    }

    private static final TimerQuery INSTANCE = create();
    private final LongSupplier clock;
    private final int disjointQueryId;
    private FrameProfile activeProfile;
    private long lastDisjointTime;

    private TimerQuery() {
        this.clock = System::nanoTime;
        this.disjointQueryId = EXTDisjointTimerQuery.glGenQueriesEXT();
    }

    private static TimerQuery create() {
        try {
            if (GLES.getCapabilities().GL_EXT_disjoint_timer_query) {
                return new TimerQuery();
            }
        } catch (Throwable throwable) {
            // No GL context yet or the driver lacks timer query support.
        }
        return null;
    }

    /** @return the singleton when timer queries are supported, otherwise empty. */
    public static Optional<TimerQuery> getInstance() {
        return Optional.ofNullable(INSTANCE);
    }

    /** Begins a new GPU frame measurement, recycling the previous profile. */    public void beginProfile() {
        if (this.activeProfile != null && this.activeProfile.isDone()) {
            this.activeProfile.release();
            this.activeProfile = null;
        }
        if (this.activeProfile == null) {
            this.activeProfile = new FrameProfile(EXTDisjointTimerQuery.glGenQueriesEXT());
            this.activeProfile.beginProfile();
        }
    }

    /**
     * Completes the current frame measurement.
     *
     * @return the finished profile, or {@code null} when no measurement is active.
     */
    public FrameProfile endProfile() {
        if (this.activeProfile == null) {
            return null;
        }
        this.activeProfile.endProfile();
        FrameProfile profile = this.activeProfile;
        this.activeProfile = null;
        return profile;
    }

    /** Polls the disjoint-timer flag, used to discard measurements taken across a stall. */
    public long getLastDisjointTime() {
        this.lastDisjointTime = this.clock.getAsLong();
        return this.lastDisjointTime;
    }
}
