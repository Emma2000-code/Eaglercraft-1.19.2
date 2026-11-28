package com.mojang.blaze3d.audio;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.nio.ByteBuffer;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.sounds.AudioStream;
import paulscode.sound.SoundBuffer;
import paulscode.sound.codecs.CodecJOrbis;

/** Ogg/Vorbis decoder backed by the project's bundled JOrbis codec. */
public final class OggAudioStream implements AudioStream {
    private final InputStream input;
    private final CodecJOrbis decoder;
    private final AudioFormat format;
    private boolean closed;

    public OggAudioStream(InputStream input) throws IOException {
        this.input = input;
        this.decoder = new CodecJOrbis();
        this.decoder.reverseByteOrder(false);
        URL source = new URL(null, "memory:ogg", new URLStreamHandler() {
            @Override
            protected URLConnection openConnection(URL url) {
                return new URLConnection(url) {
                    @Override public void connect() { }
                    @Override public InputStream getInputStream() { return OggAudioStream.this.input; }
                };
            }
        });
        if (!this.decoder.initialize(source)) {
            input.close();
            throw new IOException("Could not initialize Ogg/Vorbis decoder");
        }
        this.format = this.decoder.getAudioFormat();
        if (this.format == null) {
            this.close();
            throw new IOException("Ogg/Vorbis stream has no audio format");
        }
    }

    @Override public AudioFormat getFormat() { return this.format; }

    public ByteBuffer readAll() throws IOException {
        if (this.closed) throw new IOException("Ogg/Vorbis stream is closed");
        paulscode.sound.SoundBuffer decoded = this.decoder.readAll();
        if (decoded == null || decoded.audioData == null) return ByteBuffer.allocate(0);
        return ByteBuffer.wrap(decoded.audioData);
    }

    @Override
    public ByteBuffer read(int requestedBytes) throws IOException {
        if (this.closed || this.decoder.endOfStream()) return ByteBuffer.allocate(0);
        SoundBuffer decoded = this.decoder.read();
        if (decoded == null || decoded.audioData == null) return ByteBuffer.allocate(0);
        return ByteBuffer.wrap(decoded.audioData);
    }

    @Override
    public void close() throws IOException {
        if (!this.closed) {
            this.closed = true;
            this.decoder.cleanup();
            this.input.close();
        }
    }
}
