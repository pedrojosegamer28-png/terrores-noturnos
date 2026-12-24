package com.shirlei.terrores.client;

import com.shirlei.terrores.TerroresNoturnos;
import com.shirlei.terrores.entity.HorrorMob;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class TerroresNoturnosClient implements ClientModInitializer {

    public static final EntityModelLayer LAYER =
            new EntityModelLayer(Identifier.of(TerroresNoturnos.MOD_ID, "horror"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(LAYER,
                () -> PlayerEntityModel.getTexturedModelData(Dilation.NONE, false));

        EntityRendererRegistry.register(TerroresNoturnos.ENALJACK, ctx -> new HorrorRenderer(ctx, "enaljack", 1.0F, 1.18F));
        EntityRendererRegistry.register(TerroresNoturnos.BOCA, ctx -> new HorrorRenderer(ctx, "boca", 1.08F, 1.10F));
        EntityRendererRegistry.register(TerroresNoturnos.VIGIA, ctx -> new HorrorRenderer(ctx, "vigia", 0.95F, 1.10F));
        EntityRendererRegistry.register(TerroresNoturnos.RASTEJADOR, ctx -> new HorrorRenderer(ctx, "rastejador", 1.10F, 0.55F));
        EntityRendererRegistry.register(TerroresNoturnos.ENFORCADO, ctx -> new HorrorRenderer(ctx, "enforcado", 0.98F, 1.16F));
        EntityRendererRegistry.register(TerroresNoturnos.SUSSURRADOR, ctx -> new HorrorRenderer(ctx, "sussurador", 0.92F, 1.12F));
    }

    public static class HorrorRenderer extends LivingEntityRenderer<HorrorMob, PlayerEntityModel<HorrorMob>> {

        private final Identifier texture;
        private final float scaleXZ;
        private final float scaleY;

        public HorrorRenderer(EntityRendererFactory.Context ctx, String name, float scaleXZ, float scaleY) {
            super(ctx, new PlayerEntityModel<>(ctx.getPart(LAYER), false), 0.7F);
            this.texture = Identifier.of(TerroresNoturnos.MOD_ID, "textures/entity/" + name + ".png");
            this.scaleXZ = scaleXZ;
            this.scaleY = scaleY;
        }

        @Override
        public Identifier getTexture(HorrorMob entity) {
            return this.texture;
        }

        @Override
        protected void scale(HorrorMob entity, MatrixStack matrices, float amount) {
            matrices.scale(this.scaleXZ, this.scaleY, this.scaleXZ);
        }
    }
}
