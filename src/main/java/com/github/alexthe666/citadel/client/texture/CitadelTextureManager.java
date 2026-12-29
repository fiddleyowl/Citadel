package com.github.alexthe666.citadel.client.texture;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

public class CitadelTextureManager {

    private static final Map<Identifier, Identifier> COLOR_MAPPED_TEXTURES = new HashMap<>();
    private static final Map<Identifier, VideoFrameTexture> VIDEO_TEXTURES = new HashMap<>();

    public static Identifier getColorMappedTexture(Identifier textureLoc, int[] colors){
        return getColorMappedTexture(textureLoc, textureLoc, colors);
    }

    public static Identifier getColorMappedTexture(Identifier namespace, Identifier textureLoc, int[] colors){
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        if (!COLOR_MAPPED_TEXTURES.containsKey(namespace) && !VIDEO_TEXTURES.containsKey(namespace)) {
            textureManager.registerProvider(namespace, new ColorMappedTexture(textureLoc, colors));
            COLOR_MAPPED_TEXTURES.put(namespace, textureLoc);
        }
        return namespace;
    }

    public static VideoFrameTexture getVideoTexture(Identifier namespace, int defaultWidth, int defaultHeight){
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        if (COLOR_MAPPED_TEXTURES.containsKey(namespace)) {
            return null;
        }
        return VIDEO_TEXTURES.computeIfAbsent(namespace, id -> {
            VideoFrameTexture texture = new VideoFrameTexture(new NativeImage(defaultWidth, defaultHeight, false));
            textureManager.registerProvider(id, texture);
            return texture;
        });
    }
}
