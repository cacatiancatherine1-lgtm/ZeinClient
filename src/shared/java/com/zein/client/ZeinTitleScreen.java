package com.zein.client;
import net.minecraft.client.Minecraft;

public class ZeinTitleScreen extends ZeinScreenLogic {
    private int skinX, skinY, skinW, skinH;

    @Override
    protected void onInit() {
        Minecraft mc = Minecraft.getInstance();
        int leftX = Math.max(22, width / 14);
        int btnW = Math.min(220, Math.max(168, width / 3));
        int startY = Math.max(52, height / 2 - 78);

        widgets.add(new ZeinWidget(leftX, startY, btnW, 25, "Singleplayer",
                () -> { if (ZeinState.bridge != null) ZeinState.bridge.openSingleplayer(host.rawScreen()); }));
        widgets.add(new ZeinWidget(leftX, startY + 30, btnW, 25, "Multiplayer",
                () -> { if (ZeinState.bridge != null) ZeinState.bridge.openMultiplayer(host.rawScreen()); }));
        widgets.add(new ZeinWidget(leftX, startY + 60, btnW, 25, "Realms",
                () -> { if (ZeinState.bridge != null) ZeinState.bridge.openRealms(host.rawScreen()); }));

        ZeinWidget smp = new ZeinWidget(leftX, startY + 90, btnW, 25, "Join ZeinSMP",
                () -> { if (ZeinState.bridge != null) ZeinState.bridge.openMultiplayer(host.rawScreen()); });
        smp.accent = true; smp.tooltip = "Server: " + ZeinConfig.featuredServer;
        widgets.add(smp);

        int halfW = (btnW - 6) / 2;
        widgets.add(new ZeinWidget(leftX, startY + 121, halfW, 24, "Options...",
                () -> { if (ZeinState.bridge != null) ZeinState.bridge.openOptions(host.rawScreen()); }));
        widgets.add(new ZeinWidget(leftX + halfW + 6, startY + 121, halfW, 24, "Quit Game", mc::stop));

        skinW = Math.min(150, Math.max(110, width / 5));
        skinH = Math.min(160, Math.max(118, height / 2));
        skinX = Math.max(leftX + btnW + 24, width - skinW - Math.max(28, width / 9));
        skinY = Math.max(44, height / 2 - 86);
        host.setSkinWidget(skinX, skinY, skinW, skinH);

        ZeinWidget cust = new ZeinWidget(skinX + 4, skinY + skinH + 4, skinW - 8, 24, "Customize Look",
                () -> { if (ZeinState.bridge != null) ZeinState.bridge.openScreen(new ZeinWardrobeScreen(this)); });
        cust.accent = true;
        widgets.add(cust);

        int topY = 12, rx = width - 14;
        addIconBtn(rx - 26, topY, "H", "HUD Editor", () -> ZeinState.bridge.openScreen(new ZeinHudEditorScreen(this)));
        addIconBtn(rx - 56, topY, "M", "Zein Mod Menu", () -> ZeinState.bridge.openScreen(new ZeinModMenuScreen(this)));
        addIconBtn(rx - 86, topY, "W", "Zein Wardrobe", () -> ZeinState.bridge.openScreen(new ZeinWardrobeScreen(this)));
        addIconBtn(rx - 116, topY, "V", "Vanilla Title", () -> ZeinState.bridge.openVanillaTitle());
    }

    private void addIconBtn(int x, int y, String icon, String tip, Runnable action) {
        ZeinWidget w = new ZeinWidget(x, y, 25, 25, icon, () -> { if (ZeinState.bridge != null) action.run(); });
        w.tooltip = tip; widgets.add(w);
    }

    @Override
    public void render(ZeinGfx g, int mx, int my, float delta) {
        ZeinTheme.drawBackdrop(g, true);
        int leftX = Math.max(22, width / 14);
        ZeinTheme.drawBadgeLogo(g, leftX, 14, 24);
        g.text("ZEINCLIENT", leftX + 32, 22, ZeinTheme.TEXT_WHITE);

        String name = Minecraft.getInstance().getUser().getName();
        String tag = !"None".equals(ZeinConfig.equippedTag) ? ZeinConfig.equippedTag + " " : "";
        g.centeredText(tag + name, skinX + skinW / 2, skinY - 12, ZeinTheme.TEXT_WHITE);

        renderWidgets(g, mx, my);
        String ver = ZeinState.bridge != null ? ZeinState.bridge.getMcVersion() : "1.21.x";
        g.text("Minecraft " + ver + " / ZeinClient / Fabric (Modded)", 10, height - 14, ZeinTheme.TEXT_MUTED);
    }
    @Override public void onClose() {}
}
