package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public class SimpleTexture extends AbstractTexture {
    protected final ResourceLocation location;

    public SimpleTexture(ResourceLocation location) {
        this.location = location;
    }

    protected TextureImage getTextureImage(ResourceManager resourceManager) {
        return TextureImage.load(resourceManager, this.location);
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
        TextureImage textureImage = this.getTextureImage(resourceManager);
        boolean queued = false;
        try {
            NativeImage image = textureImage.getImage();
            if (image == null) {
                throw new IOException("Texture image is empty: " + this.location);
            }

            TextureMetadataSection metadata = textureImage.getMetadata();
            Runnable upload = () -> {
                try {
                    TextureUtil.prepareImage(this.getId(), image.getWidth(), image.getHeight());
                    this.setFilter(metadata.isBlur(), false);
                    image.upload(0, 0, 0, 0, 0, image.getWidth(), image.getHeight(),
                            false, false, metadata.isBlur(), metadata.isClamp());
                } finally {
                    textureImage.close();
                }
            };
            if (RenderSystem.isOnRenderThreadOrInit()) {
                upload.run();
            } else {
                RenderSystem.recordRenderCall(upload::run);
                queued = true;
            }
        } finally {
            if (!queued) {
                textureImage.close();
            }
        }
    }

    public static class TextureImage implements AutoCloseable {
        @Nullable
        private final TextureMetadataSection metadata;
        @Nullable
        private final NativeImage image;
        @Nullable
        private final IOException exception;

        public TextureImage(TextureMetadataSection metadata, NativeImage image) {
            this.metadata = metadata;
            this.image = image;
            this.exception = null;
        }

        public TextureImage(IOException exception) {
            this.metadata = null;
            this.image = null;
            this.exception = exception;
        }

        public static TextureImage load(ResourceManager resourceManager, ResourceLocation location) {
            Optional<Resource> optional = resourceManager.getResource(location);
            if (optional.isEmpty()) {
                return new TextureImage(new IOException("Missing texture: " + location));
            }

            Resource resource = optional.get();
            try (InputStream input = resource.open()) {
                TextureMetadataSection metadata = resource.metadata()
                        .getSection(TextureMetadataSection.SERIALIZER)
                        .orElse(new TextureMetadataSection(false, false));
                return new TextureImage(metadata, NativeImage.read(input));
            } catch (IOException exception) {
                return new TextureImage(exception);
            }
        }

        @Nullable
        public NativeImage getImage() throws IOException {
            if (this.exception != null) {
                throw this.exception;
            }
            return this.image;
        }

        public TextureMetadataSection getMetadata() {
            return this.metadata == null ? new TextureMetadataSection(false, false) : this.metadata;
        }

        @Override
        public void close() {
            if (this.image != null) {
                this.image.close();
            }
        }
    }
}
