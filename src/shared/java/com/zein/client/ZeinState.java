package com.zein.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;
import java.util.*;
public class ZeinState {
    public static ZeinBridge bridge;
    public static boolean zooming = false, bypassTitleOnce = false;
    public static final long sessionStart = System.currentTimeMillis();
    private static final Deque<Long> lmb = new ArrayDeque<>(), rmb = new ArrayDeque<>();
    private static boolean prevL = false, prevR = false, hasPrevPos = false, wasSneakForced = false;
    public static double lastReach = 0.0, speedBps = 0.0;
    public static long lastReachTime = 0, lastComboTime = 0;
    public static int combo = 0;
    private static int prevHurtTime = 0, savedFpsLimit = -1;
    private static double prevX = 0, prevZ = 0;
    private static long lastGcTime = 0;

    public static void sampleInputs(Minecraft mc) {
        long now = System.currentTimeMillis();
        boolean dl = mc.options.keyAttack.isDown(), dr = mc.options.keyUse.isDown();
        if (dl && !prevL) lmb.addLast(now);
        if (dr && !prevR) rmb.addLast(now);
        prevL = dl; prevR = dr;
        while (!lmb.isEmpty() && now - lmb.peekFirst() > 1000) lmb.removeFirst();
        while (!rmb.isEmpty() && now - rmb.peekFirst() > 1000) rmb.removeFirst();
    }
    public static int getLmbCps() { return lmb.size(); }
    public static int getRmbCps() { return rmb.size(); }
    public static void onAttackEntity(double dist) {
        long now = System.currentTimeMillis();
        lastReach = dist; lastReachTime = now;
        if (now - lastComboTime > 3500) combo = 0;
        combo++; lastComboTime = now;
    }
    public static void tick(Minecraft mc) {
        long now = System.currentTimeMillis();
        if (ZeinConfig.dynamicFps) {
            if (!mc.isWindowActive()) {
                if (savedFpsLimit < 0) savedFpsLimit = mc.options.framerateLimit().get();
                if (mc.options.framerateLimit().get() > 20) mc.options.framerateLimit().set(20);
            } else if (savedFpsLimit >= 0) { mc.options.framerateLimit().set(savedFpsLimit); savedFpsLimit = -1; }
        } else if (savedFpsLimit >= 0) { mc.options.framerateLimit().set(savedFpsLimit); savedFpsLimit = -1; }
        if (ZeinConfig.noViewBob && mc.options.bobView().get()) mc.options.bobView().set(false);
        if (ZeinConfig.cleanOverlays) {
            if (mc.options.screenEffectScale().get() > 0.25) mc.options.screenEffectScale().set(0.25);
            if (mc.options.damageTiltStrength().get() > 0.25) mc.options.damageTiltStrength().set(0.25);
        }
        if (bridge != null) {
            if (ZeinConfig.lowParticles || ZeinConfig.zeinBoost) bridge.setParticlesMinimal(mc, true);
            if (ZeinConfig.noClouds) bridge.setCloudsOff(mc, true);
        }
        if (ZeinConfig.ramCleaner && now - lastGcTime > 60000) {
            Runtime rt = Runtime.getRuntime();
            if (rt.totalMemory() - rt.freeMemory() > rt.maxMemory() * 0.78) System.gc();
            lastGcTime = now;
        }
        if (mc.player == null) { hasPrevPos = false; return; }
        if (ZeinConfig.toggleSprint && mc.options.keyUp.isDown() && !mc.player.isShiftKeyDown()) mc.player.setSprinting(true);
        boolean noScreen = bridge == null || !bridge.hasOpenScreen(mc);
        if (ZeinConfig.toggleSneak && noScreen) { mc.options.keyShift.setDown(true); wasSneakForced = true; }
        else if (wasSneakForced) { mc.options.keyShift.setDown(false); wasSneakForced = false; }
        if (ZeinConfig.clearWeather && mc.level != null) { mc.level.setRainLevel(0f); mc.level.setThunderLevel(0f); }
        double x = mc.player.getX(), z = mc.player.getZ();
        if (hasPrevPos) { double dx = x - prevX, dz = z - prevZ; speedBps = Math.sqrt(dx * dx + dz * dz) * 20.0; }
        prevX = x; prevZ = z; hasPrevPos = true;
        if (mc.player.hurtTime > prevHurtTime) combo = 0;
        prevHurtTime = mc.player.hurtTime;
        if (now - lastComboTime > 3500) combo = 0;
    }
    public static int getPing(Minecraft mc) {
        if (mc.player == null || mc.getConnection() == null) return 0;
        PlayerInfo pi = mc.getConnection().getPlayerInfo(mc.player.getUUID());
        return pi != null ? pi.getLatency() : 0;
    }
    public static String getServerIp(Minecraft mc) { return mc.getCurrentServer() != null ? mc.getCurrentServer().ip : "Singleplayer"; }
    public static String facing(float yaw) {
        float y = ((yaw % 360) + 360) % 360;
        if (y < 22.5 || y >= 337.5) return "S"; if (y < 67.5) return "SW"; if (y < 112.5) return "W";
        if (y < 157.5) return "NW"; if (y < 202.5) return "N"; if (y < 247.5) return "NE"; if (y < 292.5) return "E"; return "SE";
    }
    public static List<String> getArmorLines(Minecraft mc) {
        List<String> lines = new ArrayList<>(); if (mc.player == null) return lines;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        String[] names = {"Helm","Chest","Legs","Boots"};
        for (int i = 0; i < 4; i++) {
            ItemStack st = mc.player.getItemBySlot(slots[i]);
            if (!st.isEmpty() && st.isDamageableItem()) {
                int rem = st.getMaxDamage() - st.getDamageValue();
                lines.add(ZeinConfig.showDurabilityPct ? names[i] + ": " + Math.max(0, Math.round(rem * 100f / Math.max(1, st.getMaxDamage()))) + "%" : names[i] + ": " + rem);
            }
        }
        return lines;
    }
    public static List<String> getPotionLines(Minecraft mc) {
        List<String> lines = new ArrayList<>(); if (mc.player == null) return lines;
        for (MobEffectInstance ef : mc.player.getActiveEffects()) {
            int s = ef.getDuration() / 20;
            lines.add(ef.getEffect().value().getDisplayName().getString() + " " + (s / 60) + ":" + String.format("%02d", s % 60));
        }
        return lines;
    }
    public static int countItem(Minecraft mc, Item item) {
        if (mc.player == null) return 0; Inventory inv = mc.player.getInventory(); int t = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) { ItemStack s = inv.getItem(i); if (!s.isEmpty() && s.is(item)) t += s.getCount(); }
        return t;
    }
    public static int countArrows(Minecraft mc) { return countItem(mc, Items.ARROW) + countItem(mc, Items.SPECTRAL_ARROW) + countItem(mc, Items.TIPPED_ARROW); }
}
