package com.github.alexthe666.citadel.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.item.SpecialModelWrapper;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4fc;

import java.util.EnumMap;
import java.util.function.Function;

public record CitadelItemRenderProperties(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<CitadelItemRenderProperties> CODEC = Identifier.CODEC.fieldOf("base").xmap(CitadelItemRenderProperties::new, CitadelItemRenderProperties::base);

    @Override
    public MapCodec<CitadelItemRenderProperties> type() {
        return CODEC;
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
        return bakeSpecial(context, transformation, base, CitadelItemstackRenderer::new);
    }

    public static ItemModel bakeSpecial(ItemModel.BakingContext context, Matrix4fc transformation, Identifier base,
                                        Function<ItemDisplayContext, SpecialModelRenderer<?>> factory) {
        ResolvedModel model = context.blockModelBaker().getModel(base);
        ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(context.blockModelBaker(), model, model.getTopTextureSlots());
        EnumMap<ItemDisplayContext, ItemModel> renderers = new EnumMap<>(ItemDisplayContext.class);
        for (ItemDisplayContext displayContext : ItemDisplayContext.values()) {
            renderers.put(displayContext, new SpecialModelWrapper<>(factory.apply(displayContext), properties, transformation));
        }
        return (output, item, resolver, displayContext, level, owner, seed) -> {
            output.setAnimated();
            renderers.get(displayContext).update(output, item, resolver, displayContext, level, owner, seed);
        };
    }
}
