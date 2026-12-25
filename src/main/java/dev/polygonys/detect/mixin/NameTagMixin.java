package dev.polygonys.detect.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.polygonys.detect.Detector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** Draws the scores as separate lines above the player's name. */
@Mixin(PlayerRenderer.class)
public abstract class NameTagMixin {
    @Unique
    private boolean polygonys$drawing;

    @Shadow
    protected abstract void renderNameTag(PlayerRenderState state, Component name, PoseStack pose,
                                          MultiBufferSource buffers, int light);

    @Inject(method = "renderNameTag(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;"
            + "Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("TAIL"))
    private void polygonys$drawScores(PlayerRenderState state, Component name, PoseStack pose,
                                      MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (polygonys$drawing || Minecraft.getInstance().level == null) return;
        Entity entity = Minecraft.getInstance().level.getEntity(state.id);
        if (!(entity instanceof Player)) return;
        List<Component> lines = Detector.lines(entity.getUUID());
        if (lines.isEmpty()) return;

        Component score = state.scoreText;
        double step = 9 * 1.15F * 0.025F;
        double height = score != null ? 2 * step : step;
        polygonys$drawing = true;
        state.scoreText = null;
        try {
            for (int i = lines.size() - 1; i >= 0; i--) {
                pose.pushPose();
                pose.translate(0.0, height, 0.0);
                renderNameTag(state, lines.get(i), pose, buffers, light);
                pose.popPose();
                height += step;
            }
        } finally {
            state.scoreText = score;
            polygonys$drawing = false;
        }
    }
}
