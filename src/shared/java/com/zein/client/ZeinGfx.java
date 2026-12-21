package com.zein.client;
public interface ZeinGfx {
    void fill(int x1, int y1, int x2, int y2, int color);
    void text(String s, int x, int y, int color);
    void centeredText(String s, int cx, int y, int color);
    int textWidth(String s);
    int width();
    int height();
    void pushScale(float s);
    void popScale();
}
