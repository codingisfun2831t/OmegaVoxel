package com.codingisfun2831t.omegavoxel.ui;

import com.codingisfun2831t.omegavoxel.assets.Texture;
import com.codingisfun2831t.omegavoxel.level.block.Block;
import com.codingisfun2831t.omegavoxel.rendering.FontRenderer;
import com.codingisfun2831t.omegavoxel.rendering.IMRenderer;
import com.codingisfun2831t.omegavoxel.rendering.ScaledResolution;
import org.joml.Vector2i;
import org.lwjgl.opengl.GL11;

import java.util.Stack;

public class UIRenderer {
    private IMRenderer r;
    private FontRenderer text;

    private Vector2i translation;
    private Stack<Vector2i> translations;

    public UIRenderer(IMRenderer r, FontRenderer text) {
        this.r = r;
        this.text = text;
        translations = new Stack<>();
        translation = new Vector2i();
    }

    private ScaledResolution res;
    public void begin(ScaledResolution res) {
        translations.clear();
        translation.set(0,0);

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);

        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0, res.width, res.height, 0.0, -100.0, 100.0);

        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glLoadIdentity();

        this.res = res;
    }

    public int getWidth() {
        return res.width;
    }

    public int getHeight() {
        return res.height;
    }

    public void end() {
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_CULL_FACE);

        GL11.glDisable(GL11.GL_BLEND);
    }

    public void pushTranslation(Vector2i addition) {
        translations.push(new Vector2i(translation));
        translation.add(addition);
    }

    public void popTranslation() {
        translation.set(translations.pop());
    }

    public int measureText(String str) {
        return text.measureText(str);
    }

    public void drawText(int x, int y, String str) {
        x += translation.x;
        y += translation.y;
        text.drawText(x, y, str);
    }

    public void drawTextWithShadow(int x, int y, String str) {
        x += translation.x;
        y += translation.y;
        text.drawTextWithShadow(x, y, str);
    }

    public void drawCenteredTextWithShadow(int x, int y, String str) {
        x += translation.x;
        y += translation.y;
        text.drawTextWithShadow(x - text.measureText(str) / 2, y, str);
    }

    public void drawCenteredTextWithShadow(int x, int y, String str, Color clr) {
        x += translation.x;
        y += translation.y;
        text.drawTextWithShadow(x - text.measureText(str) / 2, y, str, clr);
    }

    public void drawRect(Rectangle rect, Color color) {
        int left = rect.getLeft();
        int right = rect.getRight();
        int top = rect.getTop();
        int bottom = rect.getBottom();

        left += translation.x;
        top += translation.y;
        right += translation.x;
        bottom += translation.y;

        r.bind((Texture) null);
        r.start(GL11.GL_TRIANGLES);
        r.c(color);
        r.quadxy(left, top,
                right, top,
                right, bottom,
                left, bottom);
    }

    public void drawTexturedRect(Texture tex, int left, int top, int right, int bottom, int u, int v, int uvWidth, int uvHeight) {
        left += translation.x;
        top += translation.y;
        right += translation.x;
        bottom += translation.y;

        r.bind(tex);
        r.start(GL11.GL_TRIANGLES);
        r.c(255, 255, 255);

        r.quadxyuv(left, top, u, v,
                   right, top, u + uvWidth, v,
                   right, bottom, u + uvWidth, v + uvHeight,
                   left, bottom, u, v + uvHeight);
    }

    public void drawTexturedRect(Texture tex, Rectangle rect, int u, int v, int uvWidth, int uvHeight) {
        drawTexturedRect(tex, rect.getLeft(), rect.getTop(), rect.getRight(), rect.getBottom(), u, v, uvWidth, uvHeight);
    }

    public void drawTexturedRect(Texture tex, Rectangle rect, int u, int v) {
        Vector2i size = rect.getSize();
        drawTexturedRect(tex, rect, u, v, size.x, size.y);
    }

    public void drawGradientRect(Rectangle rect, Color topColor, Color bottomColor) {
        int left = rect.getLeft();
        int right = rect.getRight();
        int top = rect.getTop();
        int bottom = rect.getBottom();

        left += translation.x;
        top += translation.y;
        right += translation.x;
        bottom += translation.y;

        r.bind((Texture) null);
        r.start(GL11.GL_TRIANGLES);

        r.quadxyc(left, top, topColor,
                  right, top, topColor,
                  right, bottom, bottomColor,
                  left, bottom, bottomColor);
    }

    public Texture loadTex(String path) {
        return r.loadTex(path);
    }

    public void drawBlock(Block block, int x, int y, int scale) {
        scale *= 0.7f;

        x += translation.x;
        y += translation.y;
        r.end();

        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();

        GL11.glTranslatef(x + scale / 2.0F, y + scale * 0.6f, 0.0F);
        GL11.glScalef(scale, -scale, scale);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);

        GL11.glRotatef(30.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);

        GL11.glEnable(GL11.GL_DEPTH_TEST);

        r.start(GL11.GL_TRIANGLES);
        block.render(null, r, 0, 0, 0);
        r.end();

        GL11.glDisable(GL11.GL_DEPTH_TEST);

        GL11.glPopMatrix();
    }
}
