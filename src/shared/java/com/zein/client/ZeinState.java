package com.zein.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import java.util.*;
public class ZeinState {
    public static boolean zooming = false;
    private static final Deque<Long> lmb = new ArrayDeque<>(), rmb = new ArrayDeque<>();
    private static boolean prevL = false, prevR = false;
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
    public static void tick(Minecraft mc) {
        if (mc.player != null && ZeinConfig.toggleSprint && mc.options.keyUp.isDown() && !mc.player.isShiftKeyDown()) {
            mc.player.setSprinting(true);
        }
    }
    public static List<String> buildHudLines(Minecraft mc) {
        List<String> lines = new ArrayList<>();
        if (mc.player == null) return lines;
        lines.add("ZeinClient");
        if (ZeinConfig.showFps) lines.add("FPS: " + mc.getFps());
        if (ZeinConfig.showPing) {
            int ping = 0;
            if (mc.getConnection() != null) { PlayerInfo pi = mc.getConnection().getPlayerInfo(mc.player.getUUID()); if (pi != null) ping = pi.getLatency(); }
            lines.add("Ping: " + ping + "ms");
        }
        if (ZeinConfig.showCoords) {
            lines.add(String.format("XYZ: %d, %d, %d (%s)", (int)Math.floor(mc.player.getX()), (int)Math.floor(mc.player.getY()), (int)Math.floor(mc.player.getZ()), facing(mc.player.getYRot())));
        }
        if (ZeinConfig.showCps) lines.add("CPS: " + getLmbCps() + " | " + getRmbCps());
        if (ZeinConfig.toggleSprint) lines.add("[Sprint: ON]");
        return lines;
    }
    public static List<String> buildRightLines(Minecraft mc) {
        List<String> lines = new ArrayList<>();
        if (mc.player == null) return lines;
        if (ZeinConfig.showArmor) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            String[] names = {"Helm","Chest","Legs","Boots"};
            for (int i = 0; i < 4; i++) {
                ItemStack st = mc.player.getItemBySlot(slots[i]);
                if (!st.isEmpty() && st.isDamageableItem()) lines.add(names[i] + ": " + (st.getMaxDamage() - st.getDamageValue()));
            }
        }
        if (ZeinConfig.showPotions) {
            for (MobEffectInstance ef : mc.player.getActiveEffects()) {
                int s = ef.getDuration() / 20;
                lines.add(ef.getEffect().value().getDisplayName().getString() + " " + (s/60) + ":" + String.format("%02d", s%60));
            }
        }
        return lines;
    }
    private static String facing(float yaw) {
        float y = ((yaw % 360) + 360) % 360;
        if (y < 45 || y >= 315) return "S";
        if (y < 135) return "W";
        if (y < 225) return "N";
        return "E";
    }
}
