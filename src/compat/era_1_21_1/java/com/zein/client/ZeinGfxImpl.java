package com.zein.client;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
public class ZeinGfxImpl implements ZeinGfx {
    private final GuiGraphics g; private final Font f; private final int w, h;
    public ZeinGfxImpl(GuiGraphics g, Font f, int w, int h) { this.g=g; this.f=f; this.w=w; this.h=h; }
    @Override public void fill(int x1, int y1, int x2, int y2, int c) { g.fill(x1, y1, x2, y2, c); }
    @Override public void text(String s, int x, int y, int c) { g.drawString(f, s, x, y, c); }
    @Override public void centeredText(String s, int cx, int y, int c) { g.drawString(f, s, cx - f.width(s) / 2, y, c); }
    @Override public int textWidth(String s) { return f.width(s); }
    @Override public int width() { return w; }
    @Override public int height() { return h; }
    @Override public void pushScale(float s) { g.pose().pushPose(); g.pose().scale(s, s, 1.0F); }
    @Override public void popScale() { g.pose().popPose(); }
}
