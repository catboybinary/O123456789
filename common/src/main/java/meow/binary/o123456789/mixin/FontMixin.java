package meow.binary.o123456789.mixin;

import meow.binary.o123456789.O123456789;
import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Font.class)
public abstract class FontMixin {
    @Inject(
            method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void o123456789$prepareOutline(FormattedCharSequence text, float x, float y, int color,
                                           boolean dropShadow, boolean includeEmpty, int backgroundColor,
                                           CallbackInfoReturnable<Font.PreparedText> cir) {
        boolean[] custom = {false};
        text.accept((index, style, codePoint) -> {
            if (O123456789.isCustomFont(style)) {
                custom[0] = true;
                return false;
            }
            return true;
        });
        if (custom[0]) {
            cir.setReturnValue(O123456789.prepareOutline((Font) (Object) this, text, x, y, color, dropShadow));
        }
    }
}
