package com.zein.client;
public class ZeinTheme {
    public static final int BG_BACKDROP = 0x55040A14, PANEL_NAVY = 0xD90A1526, CARD_NAVY = 0xB30D1B2E;
    public static final int CARD_HOVER  = 0xCC162D4D, CARD_ACTIVE = 0x660E7490;
    public static final int ACCENT_CYAN = 0xFF22D3EE, ACCENT_TEAL = 0xCC0E5A78, ACCENT_TEAL_HOV = 0xEE147499;
    public static final int BORDER_GLASS = 0x66475569, BORDER_BRIGHT = 0xFF38BDF8;
    public static final int TEXT_WHITE = 0xFFFFFFFF, TEXT_MUTED = 0xFFCBD5E1, BADGE_OFF = 0xFF1E293B;
    public static void drawBackdrop(ZeinGfx g, boolean light) { g.fill(0, 0, g.width(), g.height(), light ? 0x26040A14 : BG_BACKDROP); }
    public static void drawGlassPanel(ZeinGfx g, int x, int y, int w, int h, boolean bright) {
        g.fill(x, y, x + w, y + h, PANEL_NAVY); g.fill(x + 1, y + 1, x + w - 1, y + 2, 0x1FFFFFFF);
        drawBorder(g, x, y, w, h, bright ? BORDER_BRIGHT : BORDER_GLASS);
    }
    public static void drawBorder(ZeinGfx g, int x, int y, int w, int h, int col) {
        g.fill(x, y, x + w, y + 1, col); g.fill(x, y + h - 1, x + w, y + h, col);
        g.fill(x, y, x + 1, y + h, col); g.fill(x + w - 1, y, x + w, y + h, col);
    }
    public static void drawButton(ZeinGfx g, int x, int y, int w, int h, String label, String sub, String badge, boolean active, boolean accent, boolean hov) {
        int bg = accent ? (hov ? ACCENT_TEAL_HOV : ACCENT_TEAL) : (active ? (hov ? 0x88147499 : CARD_ACTIVE) : (hov ? CARD_HOVER : CARD_NAVY));
        int border = (accent || active) ? ACCENT_CYAN : (hov ? BORDER_BRIGHT : BORDER_GLASS);
        g.fill(x, y, x + w, y + h, bg); g.fill(x + 1, y + 1, x + w - 1, y + 2, accent ? 0x28FFFFFF : 0x12FFFFFF);
        drawBorder(g, x, y, w, h, border);
        if (sub == null && badge == null) { g.centeredText(label, x + w / 2, y + (h - 8) / 2, TEXT_WHITE); }
        else {
            g.text(label, x + 8, y + 6, TEXT_WHITE);
            if (sub != null) g.text(sub, x + 8, y + 18, TEXT_MUTED);
            if (badge != null) {
                int bw = Math.max(46, g.textWidth(badge) + 12), bx = x + w - bw - 8, by = y + h - 18;
                g.fill(bx, by, bx + bw, by + 13, active ? 0xFF0E7490 : BADGE_OFF);
                drawBorder(g, bx, by, bw, 13, active ? ACCENT_CYAN : 0x44FFFFFF);
                g.centeredText(badge, bx + bw / 2, by + 3, TEXT_WHITE);
            }
        }
    }
    public static void drawBadgeLogo(ZeinGfx g, int x, int y, int size) {
        g.fill(x, y, x + size, y + size, 0xCC0A1B33); drawBorder(g, x, y, size, size, ACCENT_CYAN);
        g.centeredText("Z", x + size / 2 + 1, y + (size - 8) / 2, ACCENT_CYAN);
    }
    public static void drawTooltip(ZeinGfx g, String text, int mx, int my) {
        int tw = g.textWidth(text) + 12, tx = Math.min(mx + 10, g.width() - tw - 6), ty = Math.max(6, my - 18);
        g.fill(tx, ty, tx + tw, ty + 16, 0xF0081120); drawBorder(g, tx, ty, tw, 16, ACCENT_CYAN);
        g.text(text, tx + 6, ty + 4, TEXT_WHITE);
    }
}
