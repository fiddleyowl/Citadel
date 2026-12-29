package com.github.alexthe666.citadel.client.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.awt.image.BufferedImage;

public class VideoFrameTexture extends TextureProvider2d {

    private NativeImage pixels;
    private TextureResources texture;
    private Identifier location;

    public VideoFrameTexture(NativeImage image) {
        this.pixels = image;
    }

    @Override
    public synchronized TextureContents prepareState(ResourceManager resourceManager, Identifier identifier) {
        NativeImage copy = new NativeImage(pixels.getWidth(), pixels.getHeight(), false);
        copy.copyFrom(pixels);
        return new TextureContents(copy, null);
    }

    @Override
    public TextureResources createTexture(TextureContents contents, Identifier identifier) {
        location = identifier;
        texture = super.createTexture(contents, identifier);
        return texture;
    }

    @Override
    public void releaseTexture(TextureResources released) {
        if (texture == released) {
            texture = null;
        }
        super.releaseTexture(released);
    }

    public NativeImage getPixels() {
        return pixels;
    }

    public synchronized void setPixels(NativeImage nativeImage) {
        if (pixels != nativeImage) {
            pixels.close();
            pixels = nativeImage;
        }
        upload();
    }

    public synchronized void setPixelsFromBufferedImage(BufferedImage bufferedImage) {
        for(int i = 0; i < Math.min(pixels.getWidth(), bufferedImage.getWidth()); i++){
            for(int j = 0; j < Math.min(pixels.getHeight(), bufferedImage.getHeight()); j++){
                pixels.setPixel(i, j, bufferedImage.getRGB(i, j) | 0xFF000000);
            }
        }
        upload();
    }

    public void upload() {
        if (texture != null) {
            if (texture.texture().getWidth(0) != pixels.getWidth() || texture.texture().getHeight(0) != pixels.getHeight()) {
                Minecraft.getInstance().getTextureManager().registerProvider(location, this);
                return;
            }
            pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), texture.texture());
        }
    }
}
