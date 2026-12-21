package com.zein.client;
public class ZeinWidget {
    public int x, y, w, h;
    public String label, sub, badge, tooltip;
    public boolean active, accent, visible = true;
    public Runnable onClick, onSecondary;
    public ZeinWidget(int x, int y, int w, int h, String label, Runnable onClick) {
        this.x = x; this.y = y; this.w = w; this.h = h;
        this.label = label; this.onClick = onClick;
    }
    public boolean hit(double mx, double my) {
        return visible && mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
