package com.zein.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
public class ZeinHud {
    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        ZeinHudRenderer.render(new ZeinGfxImpl(g, mc.font, g.guiWidth(), g.guiHeight()), mc, false);
    }
}
