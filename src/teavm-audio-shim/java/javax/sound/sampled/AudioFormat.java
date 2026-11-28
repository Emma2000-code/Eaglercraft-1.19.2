package javax.sound.sampled;

/**
 * Minimal browser-side stand-in for {@code javax.sound.sampled.AudioFormat}.
 *
 * <p>The bundled JOrbis/pauulscode Ogg decoder (which is shipped as a plain
 * Java library) constructs this class to describe the PCM stream it decodes.
 * The browser client only reads the sample rate, channel count and sample size
 * back out, so that is the full surface implemented here.</p>
 */
public class AudioFormat {

    private final float sampleRate;
    private final int sampleSizeInBits;
    private final int channels;
    private final boolean signed;
    private final boolean bigEndian;
    private final int frameSize;
    private final float frameRate;

    public AudioFormat(float sampleRate, int sampleSizeInBits, int channels, boolean signed, boolean bigEndian) {
        this.sampleRate = sampleRate;
        this.sampleSizeInBits = sampleSizeInBits;
        this.channels = channels;
        this.signed = signed;
        this.bigEndian = bigEndian;
        this.frameSize = (sampleSizeInBits + 7) / 8 * channels;
        this.frameRate = sampleRate;
    }

    public float getSampleRate() {
        return this.sampleRate;
    }

    public int getSampleSizeInBits() {
        return this.sampleSizeInBits;
    }

    public int getChannels() {
        return this.channels;
    }

    public boolean isBigEndian() {
        return this.bigEndian;
    }

    public boolean isSigned() {
        return this.signed;
    }

    public int getFrameSize() {
        return this.frameSize;
    }

    public float getFrameRate() {
        return this.frameRate;
    }

    public Encoding getEncoding() {
        return this.signed ? Encoding.PCM_SIGNED : Encoding.PCM_UNSIGNED;
    }

    @Override
    public String toString() {
        return "AudioFormat[sampleRate=" + this.sampleRate + ", sampleSizeInBits=" + this.sampleSizeInBits
                + ", channels=" + this.channels + ", signed=" + this.signed + ", bigEndian=" + this.bigEndian + "]";
    }

    /** Minimal encoding descriptor for callers that ask for one. */
    public static class Encoding {

        public static final Encoding PCM_SIGNED = new Encoding("PCM_SIGNED");
        public static final Encoding PCM_UNSIGNED = new Encoding("PCM_UNSIGNED");
        public static final Encoding PCM_FLOAT = new Encoding("PCM_FLOAT");

        private final String name;

        protected Encoding(String name) {
            this.name = name;
        }

        public final String toString() {
            return this.name;
        }

    }

}
