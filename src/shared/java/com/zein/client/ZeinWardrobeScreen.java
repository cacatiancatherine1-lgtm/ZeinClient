package com.zein.client;
import net.minecraft.client.Minecraft;
import java.util.*;

public class ZeinWardrobeScreen extends ZeinScreenLogic {
    private final ZeinScreenLogic parent;
    private String tab = "Capes";
    private static final Map<String, String[]> ITEMS = new LinkedHashMap<>();
    static {
        ITEMS.put("Capes", new String[]{"Cyber Cyan Cape", "Obsidian Cape", "Nebula Cape", "Frost Bite Cape"});
        ITEMS.put("Wings", new String[]{"Aurora Frost Wings", "Cyber Mech Wings", "Candy Cane Wings", "Phantom Wings"});
        ITEMS.put("Pets",  new String[]{"Snowy Zein Fox", "Cyber Drone", "Frost Penguin", "Void Kitsune"});
        ITEMS.put("Hats",  new String[]{"Frost Crown", "Cyber Visor", "Santa Hat"});
        ITEMS.put("Auras", new String[]{"Cyan Pulse", "Frost Wind", "Void Ring"});
        ITEMS.put("Tags",  new String[]{"[ZEIN]", "[PVP]", "[OG]", "[MVP]"});
        ITEMS.put("Store", new String[]{"Celestial Wings", "Glacier Cape", "Quantum Aura"});
    }
    public ZeinWardrobeScreen(ZeinScreenLogic parent) { this.parent = parent; }
    private String getEquipped(String cat) {
        switch (cat) {
            case "Capes": return ZeinConfig.equippedCape; case "Wings": return ZeinConfig.equippedWings;
            case "Pets": return ZeinConfig.equippedPet; case "Hats": return ZeinConfig.equippedHat;
            case "Auras": return ZeinConfig.equippedAura; case "Tags": return ZeinConfig.equippedTag;
            default: return ZeinConfig.equippedWings;
        }
    }
    private void equip(String cat, String item) {
        String next = item.equals(getEquipped(cat)) ? "None" : item;
        switch (cat) {
            case "Capes": ZeinConfig.equippedCape = next; break; case "Wings": ZeinConfig.equippedWings = next; break;
            case "Pets": ZeinConfig.equippedPet = next; break; case "Hats": ZeinConfig.equippedHat = next; break;
            case "Auras": ZeinConfig.equippedAura = next; break; case "Tags": ZeinConfig.equippedTag = next; break;
            case "Store":
                if (item.contains("Wings")) ZeinConfig.equippedWings = item.equals(ZeinConfig.equippedWings) ? "None" : item;
                else if (item.contains("Cape")) ZeinConfig.equippedCape = item.equals(ZeinConfig.equippedCape) ? "None" : item;
                else ZeinConfig.equippedAura = item.equals(ZeinConfig.equippedAura) ? "None" : item;
                break;
        }
        ZeinConfig.save();
    }
    @Override
    protected void onInit() {
        int mw = Math.min(640, width - 20), mh = Math.min(340, height - 20);
        int mx = (width - mw) / 2, my = (height - mh) / 2, tx = mx + 14;
        for (String t : ITEMS.keySet()) {
            int tw = Math.max(44, t.length() * 6 + 14);
            ZeinWidget tb = new ZeinWidget(tx, my + 34, tw, 18, t, () -> { tab = t; init(width, height, host); });
            tb.active = tab.equals(t); widgets.add(tb); tx += tw + 4;
        }
        int sideW = 152, gridW = mw - sideW - 34;
        String[] list = ITEMS.getOrDefault(tab, new String[0]);
        int cols = gridW >= 290 ? 3 : 2, gap = 8, cw = (gridW - gap * (cols - 1)) / cols, ch = 56;
        for (int i = 0; i < list.length; i++) {
            String item = list[i]; int col = i % cols, row = i / cols;
            int cx = mx + 14 + col * (cw + gap), cy = my + 60 + row * (ch + gap);
            boolean eq = item.equals(getEquipped(tab)) || item.equals(ZeinConfig.equippedCape) || item.equals(ZeinConfig.equippedWings) || item.equals(ZeinConfig.equippedAura);
            ZeinWidget card = new ZeinWidget(cx, cy, cw, ch, item, () -> { equip(tab, item); init(width, height, host); });
            card.sub = "Free Cosmetic"; card.badge = eq ? "Equipped" : "Equip"; card.active = eq;
            widgets.add(card);
        }
        int sx = mx + mw - sideW - 12, sy = my + 58;
        int skinH = Math.max(58, Math.min(92, mh - 206));
        host.setSkinWidget(sx + (sideW - 86) / 2, sy + 26, 86, skinH);
        ZeinWidget others = new ZeinWidget(sx + 8, my + mh - 74, sideW - 16, 18, "Others: " + (ZeinConfig.showOthersCosmetics ? "On" : "Off"), () -> {
            ZeinConfig.showOthersCosmetics = !ZeinConfig.showOthersCosmetics; ZeinConfig.save(); init(width, height, host);
        });
        others.active = ZeinConfig.showOthersCosmetics; widgets.add(others);
        widgets.add(new ZeinWidget(sx + 8, my + mh - 52, sideW - 16, 18, "Unequip All", () -> {
            ZeinConfig.equippedCape = "None"; ZeinConfig.equippedWings = "None"; ZeinConfig.equippedPet = "None";
            ZeinConfig.equippedHat = "None"; ZeinConfig.equippedAura = "None"; ZeinConfig.equippedTag = "None";
            ZeinConfig.save(); init(width, height, host);
        }));
        ZeinWidget done = new ZeinWidget(sx + 8, my + mh - 28, sideW - 16, 20, "Done", this::onClose);
        done.accent = true; widgets.add(done);
    }
    @Override
    public void render(ZeinGfx g, int mx, int my, float delta) {
        ZeinTheme.drawBackdrop(g, false);
        int mw = Math.min(640, width - 20), mh = Math.min(340, height - 20), x = (width - mw) / 2, y = (height - mh) / 2;
        ZeinTheme.drawGlassPanel(g, x, y, mw, mh, true);
        ZeinTheme.drawBadgeLogo(g, x + 14, y + 9, 18);
        g.text("ZeinClient Wardrobe", x + 38, y + 10, ZeinTheme.TEXT_WHITE);
        g.text("All Cosmetics Unlocked Free", x + 38, y + 20, ZeinTheme.ACCENT_CYAN);
        int sideW = 152, sx = x + mw - sideW - 12, sy = y + 58, sh = mh - 66;
        ZeinTheme.drawGlassPanel(g, sx, sy, sideW, sh, false);
        g.centeredText("Equipped Look", sx + sideW / 2, sy + 6, ZeinTheme.TEXT_WHITE);
        g.centeredText(Minecraft.getInstance().getUser().getName(), sx + sideW / 2, sy + 16, ZeinTheme.ACCENT_CYAN);
        int ly = sy + 30 + Math.max(58, Math.min(92, mh - 206));
        if (ly + 48 < y + mh - 76) {
            g.text("Cape: " + sn(ZeinConfig.equippedCape), sx + 8, ly, ZeinTheme.TEXT_MUTED);
            g.text("Wings: " + sn(ZeinConfig.equippedWings), sx + 8, ly + 10, ZeinTheme.TEXT_MUTED);
            g.text("Hat: " + sn(ZeinConfig.equippedHat), sx + 8, ly + 20, ZeinTheme.TEXT_MUTED);
            g.text("Pet: " + sn(ZeinConfig.equippedPet), sx + 8, ly + 30, ZeinTheme.TEXT_MUTED);
            g.text("Tag: " + ZeinConfig.equippedTag, sx + 8, ly + 40, ZeinTheme.ACCENT_CYAN);
        }
        renderWidgets(g, mx, my);
    }
    private String sn(String s) { return s.length() > 16 ? s.substring(0, 15) + "." : s; }
    @Override public void onClose() { ZeinConfig.save(); if (parent != null && ZeinState.bridge != null) ZeinState.bridge.openScreen(parent); else super.onClose(); }
}
