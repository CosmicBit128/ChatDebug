package dev.tripledop.chatdebug.mixin;

import dev.tripledop.chatdebug.ChatDebugMod;
import dev.tripledop.chatdebug.client.ChatDebugModClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(targets = "net.minecraft.client.gui.hud.ChatHud$Interactable")
public abstract class ChatHudInteractableMixin {

    @Shadow @Final private DrawContext context;
    @Shadow @Final private TextRenderer textRenderer;
    @Shadow @Final private int mouseX;
    @Shadow @Final private int mouseY;

    // Shadow the private isWithinBounds method
    @Shadow abstract boolean isWithinBounds(int left, int top, int right, int bottom);

    // Shadow accept() so we can call it ourselves to properly feed into DrawContext
    @Shadow public abstract void accept(Style style);

    @Inject(method = "text", at = @At("RETURN"), cancellable = true)
    private void onText(int y, float opacity, OrderedText text, CallbackInfoReturnable<Boolean> cir) {
        if (!ChatDebugModClient.isEnabled()) return;
        if (!ChatDebugMod.getTexts().containsKey(text.hashCode())) return;

        int textWidth = this.textRenderer.getWidth(text);
        int btnX = textWidth + 4;
        int btnY = y - 1;
        int btnRight = btnX + 21;
        int btnBottom = btnY + 9;

        // Draw the button
        this.context.drawTexture(
                RenderPipelines.GUI_TEXTURED,
                Identifier.of("chatdebug", "textures/gui/json_btn.png"),
                btnX, btnY, 0f, 0f, 21, 9, 21, 9
        );

        // If mouse is within button bounds, call accept() properly so DrawContext receives it
        if (this.isWithinBounds(btnX, btnY, btnRight, btnBottom)) {
            // Draw tooltip manually instead of relying on HoverEvent pipeline
            this.context.drawOrderedTooltip(
                    this.textRenderer,
                    this.textRenderer.wrapLines(Text.translatable("text.chatdebug.json_icon.hover"), 200),
                    mouseX, mouseY   // ← need to shadow these
            );

            // Style for click only (no hover event needed)
            Style buttonStyle = Style.EMPTY
                    .withClickEvent(new ClickEvent.Custom(
                            Identifier.of("chatdebug", "view_msg_details"),
                            Optional.of(NbtString.of(String.valueOf(text.hashCode())))
                    ));
            this.accept(buttonStyle);
            cir.setReturnValue(true);
        }
    }
}