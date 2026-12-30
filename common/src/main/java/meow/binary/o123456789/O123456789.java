package meow.binary.o123456789;

import com.mojang.blaze3d.font.GlyphInfo;
import meow.binary.o123456789.mixin.FontAccessor;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

public final class O123456789 {
    public static final String MOD_ID = "o123456789";
    public static final Identifier FONT = Identifier.fromNamespaceAndPath(MOD_ID, "3x5");
    public static final Identifier FONT_TINY = Identifier.fromNamespaceAndPath(MOD_ID, "3x5_tiny");
    public static final FontDescription FONT_DESC = new FontDescription.Resource(FONT);
    public static final FontDescription FONT_TINY_DESC = new FontDescription.Resource(FONT_TINY);

    public static void init() {
    }

    public static boolean isCustomFont(Style style) {
        FontDescription font = style.getFont();
        return FONT_DESC.equals(font) || FONT_TINY_DESC.equals(font);
    }

    public static int darken(int color, float factor) {
        return ARGB.scaleRGB(color, factor);
    }

    public static Font.PreparedText prepareOutline(Font font, FormattedCharSequence text, float x, float y, int color, boolean dropShadow) {
        return new OutlinePreparedText(font, text, x, y, color, dropShadow);
    }

    private static final class Cursor {
        float x;
        float left = Float.MAX_VALUE;
        float top = Float.MAX_VALUE;
        float right = -Float.MAX_VALUE;
        float bottom = -Float.MAX_VALUE;
        final List<TextRenderable.Styled> glyphs = new ArrayList<>();
    }

    private static final class OutlinePreparedText implements Font.PreparedText {
        private final Font font;
        private final FormattedCharSequence text;
        private final float x;
        private final float y;
        private final int color;
        private final boolean dropShadow;

        private OutlinePreparedText(Font font, FormattedCharSequence text, float x, float y, int color, boolean dropShadow) {
            this.font = font;
            this.text = text;
            this.x = x;
            this.y = y;
            this.color = color;
            this.dropShadow = dropShadow;
        }

        private void collectGlyphs(Font font, FormattedCharSequence text, float offsetX, float offsetY,
                                   int outlineColor, boolean outlinePass, Cursor cursor) {
            cursor.x = offsetX;
            text.accept((index, style, codePoint) -> {
                FontDescription description = style.getFont();
                GlyphSource source = ((FontAccessor) font).o123456789$getGlyphSource(description);
                net.minecraft.client.gui.font.glyphs.BakedGlyph baked = codePoint == 0
                        ? source.getRandomGlyph(RandomSource.create(), 0)
                        : source.getGlyph(codePoint);
                if (baked == null) {
                    return true;
                }
                GlyphInfo info = baked.info();
                boolean bold = style.isBold();
                float boldOffset = bold ? info.getBoldOffset() : 0.0F;
                float shadowOffset = info.getShadowOffset();
                int baseColor = outlinePass ? outlineColor : color;
                Integer customShadow = style.getShadowColor();
                int glyphShadow = customShadow != null
                        ? customShadow
                        : (dropShadow ? darken(baseColor, 0.22f) : 0);
                TextRenderable.Styled renderable = baked.createGlyph(
                        cursor.x, offsetY, baseColor, glyphShadow, style, boldOffset, shadowOffset);
                if (renderable != null) {
                    cursor.glyphs.add(renderable);
                    cursor.left = Math.min(cursor.left, renderable.left());
                    cursor.top = Math.min(cursor.top, renderable.top());
                    cursor.right = Math.max(cursor.right, renderable.right());
                    cursor.bottom = Math.max(cursor.bottom, renderable.bottom());
                }
                cursor.x += info.getAdvance(bold);
                return true;
            });
        }

        @Override
        public void visit(Font.GlyphVisitor visitor) {
            Cursor cursor = new Cursor();
            int baseColor = color != 0 ? color : 0xFFFFFFFF;
            int outlineColor = darken(baseColor, 0.22f);

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx == 0 && dy == 0) {
                        continue;
                    }
                    collectGlyphs(font, text, x + dx, y + dy * 0.03f, outlineColor, true, cursor);
                }
            }
            collectGlyphs(font, text, x, y, color, false, cursor);

            for (TextRenderable.Styled glyph : cursor.glyphs) {
                visitor.acceptGlyph(glyph);
            }
        }

        @Override
        public ScreenRectangle bounds() {
            Cursor cursor = new Cursor();
            collectGlyphs(font, text, x, y, color != 0 ? color : 0xFFFFFFFF, false, cursor);
            if (cursor.left >= cursor.right || cursor.top >= cursor.bottom) {
                return null;
            }
            int left = Mth.floor(cursor.left) - 1;
            int top = Mth.floor(cursor.top) - 1;
            return new ScreenRectangle(left, top,
                    Mth.ceil(cursor.right) - left + 2,
                    Mth.ceil(cursor.bottom) - top + 2);
        }
    }
}
