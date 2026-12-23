package com.codingisfun2831t.omegavoxel.ui.widgets;

import com.codingisfun2831t.omegavoxel.ui.Color;
import com.codingisfun2831t.omegavoxel.ui.Rectangle;
import com.codingisfun2831t.omegavoxel.ui.UIRenderer;
import com.codingisfun2831t.omegavoxel.ui.Widget;

import java.util.function.Consumer;

import static org.lwjgl.glfw.GLFW.*;
public class Button extends Widget {
    public String text;
    public Consumer<Button> action;

    public Button(String text, int width, Consumer<Button> action) {
        super();

        this.text = text;
        this.action = action;
        setSize(width, 20);
    }

    public Button(String text, int width, Runnable action) {
        this(text, width, (button) -> action.run());
    }

    @Override
    public void renderContent(UIRenderer renderer) {
        drawButtonSprite(renderer, this.hovered ? 1 : 0, getBounds());
        renderer.drawCenteredTextWithShadow(getCenterX(), getTop() + 6, text, hovered ? Color.BUTTON_TEXT_HOVER : Color.WHITE);
    }

    public void mouseClick(int x, int y, int button) {
        if (button == GLFW_MOUSE_BUTTON_LEFT && action != null) action.accept(this);
    }

    public static void drawButtonSprite(UIRenderer renderer, int index, Rectangle rect) {
        renderer.drawTexturedRect(renderer.loadTex("gui/gui.png"), rect, 0, 66 + (index * 20), rect.getWidth() - 2, 20);
        renderer.drawTexturedRect(renderer.loadTex("gui/gui.png"), rect.getRight() - 2,
                rect.getTop(), rect.getRight(), rect.getBottom(), 198,
                66 + (index * 20), 2, 20);
    }
}
