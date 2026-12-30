package ru.plushkacraft;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

/** Клиентская регистрация рендера установленной плюшки. */
public class PlushkaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(PlushkaEntity.TYPE, PlushkaEntityRenderer::new);
    }
}
