package com.github.alexthe666.citadel.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;

public record CustomRenderDisplay(
    ItemStackTemplate item,
    boolean shake,
    boolean bob,
    boolean spin,
    boolean zoom,
    float scale
) {
    /**
     * Built on demand so this class can be loaded while data components are still being registered.
     */
    public static CustomRenderDisplay defaultDisplay() {
        return new CustomRenderDisplay(new ItemStackTemplate(Items.BARRIER), false, false, false, false, 1f);
    }

    public ItemStack itemStack() {
        return this.item.create();
    }

    public static final Codec<CustomRenderDisplay> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            ItemStackTemplate.CODEC
                .orElseGet(() -> new ItemStackTemplate(Items.BARRIER)) // Used to result in failure automatically if the item fails to parse.
                .fieldOf("item")
                .forGetter(CustomRenderDisplay::item),
            Codec.BOOL
                .optionalFieldOf("shake", false)
                .forGetter(CustomRenderDisplay::shake),
            Codec.BOOL
                .optionalFieldOf("bob", false)
                .forGetter(CustomRenderDisplay::bob),
            Codec.BOOL
                .optionalFieldOf("spin", false)
                .forGetter(CustomRenderDisplay::spin),
            Codec.BOOL
                .optionalFieldOf("zoom", false)
                .forGetter(CustomRenderDisplay::zoom),
            Codec.FLOAT
                .optionalFieldOf("scale", 1f)
                .forGetter(CustomRenderDisplay::scale)
        )
            .apply(instance, CustomRenderDisplay::new)
    );
}
