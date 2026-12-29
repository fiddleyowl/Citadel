package com.github.alexthe666.citadel.client.texture;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;

import javax.annotation.Nullable;
import java.io.InputStream;

public class ColorMappedTexture extends TextureProvider2d {

    private final Identifier location;

    private int[] colors;

    public ColorMappedTexture(Identifier resourceLocation, int[] colors) {
        this.location = resourceLocation;
        this.colors = colors;
    }

    @Override
    public TextureContents prepareState(ResourceManager resourceManager, Identifier identifier) {
        NativeImage nativeimage = getNativeImage(resourceManager, location);
        if(nativeimage != null){
            if(resourceManager.getResource(location).isPresent()){
                Resource resource = resourceManager.getResource(location).get();
                try {
                    ColorsMetadataSection section = resource.metadata().getSection(ColorsMetadataSection.SERIALIZER).orElse(new ColorsMetadataSection(null));
                    try (NativeImage nativeimage2 = getNativeImage(resourceManager, section.getColorRamp())) {
                        if(nativeimage2 != null){
                            processColorMap(nativeimage, nativeimage2);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return new TextureContents(nativeimage, null);
        }
        return missingState();
    }

    private NativeImage getNativeImage(ResourceManager resourceManager, @Nullable Identifier resourceLocation) {
        Resource resource = null;
        if(resourceLocation == null){
            return null;
        }
        try {
            resource = resourceManager.getResourceOrThrow(resourceLocation);
            InputStream inputstream = resource.open();
            NativeImage nativeimage = NativeImage.read(inputstream);
            inputstream.close();
            return nativeimage;
        }catch (Throwable throwable1) {
            return null;
        }
    }

    private void processColorMap(NativeImage nativeImage, NativeImage colorMap) {
        int[] fromColorMap = new int[colorMap.getHeight()];
        for(int i = 0; i < fromColorMap.length; i++){
            fromColorMap[i] = colorMap.getPixel(0, i);
        }
        for (int i = 0; i < nativeImage.getWidth(); i++) {
            for (int j = 0; j < nativeImage.getHeight(); j++) {
                int colorAt = nativeImage.getPixel(i, j);
                if(ARGB.alpha(colorAt) == 0){
                    continue;
                }
                int replaceIndex = -1;
                for(int k = 0; k < fromColorMap.length; k++){
                    if(colorAt == fromColorMap[k]){
                        replaceIndex = k;
                    }
                }
                if (replaceIndex >= 0 && colors.length > replaceIndex) {
                    int r = colors[replaceIndex] >> 16 & 255;
                    int g = colors[replaceIndex] >> 8 & 255;
                    int b = colors[replaceIndex] & 255;
                    nativeImage.setPixel(i, j, ARGB.color(ARGB.alpha(colorAt), r, g, b));
                }
            }
        }
    }

    private static class ColorsMetadataSection {

        public static final MetadataSectionType<ColorsMetadataSection> SERIALIZER = new MetadataSectionType<>("colors",
                Identifier.CODEC.fieldOf("color_ramp").codec().xmap(ColorsMetadataSection::new, ColorsMetadataSection::getColorRamp));

        private Identifier colorRamp;
        public ColorsMetadataSection(Identifier colorRamp) {
            this.colorRamp = colorRamp;
        }

        private boolean areColorsEqual(int color1, int color2){
            int r1 = color1 >> 16 & 255;
            int g1 = color1 >> 8 & 255;
            int b1 = color1 & 255;
            int r2 = color2 >> 16 & 255;
            int g2 = color2 >> 8 & 255;
            int b2 = color2 & 255;
            return r1 == r2 && g1 == g2 && b1 == b2;
        }

        public Identifier getColorRamp(){
            return colorRamp;
        }
    }
}