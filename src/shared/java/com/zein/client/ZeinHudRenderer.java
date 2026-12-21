package com.zein.client;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ZeinHudRenderer {
    public static class HudBox {
        public final String id, title; public final List<String> lines;
        public int x, y, w, h; public float scale;
        public HudBox(String id, String title, List<String> lines, int x, int y, float scale) {
            this.id=id; this.title=title; this.lines=lines; this.x=x; this.y=y; this.scale=scale;
        }
    }
    public static List<HudBox> buildActiveBoxes(Minecraft mc, boolean ed) {
        List<HudBox> list = new ArrayList<>(); boolean inW = mc != null && mc.player != null;
        if (ZeinConfig.showFps || ZeinConfig.showPing || ZeinConfig.showServerIp || ed) {
            List<String> l = new ArrayList<>(); l.add("ZeinClient");
            if (ZeinConfig.showFps) l.add("FPS: " + (mc != null ? mc.getFps() : 120));
            if (ZeinConfig.showPing) l.add("Ping: " + (inW ? ZeinState.getPing(mc) : 24) + "ms");
            if (ZeinConfig.showServerIp) l.add(inW ? ZeinState.getServerIp(mc) : ZeinConfig.featuredServer);
            if (l.size() > 1 || ed) list.add(new HudBox("info","Client Info",l,ZeinConfig.getHudX("info",8),ZeinConfig.getHudY("info",8),ZeinConfig.getHudScale("info")));
        }
        if (ZeinConfig.showCoords || ZeinConfig.showNetherCoords || ZeinConfig.showBiome) {
            List<String> l = new ArrayList<>();
            int px = inW ? (int)Math.floor(mc.player.getX()) : 128, py = inW ? (int)Math.floor(mc.player.getY()) : 64, pz = inW ? (int)Math.floor(mc.player.getZ()) : -256;
            String f = inW ? ZeinState.facing(mc.player.getYRot()) : "N";
            if (ZeinConfig.showCoords) l.add(String.format("XYZ: %d, %d, %d (%s)", px, py, pz, f));
            if (ZeinConfig.showNetherCoords) l.add(String.format("Nether: %d, %d, %d", px/8, py, pz/8));
            if (ZeinConfig.showBiome) l.add("Biome: " + (inW && ZeinState.bridge != null ? ZeinState.bridge.getBiomeName(mc) : "plains"));
            list.add(new HudBox("coords","Coordinates",l,ZeinConfig.getHudX("coords",8),ZeinConfig.getHudY("coords",62),ZeinConfig.getHudScale("coords")));
        }
        if (ZeinConfig.showCps || ZeinConfig.showSpeedometer || ZeinConfig.showClock || ZeinConfig.showMemory || ZeinConfig.showSession || ZeinConfig.toggleSprint || ZeinConfig.toggleSneak) {
            List<String> l = new ArrayList<>();
            if (ZeinConfig.showCps) l.add("CPS: " + ZeinState.getLmbCps() + " | " + ZeinState.getRmbCps());
            if (ZeinConfig.showSpeedometer) l.add(String.format(Locale.US, "Speed: %.2f b/s", ZeinState.speedBps));
            if (ZeinConfig.showClock) l.add("Time: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
            if (ZeinConfig.showMemory) { Runtime rt = Runtime.getRuntime(); l.add("RAM: " + ((rt.totalMemory()-rt.freeMemory())/(1024*1024)) + "/" + (rt.maxMemory()/(1024*1024)) + "MB"); }
            if (ZeinConfig.showSession) { long s = (System.currentTimeMillis()-ZeinState.sessionStart)/1000; l.add(String.format("Session: %02d:%02d", s/60, s%60)); }
            if (ZeinConfig.toggleSprint) l.add("[Sprint: ON]");
            if (ZeinConfig.toggleSneak) l.add("[Sneak: ON]");
            if (!l.isEmpty()) list.add(new HudBox("stats","PvP Stats",l,ZeinConfig.getHudX("stats",8),ZeinConfig.getHudY("stats",104),ZeinConfig.getHudScale("stats")));
        }
        if (ZeinConfig.showCompass) {
            String f = inW ? ZeinState.facing(mc.player.getYRot()) : "N";
            list.add(new HudBox("compass","Compass",Collections.singletonList("<  "+f+"  >"),ZeinConfig.getHudX("compass",180),ZeinConfig.getHudY("compass",8),ZeinConfig.getHudScale("compass")));
        }
        if (ZeinConfig.showHealthHud || ZeinConfig.showReach || ZeinConfig.showCombo || ZeinConfig.showTotem || ZeinConfig.showArrows || ZeinConfig.showPearlGap) {
            List<String> l = new ArrayList<>();
            if (ZeinConfig.showHealthHud) l.add(String.format(Locale.US, "HP: %.1f", inW ? mc.player.getHealth()+mc.player.getAbsorptionAmount() : 20.0f));
            if (ZeinConfig.showReach) l.add(String.format(Locale.US, "Reach: %.2fb", ZeinState.lastReach));
            if (ZeinConfig.showCombo) l.add("Combo: " + ZeinState.combo + "x");
            if (ZeinConfig.showTotem) l.add("Totems: " + (inW ? ZeinState.countItem(mc, Items.TOTEM_OF_UNDYING) : 2));
            if (ZeinConfig.showArrows) l.add("Arrows: " + (inW ? ZeinState.countArrows(mc) : 64));
            if (ZeinConfig.showPearlGap) l.add("Pearl: " + (inW ? ZeinState.countItem(mc, Items.ENDER_PEARL) : 16) + " | Gap: " + (inW ? ZeinState.countItem(mc, Items.GOLDEN_APPLE) : 8));
            list.add(new HudBox("combat","Combat HUD",l,ZeinConfig.getHudX("combat",8),ZeinConfig.getHudY("combat",160),ZeinConfig.getHudScale("combat")));
        }
        if (ZeinConfig.showArmor || ZeinConfig.showPotions) {
            List<String> l = inW ? new ArrayList<>() : Arrays.asList("Helm: 98%", "Chest: 95%");
            if (inW) { l.addAll(ZeinState.getArmorLines(mc)); l.addAll(ZeinState.getPotionLines(mc)); }
            if (!l.isEmpty() || ed) { if (l.isEmpty()) l.add("Armor & Potions"); list.add(new HudBox("gear","Armor & Potions",l,ZeinConfig.getHudX("gear",300),ZeinConfig.getHudY("gear",8),ZeinConfig.getHudScale("gear"))); }
        }
        if (ZeinConfig.showKeystrokes) list.add(new HudBox("keystrokes","Keystrokes",Collections.emptyList(),ZeinConfig.getHudX("keystrokes",8),ZeinConfig.getHudY("keystrokes",210),ZeinConfig.getHudScale("keystrokes")));
        return list;
    }
    public static void render(ZeinGfx g, Minecraft mc, boolean ed) {
        if (!ed && (mc.player == null || (ZeinState.bridge != null && ZeinState.bridge.isHudHidden(mc)))) return;
        if (mc.player != null) ZeinState.sampleInputs(mc);
        if (!ZeinConfig.showHud && !ed) return;
        if (!ed && ZeinConfig.showCrosshair && mc.player != null) {
            int cx = g.width()/2, cy = g.height()/2;
            g.fill(cx-5, cy, cx-1, cy+1, ZeinTheme.ACCENT_CYAN); g.fill(cx+2, cy, cx+6, cy+1, ZeinTheme.ACCENT_CYAN);
            g.fill(cx, cy-5, cx+1, cy-1, ZeinTheme.ACCENT_CYAN); g.fill(cx, cy+2, cx+1, cy+6, ZeinTheme.ACCENT_CYAN);
            g.fill(cx, cy, cx+1, cy+1, ZeinTheme.TEXT_WHITE);
        }
        for (HudBox b : buildActiveBoxes(mc, ed)) {
            measureBox(g, b);
            int maxW = Math.max(20, Math.round(b.w / b.scale)), rawH = Math.max(14, Math.round(b.h / b.scale));
            g.pushScale(b.scale);
            int sx = Math.round(b.x / b.scale), sy = Math.round(b.y / b.scale);
            if ("keystrokes".equals(b.id)) {
                boolean up=mc!=null&&mc.options.keyUp.isDown(), lt=mc!=null&&mc.options.keyLeft.isDown(), dn=mc!=null&&mc.options.keyDown.isDown(), rt=mc!=null&&mc.options.keyRight.isDown(), lm=mc!=null&&mc.options.keyAttack.isDown(), rm=mc!=null&&mc.options.keyUse.isDown();
                dk(g,"W",sx+22,sy,20,up); dk(g,"A",sx,sy+20,20,lt); dk(g,"S",sx+22,sy+20,20,dn); dk(g,"D",sx+44,sy+20,20,rt); dk(g,"LMB",sx,sy+40,31,lm); dk(g,"RMB",sx+33,sy+40,31,rm);
            } else {
                g.fill(sx, sy, sx+maxW, sy+rawH, 0xAA0A1526); g.fill(sx, sy, sx+2, sy+rawH, ZeinTheme.ACCENT_CYAN);
                ZeinTheme.drawBorder(g, sx, sy, maxW, rawH, ed ? ZeinTheme.BORDER_BRIGHT : ZeinTheme.BORDER_GLASS);
                for (int i = 0; i < b.lines.size(); i++) g.text(b.lines.get(i), sx+6, sy+5+i*11, ("info".equals(b.id)&&i==0)?ZeinTheme.ACCENT_CYAN:ZeinTheme.TEXT_WHITE);
            }
            g.popScale();
        }
    }
    public static void measureBox(ZeinGfx g, HudBox b) {
        if ("keystrokes".equals(b.id)) { b.w = Math.round(70*b.scale); b.h = Math.round(62*b.scale); return; }
        int mw = 64; for (String s : b.lines) mw = Math.max(mw, g.textWidth(s)+14);
        b.w = Math.round(mw*b.scale); b.h = Math.round((8+Math.max(1,b.lines.size())*11)*b.scale);
    }
    private static void dk(ZeinGfx g, String l, int x, int y, int bw, boolean dn) {
        g.fill(x,y,x+bw,y+18, dn?0xDD00E5FF:0xAA0A1526); ZeinTheme.drawBorder(g,x,y,bw,18, dn?ZeinTheme.TEXT_WHITE:ZeinTheme.BORDER_GLASS);
        g.centeredText(l, x+bw/2, y+5, dn?ZeinTheme.TEXT_DARK:ZeinTheme.TEXT_WHITE);
    }
}
