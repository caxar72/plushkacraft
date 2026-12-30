package ru.plushkacraft;

import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemStackEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.random.Random;

/** Отрисовывает установленную плюшку через её зарегистрированную модель предмета. */
public final class PlushkaEntityRenderer extends EntityRenderer<PlushkaEntity, ItemStackEntityRenderState> {
    private final ItemModelManager itemModelManager;

    public PlushkaEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.itemModelManager = context.getItemModelManager();
        this.shadowRadius = 0.35f;
    }

    @Override
    public ItemStackEntityRenderState createRenderState() {
        return new ItemStackEntityRenderState();
    }

    @Override
    public void updateRenderState(PlushkaEntity entity, ItemStackEntityRenderState state, float tickProgress) {
        super.updateRenderState(entity, state, tickProgress);
        ItemStack stack = entity.getPickBlockStack();
        state.update(entity, stack, itemModelManager);
    }

    @Override
    public void render(ItemStackEntityRenderState state, MatrixStack matrices,
                       OrderedRenderCommandQueue queue, CameraRenderState cameraState) {
        matrices.push();
        // Низкая и широкая форма ближе к лежащей на снегу плюшке.
        matrices.scale(1.8f, 0.45f, 1.8f);
        ItemEntityRenderer.renderStack(matrices, queue, state.light, state, Random.create(state.seed));
        matrices.pop();
        super.render(state, matrices, queue, cameraState);
    }
}
