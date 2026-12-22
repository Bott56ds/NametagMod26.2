package com.example.nametag.mixin;

import com.example.nametag.CustomNametagMod;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin extends LivingEntityRenderer<AbstractClientPlayerEntity, PlayerEntityRenderState, PlayerEntityModel> {

    public PlayerEntityRendererMixin(EntityRendererFactory.Context ctx, PlayerEntityModel model, float shadowRadius) {
        super(ctx, model, shadowRadius);
    }

    @Inject(method = "renderLabelIfPresent", at = @At("HEAD"), cancellable = true)
    private void onRenderLabel(PlayerEntityRenderState state, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        ci.cancel();

        double d = this.dispatcher.getSquaredDistanceToCamera(state.x, state.y, state.z);
        if (!(d > 4096.0)) {
            float f = state.nameLabelHeight;
            matrices.push();
            matrices.translate(0.0F, f, 0.0F);
            matrices.multiply(this.dispatcher.getRotation());
            matrices.scale(-0.025F, -0.025F, 0.025F);
            Matrix4f matrix4f = matrices.peek().getPositionMatrix();

            TextRenderer textRenderer = this.getTextRenderer();
            String playerName = text.getString();
            Text pinkName = Text.literal(playerName).setStyle(Style.EMPTY.withColor(0xFF3399).withBold(true));
            float nameWidth = textRenderer.getWidth(pinkName);
            float badgeWidth = 10.0F;
            float spacing = 3.0F;
            float totalWidth = badgeWidth + spacing + nameWidth;
            float halfWidth = totalWidth / 2.0F;

            int bgColor = (int)(0.4F * 255.0F) << 24;
            VertexConsumerProvider.Immediate immediate = (VertexConsumerProvider.Immediate) vertexConsumers;

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            matrices.push();
            matrices.translate(-halfWidth, -1.0F, 0.0F);
            RenderSystem.setShaderTexture(0, CustomNametagMod.MEDIA_BADGE);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            DrawContext context = new DrawContext(MinecraftClient.getInstance(), immediate);
            context.drawTexture(CustomNametagMod.MEDIA_BADGE, 0, 0, 0, 0, 8, 8, 8, 8);
            matrices.pop();

            textRenderer.draw(pinkName, -halfWidth + badgeWidth + spacing, 0, 0xFF3399, false, matrix4f, vertexConsumers, TextRenderer.TextLayerType.NORMAL, bgColor, light);
            matrices.pop();
        }
    }
}
