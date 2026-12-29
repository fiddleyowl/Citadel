package com.github.alexthe666.citadel.client.render;

import com.github.alexthe666.citadel.server.block.CitadelLecternBlockEntity;
import com.github.alexthe666.citadel.server.block.LecternBooks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.object.book.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.LecternRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;

public class CitadelLecternRenderer implements BlockEntityRenderer<CitadelLecternBlockEntity, CitadelLecternRenderer.State> {
    public static class State extends LecternRenderState {
        LecternBooks.BookData bookData;
    }

    private static final BookModel.State BOOK_STATE = BookModel.State.forAnimation(0.0F, 0.1F, 0.9F, 1.2F);
    private final BookModel bookModel;
    public static final Identifier BOOK_PAGE_TEXTURE =  Identifier.parse("citadel:textures/entity/lectern_book_pages.png");
    public static final Identifier BOOK_BINDING_TEXTURE = Identifier.parse("citadel:textures/entity/lectern_book_binding.png");
    private static final LecternBooks.BookData EMPTY_BOOK_DATA = new LecternBooks.BookData(0XC58439, 0XF4E9BF);
    public CitadelLecternRenderer(BlockEntityRendererProvider.Context context) {
        this.bookModel = new BookModel(context.bakeLayer(ModelLayers.BOOK));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CitadelLecternBlockEntity blockEntity, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        BlockState blockstate = blockEntity.getBlockState();
        state.hasBook = blockstate.getValue(LecternBlock.HAS_BOOK);
        state.yRot = blockstate.getValue(LecternBlock.FACING).getClockWise().toYRot();
        state.bookData = LecternBooks.BOOKS.getOrDefault(BuiltInRegistries.ITEM.getKey(blockEntity.getBook().getItem()), EMPTY_BOOK_DATA);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.hasBook) {
            poseStack.pushPose();
            poseStack.translate(0.5D, 1.0625D, 0.5D);
            poseStack.rotateDegrees(Axis.YP, -state.yRot);
            poseStack.rotateDegrees(Axis.ZP, 67.5F);
            poseStack.translate(0.0D, -0.125D, 0.0D);
            collector.submitModel(bookModel, BOOK_STATE, poseStack, RenderTypes.entityCutout(BOOK_PAGE_TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, ARGB.opaque(state.bookData.getPageColor()), null, 0);
            collector.submitModel(bookModel, BOOK_STATE, poseStack, RenderTypes.entityCutout(BOOK_BINDING_TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, ARGB.opaque(state.bookData.getBindingColor()), null, 0);
            poseStack.popPose();
        }
    }
}