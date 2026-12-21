package com.zein.client;
import java.util.function.Consumer;
public interface ZeinHost {
    void setSearchBox(int x, int y, int w, int h, String initial, Consumer<String> onChange);
    void setSkinWidget(int x, int y, int w, int h);
    void clearHostWidgets();
    Object rawScreen();
    int width();
    int height();
}
