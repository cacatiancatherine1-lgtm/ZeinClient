package com.zein.client;
import net.minecraft.client.Minecraft;
import java.util.*;

public class ZeinHudEditorScreen extends ZeinScreenLogic {
    private final ZeinScreenLogic parent;
    private String dragId = null;
    private boolean resizing = false;
    private float dragOffX, dragOffY, dragStartX, origX, origY, startScale;
    private List<ZeinHudRenderer.HudBox> lastBoxes = Collections.emptyList();

    public ZeinHudEditorScreen(ZeinScreenLogic parent) { this.parent = parent; }

    @Override
    protected void onInit() {
        int cx = width / 2;
        ZeinWidget snap = new ZeinWidget(cx - 140, 8, 66, 20, "Snap: " + (ZeinConfig.hudSnap ? "ON" : "OFF"), () -> {
            ZeinConfig.hudSnap = !ZeinConfig.hudSnap; ZeinConfig.save(); init(width, height, host);
        });
        snap.active = ZeinConfig.hudSnap; widgets.add(snap);
        widgets.add(new ZeinWidget(cx - 68, 8, 52, 20, "Reset", ZeinConfig::resetHud));
        widgets.add(new ZeinWidget(cx - 10, 8, 68, 20, "Mod Menu", () -> { if (ZeinState.bridge != null) ZeinState.bridge.openScreen(new ZeinModMenuScreen(this)); }));
        ZeinWidget done = new ZeinWidget(cx + 64, 8, 56, 20, "Done", this::onClose);
        done.accent = true; widgets.add(done);
    }

    @Override
    public void render(ZeinGfx g, int mx, int my, float delta) {
        ZeinTheme.drawBackdrop(g, true);
        if (ZeinConfig.hudSnap) {
            for (int gx = 0; gx < width; gx += 16) g.fill(gx, 0, gx + 1, height, 0x1600E5FF);
            for (int gy = 0; gy < height; gy += 16) g.fill(0, gy, width, gy + 1, 0x1600E5FF);
        }
        ZeinTheme.drawGlassPanel(g, width / 2 - 210, 4, 420, 28, false);
        g.text("HUD Editor", width / 2 - 200, 14, ZeinTheme.ACCENT_CYAN);

        Minecraft mc = Minecraft.getInstance();
        ZeinHudRenderer.render(g, mc, true);
        lastBoxes = ZeinHudRenderer.buildActiveBoxes(mc, true);
        for (ZeinHudRenderer.HudBox b : lastBoxes) {
            ZeinHudRenderer.measureBox(g, b);
            if (b.id.equals(dragId)) ZeinTheme.drawBorder(g, b.x - 1, b.y - 1, b.w + 2, b.h + 2, ZeinTheme.ACCENT_CYAN);
            g.fill(b.x + b.w - 6, b.y + b.h - 6, b.x + b.w, b.y + b.h, ZeinTheme.ACCENT_CYAN);
        }
        renderWidgets(g, mx, my);

        int hw = Math.min(340, width - 20), hx = (width - hw) / 2, hy = height - 24;
        ZeinTheme.drawGlassPanel(g, hx, hy, hw, 18, false);
        g.centeredText("Drag to move  •  Corner resizes  •  Right-click Mod Menu  •  ESC to save", width / 2, hy + 5, ZeinTheme.TEXT_MUTED);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (super.mouseClicked(mx, my, btn)) return true;
        if (btn == 1 && ZeinState.bridge != null) { ZeinState.bridge.openScreen(new ZeinModMenuScreen(this)); return true; }
        if (btn != 0) return false;
        for (int i = lastBoxes.size() - 1; i >= 0; i--) {
            ZeinHudRenderer.HudBox b = lastBoxes.get(i);
            if (mx >= b.x && mx <= b.x + b.w && my >= b.y && my <= b.y + b.h) {
                dragId = b.id;
                resizing = (mx >= b.x + b.w - 10 && my >= b.y + b.h - 10);
                dragOffX = (float) mx - b.x; dragOffY = (float) my - b.y;
                dragStartX = (float) mx; origX = b.x; origY = b.y; startScale = b.scale;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (dragId == null) return false;
        if (resizing) {
            ZeinConfig.setHud(dragId, origX, origY, startScale + (float) ((mx - dragStartX) / 80.0));
        } else {
            float nx = (float) mx - dragOffX, ny = (float) my - dragOffY;
            if (ZeinConfig.hudSnap) { nx = Math.round(nx / 8f) * 8f; ny = Math.round(ny / 8f) * 8f; }
            ZeinConfig.setHud(dragId, nx, ny, ZeinConfig.getHudScale(dragId));
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        if (dragId != null) { ZeinConfig.save(); dragId = null; resizing = false; return true; }
        return false;
    }
    @Override public void onClose() { ZeinConfig.save(); if (parent != null && ZeinState.bridge != null) ZeinState.bridge.openScreen(parent); else super.onClose(); }
}
