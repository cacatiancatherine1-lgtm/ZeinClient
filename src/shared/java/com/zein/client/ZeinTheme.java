package com.zein.client;
public class ZeinTheme {
    public static final int BG_BACKDROP = 0xCC060D1A, PANEL_NAVY = 0xE60A1526, CARD_NAVY = 0xCC12233F;
    public static final int CARD_HOVER = 0xE6183056, CARD_ACTIVE = 0x5500E5FF;
    public static final int ACCENT_CYAN = 0xFF00E5FF, ACCENT_TEAL = 0xFF06B6D4;
    public static final int BORDER_GLASS = 0x5538BDF8, BORDER_BRIGHT = 0xFF22D3EE;
    public static final int TEXT_WHITE = 0xFFFFFFFF, TEXT_MUTED = 0xFF94A3B8, TEXT_DARK = 0xFF06101E, BADGE_OFF = 0xFF1E293B;

    public static void drawBackdrop(ZeinGfx g, boolean subtle) {
        int w = g.width(), h = g.height();
        g.fill(0, 0, w, h, subtle ? 0x66060D1A : BG_BACKDROP);
        if (!subtle) { g.fill(0, 0, w, 2, 0x8800E5FF); g.fill(0, h - 2, w, h, 0x4400E5FF); }
    }
    public static void drawGlassPanel(ZeinGfx g, int x, int y, int w, int h, boolean bright) {
        g.fill(x, y, x + w, y + h, PANEL_NAVY);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, 0x22FFFFFF);
        drawBorder(g, x, y, w, h, bright ? BORDER_BRIGHT : BORDER_GLASS);
    }
    public static void drawBorder(ZeinGfx g, int x, int y, int w, int h, int col) {
        g.fill(x, y, x + w, y + 1, col); g.fill(x, y + h - 1, x + w, y + h, col);
        g.fill(x, y, x + 1, y + h, col); g.fill(x + w - 1, y, x + w, y + h, col);
    }
    public static void drawButton(ZeinGfx g, int x, int y, int w, int h, String label, String sub, String badge, boolean active, boolean accent, boolean hov) {
        int bg = accent ? (hov ? ACCENT_CYAN : ACCENT_TEAL) : (active ? (hov ? 0x7700E5FF : CARD_ACTIVE) : (hov ? CARD_HOVER : CARD_NAVY));
        int border = accent ? TEXT_WHITE : (active ? ACCENT_CYAN : (hov ? BORDER_BRIGHT : BORDER_GLASS));
        int fg = accent ? TEXT_DARK : TEXT_WHITE;
        g.fill(x, y, x + w, y + h, bg);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, 0x1AFFFFFF);
        drawBorder(g, x, y, w, h, border);
        if (sub == null && badge == null) {
            g.centeredText(label, x + w / 2, y + (h - 8) / 2, fg);
        } else {
            g.text(label, x + 8, y + 6, fg);
            if (sub != null) g.text(sub, x + 8, y + 18, TEXT_MUTED);
            if (badge != null) {
                int bw = Math.max(46, g.textWidth(badge) + 12), bx = x + w - bw - 8, by = y + h - 18;
                g.fill(bx, by, bx + bw, by + 13, active ? ACCENT_TEAL : BADGE_OFF);
                drawBorder(g, bx, by, bw, 13, active ? ACCENT_CYAN : 0x44FFFFFF);
                g.centeredText(badge, bx + bw / 2, by + 3, active ? TEXT_DARK : TEXT_MUTED);
            }
        }
    }
    public static void drawBadgeLogo(ZeinGfx g, int x, int y, int size) {
        g.fill(x, y, x + size, y + size, 0xFF0A1B33);
        drawBorder(g, x, y, size, size, ACCENT_CYAN);
        g.centeredText("Z", x + size / 2 + 1, y + (size - 8) / 2, ACCENT_CYAN);
    }
    public static void drawTooltip(ZeinGfx g, String text, int mx, int my) {
        int tw = g.textWidth(text) + 12, tx = Math.min(mx + 10, g.width() - tw - 6), ty = Math.max(6, my - 18);
        g.fill(tx, ty, tx + tw, ty + 16, 0xF0081120);
        drawBorder(g, tx, ty, tw, 16, ACCENT_CYAN);
        g.text(text, tx + 6, ty + 4, TEXT_WHITE);
    }
    public static void drawCharacterPreview(ZeinGfx g, int cx, int cy, float scale, float yawDeg) {
        long t = System.currentTimeMillis();
        int s = Math.max(1, Math.round(scale));
        int baseY = Math.round(cy + (float) Math.sin(t / 420.0) * 2.0f * scale);
        int armOff = Math.round((float) Math.sin(t / 600.0) * 1.5f * scale);
        int turn = Math.round((float) Math.sin(Math.toRadians(yawDeg)) * 3 * s);

        if (!"None".equals(ZeinConfig.equippedAura)) {
            int ac = ZeinConfig.equippedAura.contains("Void") ? 0x667C3AED : ZeinConfig.equippedAura.contains("Frost") ? 0x6693C5FD : 0x6600E5FF;
            int ar = 22 * s;
            g.fill(cx - ar, baseY - 26 * s, cx + ar, baseY + 24 * s, ac & 0x22FFFFFF);
            drawBorder(g, cx - ar, baseY - 26 * s, ar * 2, 50 * s, ac);
        }
        if (!"None".equals(ZeinConfig.equippedWings)) {
            int wc = ZeinConfig.equippedWings.contains("Candy") ? 0xFFF43F5E : ZeinConfig.equippedWings.contains("Void") ? 0xFF8B5CF6 : ACCENT_CYAN;
            g.fill(cx - 22 * s, baseY - 10 * s, cx - 7 * s, baseY + 2 * s, wc);
            g.fill(cx + 7 * s, baseY - 10 * s, cx + 22 * s, baseY + 2 * s, wc);
        }
        if (!"None".equals(ZeinConfig.equippedCape)) {
            int cc = ZeinConfig.equippedCape.contains("Obsidian") ? 0xFF1E1B4B : ZeinConfig.equippedCape.contains("Nebula") ? 0xFF6D28D9 : 0xFF0891B2;
            g.fill(cx - 7 * s + turn / 2, baseY - 6 * s, cx + 7 * s + turn / 2, baseY + 18 * s, cc);
            drawBorder(g, cx - 7 * s + turn / 2, baseY - 6 * s, 14 * s, 24 * s, ACCENT_CYAN);
        }
        g.fill(cx - 6 * s, baseY + 6 * s, cx - 1, baseY + 20 * s, 0xFF1E3A5F);
        g.fill(cx + 1, baseY + 6 * s, cx + 6 * s, baseY + 20 * s, 0xFF1B3354);
        g.fill(cx - 11 * s, baseY - 8 * s + armOff, cx - 7 * s, baseY + 6 * s + armOff, 0xFF0E7490);
        g.fill(cx + 7 * s, baseY - 8 * s - armOff, cx + 11 * s, baseY + 6 * s - armOff, 0xFF0E7490);
        g.fill(cx - 6 * s, baseY - 8 * s, cx + 6 * s, baseY + 6 * s, 0xFF0F294A);
        g.fill(cx - 4 * s, baseY - 6 * s, cx + 4 * s, baseY + 3 * s, 0xFF06B6D4);
        g.centeredText("Z", cx, baseY - 5 * s, TEXT_WHITE);
        g.fill(cx - 7 * s, baseY - 22 * s, cx + 7 * s, baseY - 8 * s, 0xFFE2AD85);
        g.fill(cx - 7 * s, baseY - 22 * s, cx + 7 * s, baseY - 19 * s, 0xFF2B1D14);
        int ex = Math.max(-2 * s, Math.min(2 * s, turn / 2));
        g.fill(cx - 4 * s + ex, baseY - 16 * s, cx - 2 * s + ex, baseY - 14 * s, TEXT_WHITE);
        g.fill(cx + 2 * s + ex, baseY - 16 * s, cx + 4 * s + ex, baseY - 14 * s, TEXT_WHITE);
        if (!"None".equals(ZeinConfig.equippedHat)) {
            if (ZeinConfig.equippedHat.contains("Santa")) {
                g.fill(cx - 7 * s, baseY - 24 * s, cx + 7 * s, baseY - 22 * s, TEXT_WHITE);
                g.fill(cx - 5 * s, baseY - 28 * s, cx + 5 * s, baseY - 24 * s, 0xFFEF4444);
            } else if (ZeinConfig.equippedHat.contains("Visor")) {
                g.fill(cx - 7 * s, baseY - 17 * s, cx + 7 * s, baseY - 13 * s, 0xCC00E5FF);
            } else {
                g.fill(cx - 7 * s, baseY - 25 * s, cx + 7 * s, baseY - 22 * s, ACCENT_CYAN);
                g.fill(cx - 1 * s, baseY - 28 * s, cx + 1 * s, baseY - 25 * s, TEXT_WHITE);
            }
        }
        if (!"None".equals(ZeinConfig.equippedPet)) {
            int py = baseY - 10 * s + Math.round((float) Math.cos(t / 340.0) * 3 * s), px = cx + 18 * s;
            g.fill(px - 4 * s, py - 4 * s, px + 4 * s, py + 4 * s, ZeinConfig.equippedPet.contains("Fox") ? 0xFFE0F2FE : ACCENT_CYAN);
            drawBorder(g, px - 4 * s, py - 4 * s, 8 * s, 8 * s, TEXT_WHITE);
        }
    }
}
