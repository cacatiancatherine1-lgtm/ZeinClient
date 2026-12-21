package com.zein.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.client.input.MouseButtonEvent;
import java.util.function.Consumer;
public class ZeinScreenHost extends Screen implements ZeinHost {
    protected final ZeinScreenLogic logic;
    public final Screen vanillaParent;
    private EditBox searchBox;
    public ZeinScreenHost(ZeinScreenLogic logic) { this(logic, null); }
    public ZeinScreenHost(ZeinScreenLogic logic, Screen vanillaParent) { super(Component.literal("ZeinClient")); this.logic = logic; this.vanillaParent = vanillaParent; }
    @Override protected void init() { super.init(); this.searchBox = null; logic.init(this.width, this.height, this); }
    @Override public void setSearchBox(int x, int y, int w, int h, String initial, Consumer<String> onChange) {
        if (searchBox == null) {
            searchBox = new EditBox(this.font, x, y, w, h, Component.literal("Search"));
            searchBox.setValue(initial); searchBox.setHint(Component.literal("Search mods..."));
            searchBox.setResponder(onChange); this.addRenderableWidget(searchBox);
        }
    }
    @Override public void setSkinWidget(int x, int y, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        PlayerSkinWidget psw = new PlayerSkinWidget(w, h, mc.getEntityModels(), () -> DefaultPlayerSkin.get(mc.getUser().getProfileId()));
        psw.setPosition(x, y);
        this.addRenderableWidget(psw);
    }
    @Override public void clearHostWidgets() { this.searchBox = null; this.clearWidgets(); }
    @Override public Object rawScreen() { return this; }
    @Override public int width() { return this.width; }
    @Override public int height() { return this.height; }
    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float d) { if (Minecraft.getInstance().level == null) this.extractPanorama(g, d); logic.render(new ZeinGfxImpl(g, this.font, this.width, this.height), mx, my, d); super.extractRenderState(g, mx, my, d); } @Override public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float d) {}
    @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) { if (super.mouseClicked(e, dbl)) return true; if (searchBox != null) this.setFocused(null); return logic.mouseClicked(e.x(), e.y(), e.button()); } @Override public boolean mouseReleased(MouseButtonEvent e) { boolean s = super.mouseReleased(e); return logic.mouseReleased(e.x(), e.y(), e.button()) || s; } @Override public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) { if (super.mouseDragged(e, dx, dy)) return true; return logic.mouseDragged(e.x(), e.y(), e.button(), dx, dy); } @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) { if (logic.mouseScrolled(mx, my, sy)) return true; return super.mouseScrolled(mx, my, sx, sy); }
    @Override public void onClose() { logic.onClose(); }
    @Override public boolean isPauseScreen() { return false; }
}
