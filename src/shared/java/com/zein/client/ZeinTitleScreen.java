package com.zein.client;
import net.minecraft.client.Minecraft;

public class ZeinTitleScreen extends ZeinScreenLogic {
    private float previewYaw = -18f;
    private boolean draggingChar = false;
    private int cardX, cardY, cardW, cardH;

    @Override
    protected void onInit() {
        Minecraft mc = Minecraft.getInstance();
        int leftX = Math.max(24, width / 12);
        int btnW = Math.min(185, Math.max(145, width / 4));
        int startY = Math.max(78, height / 2 - 66);

        widgets.add(new ZeinWidget(leftX, startY, btnW, 24, "Singleplayer",
                () -> { if (ZeinState.bridge != null) ZeinState.bridge.openSingleplayer(host.rawScreen()); }));
        widgets.add(new ZeinWidget(leftX, startY + 29, btnW, 24, "Multiplayer",
                () -> { if (ZeinState.bridge != null) ZeinState.bridge.openMultiplayer(host.rawScreen()); }));
        widgets.add(new ZeinWidget(leftX, startY + 58, btnW, 24, "Realms",
                () -> { if (ZeinState.bridge != null) ZeinState.bridge.openRealms(host.rawScreen()); }));

        ZeinWidget smp = new ZeinWidget(leftX, startY + 88, btnW, 24, "Join ZeinSMP",
                () -> { if (ZeinState.bridge != null) ZeinState.bridge.openMultiplayer(host.rawScreen()); });
        smp.accent = true; smp.tooltip = "Server: " + ZeinConfig.featuredServer;
        widgets.add(smp);

        int halfW = (btnW - 6) / 2;
        widgets.add(new ZeinWidget(leftX, startY + 118, halfW, 22, "Options...",
                () -> { if (ZeinState.bridge != null) ZeinState.bridge.openOptions(host.rawScreen()); }));
        widgets.add(new ZeinWidget(leftX + halfW + 6, startY + 118, halfW, 22, "Quit Game", mc::stop));

        cardW = Math.min(170, Math.max(130, width / 4)); cardH = 148;
        cardX = Math.max(leftX + btnW + 24, width - cardW - Math.max(24, width / 10));
        cardY = Math.max(66, height / 2 - 74);

        ZeinWidget cust = new ZeinWidget(cardX + 12, cardY + cardH + 8, cardW - 24, 22, "Customize Look",
                () -> { if (ZeinState.bridge != null) ZeinState.bridge.openScreen(new ZeinWardrobeScreen(this)); });
        cust.accent = true;
        widgets.add(cust);

        int topY = 12, rx = width - 16;
        addIconBtn(rx - 24, topY, "H", "HUD Editor", () -> ZeinState.bridge.openScreen(new ZeinHudEditorScreen(this)));
        addIconBtn(rx - 52, topY, "M", "Zein Mod Menu", () -> ZeinState.bridge.openScreen(new ZeinModMenuScreen(this)));
        addIconBtn(rx - 80, topY, "W", "Zein Wardrobe", () -> ZeinState.bridge.openScreen(new ZeinWardrobeScreen(this)));
        addIconBtn(rx - 108, topY, "V", "Vanilla Title", () -> ZeinState.bridge.openVanillaTitle());
    }

    private void addIconBtn(int x, int y, String icon, String tip, Runnable action) {
        ZeinWidget w = new ZeinWidget(x, y, 22, 22, icon, () -> { if (ZeinState.bridge != null) action.run(); });
        w.tooltip = tip; widgets.add(w);
    }

    @Override
    public void render(ZeinGfx g, int mx, int my, float delta) {
        ZeinTheme.drawBackdrop(g, false);
        int leftX = Math.max(24, width / 12), headY = Math.max(40, height / 2 - 102);
        ZeinTheme.drawBadgeLogo(g, leftX, headY, 22);
        g.text("ZEINCLIENT", leftX + 28, headY + 3, ZeinTheme.TEXT_WHITE);
        g.text("CYAN GLASS EDITION", leftX + 28, headY + 13, ZeinTheme.ACCENT_CYAN);

        ZeinTheme.drawGlassPanel(g, cardX, cardY, cardW, cardH, false);
        String name = Minecraft.getInstance().getUser().getName();
        String tag = !"None".equals(ZeinConfig.equippedTag) ? ZeinConfig.equippedTag + " " : "";
        g.centeredText(tag + name, cardX + cardW / 2, cardY + 10, ZeinTheme.ACCENT_CYAN);
        ZeinTheme.drawCharacterPreview(g, cardX + cardW / 2, cardY + 86, 1.9f, previewYaw);
        g.centeredText("Drag to rotate", cardX + cardW / 2, cardY + cardH - 14, ZeinTheme.TEXT_MUTED);

        renderWidgets(g, mx, my);
        String ver = ZeinState.bridge != null ? ZeinState.bridge.getMcVersion() : "1.21.x";
        g.text("Minecraft " + ver + " / ZeinClient / Fabric (Modded)", 10, height - 14, ZeinTheme.TEXT_MUTED);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (btn == 0 && mx >= cardX && mx <= cardX + cardW && my >= cardY && my <= cardY + cardH) { draggingChar = true; return true; }
        return super.mouseClicked(mx, my, btn);
    }
    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (draggingChar) { previewYaw += (float) (dx * 1.4); return true; }
        return super.mouseDragged(mx, my, btn, dx, dy);
    }
    @Override public boolean mouseReleased(double mx, double my, int btn) { draggingChar = false; return super.mouseReleased(mx, my, btn); }
    @Override public void onClose() {}
}
