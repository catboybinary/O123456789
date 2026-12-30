package meow.binary.o123456789.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import meow.binary.o123456789.O123456789;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsMixin {
    @Redirect(
            method = "itemCount(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V")
    )
    private void o123456789$itemCount(GuiGraphicsExtractor instance, Font font, String text, int x, int y, int color,
                                      boolean dropShadow,
                                      @Local(ordinal = 0, argsOnly = true) int itemX,
                                      @Local(ordinal = 1, argsOnly = true) int itemY) {
        Component component = Component.literal(text).withStyle(Style.EMPTY.withFont(O123456789.FONT_DESC));
        float scale = Math.min(1.0F, 15F / (float) Math.max(1, font.width(component)));
        int scaledX = (int) ((itemX + 16) / scale - font.width(component));
        int scaledY = (int) ((itemY + 16) / scale - 7);

        instance.pose().pushMatrix();
        instance.pose().scale(scale, scale);
        instance.text(font, component.getVisualOrderText(), scaledX, scaledY, color, dropShadow);
        instance.pose().popMatrix();
    }
}
