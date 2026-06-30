package dev.tripledop.chatdebug.mixin;

import dev.tripledop.chatdebug.ChatDebugMod;
import dev.tripledop.chatdebug.client.ChatDebugModClient;
import net.minecraft.client.font.DrawnTextConsumer;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.font.Alignment;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(targets = "net.minecraft.client.font.DrawnTextConsumer$ClickHandler")
public class DrawnTextConsumerClickHandlerMixin {

    @Shadow private int clickX;
    @Shadow private int clickY;
    @Shadow private Style style;
    @Shadow private TextRenderer textRenderer;

    @Inject(method = "text(Lnet/minecraft/client/font/Alignment;IILnet/minecraft/client/font/DrawnTextConsumer$Transformation;Lnet/minecraft/text/OrderedText;)V", at = @At("RETURN"))
    private void onText(Alignment alignment, int x, int y, DrawnTextConsumer.Transformation transformation, OrderedText text, CallbackInfo ci) {
        if (!ChatDebugModClient.isEnabled()) return;
        if (!ChatDebugMod.getTexts().containsKey(text.hashCode())) return;

        int btnX = this.textRenderer.getWidth(text) + 4;
        int btnY = y - 1;
        int btnRight = btnX + 21;
        int btnBottom = btnY + 9;

        if (this.clickX >= btnX && this.clickX < btnRight && this.clickY >= btnY && this.clickY < btnBottom) {
            this.style = Style.EMPTY.withClickEvent(new ClickEvent.Custom(
                    Identifier.of("chatdebug", "view_msg_details"),
                    Optional.of(NbtString.of(String.valueOf(text.hashCode())))
            ));
        }
    }
}