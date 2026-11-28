package org.lwjgl.openal;

/**
 * Browser-side replacement for the LWJGL OpenAL capability holder. The 1.19.2
 * sound engine only uses it as an opaque token which is handed from
 * {@link ALC#createCapabilities(long)} to {@link AL#createCapabilities(ALCCapabilities)},
 * so an empty implementation is enough here.
 */
public class ALCCapabilities {

    public ALCCapabilities() {
    }

    public boolean OpenAL10;
    public boolean OpenAL11;
    public boolean AL_EXT_float32;

}
