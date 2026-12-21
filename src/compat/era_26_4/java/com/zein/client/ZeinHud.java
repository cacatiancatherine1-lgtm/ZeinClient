package com.zein.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.util.List;
public class ZeinHud {
    public static void render(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden()) return;
        ZeinState.sampleInputs(mc);
        if (!ZeinConfig.showHud) return;
        List<String> lines = ZeinState.buildHudLines(mc);
        int w = 135, h = 8 + lines.size() * 11;
        g.fill(6, 6, 6 + w, 6 + h, 0xAA0B1628);
        g.fill(6, 6, 8, 6 + h, 0xFF00E5FF);
        int y = 10;
        for (int i = 0; i < lines.size(); i++) {
            g.text(mc.font, lines.get(i), 12, y, i == 0 ? 0xFF00E5FF : 0xFFFFFFFF);
            y += 11;
        }
        List<String> rl = ZeinState.buildRightLines(mc);
        if (!rl.isEmpty()) {
            int sw = g.guiWidth(), ry = 10;
            g.fill(sw - 125, 6, sw - 6, 10 + rl.size() * 11, 0xAA0B1628);
            for (String s : rl) { g.text(mc.font, s, sw - 120, ry, 0xFFFFFFFF); ry += 11; }
        }
        if (ZeinConfig.showKeystrokes) {
            int ky = g.guiHeight() - 62;
            dk(g, mc, "W", 28, ky, 20, mc.options.keyUp.isDown());
            dk(g, mc, "A", 6, ky + 20, 20, mc.options.keyLeft.isDown());
            dk(g, mc, "S", 28, ky + 20, 20, mc.options.keyDown.isDown());
            dk(g, mc, "D", 50, ky + 20, 20, mc.options.keyRight.isDown());
            dk(g, mc, "LMB", 6, ky + 40, 31, mc.options.keyAttack.isDown());
            dk(g, mc, "RMB", 39, ky + 40, 31, mc.options.keyUse.isDown());
        }
    }
    private static void dk(GuiGraphicsExtractor g, Minecraft mc, String l, int x, int y, int bw, boolean dn) {
        g.fill(x, y, x + bw, y + 18, dn ? 0xCC00E5FF : 0xAA0B1628);
        g.text(mc.font, l, x + (bw - mc.font.width(l)) / 2, y + 5, dn ? 0xFF0B1628 : 0xFFFFFFFF);
    }
}
