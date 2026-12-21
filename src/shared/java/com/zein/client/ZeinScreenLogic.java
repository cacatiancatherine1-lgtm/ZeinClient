package com.zein.client;
import java.util.*;
public abstract class ZeinScreenLogic {
    protected ZeinHost host;
    protected int width, height;
    protected final List<ZeinWidget> widgets = new ArrayList<>();
    public void init(int width, int height, ZeinHost host) {
        this.width = width; this.height = height; this.host = host;
        this.widgets.clear(); host.clearHostWidgets(); onInit();
    }
    protected abstract void onInit();
    public abstract void render(ZeinGfx g, int mx, int my, float delta);
    public boolean mouseClicked(double mx, double my, int btn) {
        for (int i = widgets.size() - 1; i >= 0; i--) {
            ZeinWidget w = widgets.get(i);
            if (w.hit(mx, my)) {
                if (btn == 1 && w.onSecondary != null) { w.onSecondary.run(); return true; }
                if (btn == 0 && w.onClick != null) { w.onClick.run(); return true; }
            }
        }
        return false;
    }
    public boolean mouseReleased(double mx, double my, int btn) { return false; }
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) { return false; }
    public boolean mouseScrolled(double mx, double my, double deltaY) { return false; }
    public void onClose() { if (ZeinState.bridge != null && host != null) ZeinState.bridge.closeScreen(host.rawScreen()); }
    protected void renderWidgets(ZeinGfx g, int mx, int my) {
        String tip = null;
        for (ZeinWidget w : widgets) {
            if (!w.visible) continue;
            boolean hov = w.hit(mx, my);
            ZeinTheme.drawButton(g, w.x, w.y, w.w, w.h, w.label, w.sub, w.badge, w.active, w.accent, hov);
            if (hov && w.tooltip != null && !w.tooltip.isEmpty()) tip = w.tooltip;
        }
        if (tip != null) ZeinTheme.drawTooltip(g, tip, mx, my);
    }
}
