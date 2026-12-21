package com.codingisfun2831t.omegavoxel.ui;

import com.codingisfun2831t.omegavoxel.assets.Texture;
import com.codingisfun2831t.omegavoxel.assets.Textures;
import com.codingisfun2831t.omegavoxel.level.block.Block;
import com.codingisfun2831t.omegavoxel.rendering.*;
import org.joml.Matrix4f;
import org.joml.Vector2i;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL33;

import java.util.Stack;

public class UIRenderer {
    private ShaderProgram shaders;
    private VBO vbo;
    private FontRenderer text;

    private Vector2i translation;
    private Stack<Vector2i> translations;

    public UIRenderer(Textures t) {
        this.vbo = new VBO(1024, true);
        this.shaders = new ShaderProgram("/shaders/ui.vert", "/shaders/ui.frag");
        this.text = new FontRenderer(vbo, t);
        translations = new Stack<>();
        translation = new Vector2i();

        this.vbo.useTextures(t);
    }

    private void start() {
        vbo.start(GL33.GL_TRIANGLES);
    }

    private ScaledResolution res;
    public void begin(ScaledResolution res) {
        start();
        translations.clear();
        translation.set(0,0);

        this.res = res;
    }

    public int getWidth() {
        return res.width;
    }

    public int getHeight() {
        return res.height;
    }

    public void end() {
        GL33.glDisable(GL33.GL_DEPTH_TEST);
        GL33.glDisable(GL33.GL_CULL_FACE);
        GL33.glDisable(GL33.GL_ALPHA_TEST);
        GL33.glEnable(GL33.GL_BLEND);

        Matrix4f mat = new Matrix4f();
        mat.ortho2D(0.0f, res.width, res.height, 0.0f);
        shaders.bind();
        shaders.setUniform("uProjection", mat);
        shaders.setUniform("uUseTexture", vbo.getBoundTexture() != null);

        vbo.end();
        vbo.draw();
        shaders.unbind();

        GL33.glEnable(GL33.GL_DEPTH_TEST);
        GL33.glEnable(GL33.GL_CULL_FACE);

        GL33.glDisable(GL33.GL_BLEND);
    }

    private void blockEnd(Matrix4f view) {
        GL33.glDisable(GL33.GL_CULL_FACE);
        GL33.glEnable(GL33.GL_BLEND);

        Matrix4f projection = new Matrix4f()
                .ortho(
                        0.0f, res.width,
                        res.height, 0.0f,
                        -1000.0f, 1000.0f
                );

        Matrix4f combined = projection.mul(view);

        shaders.bind();
        shaders.setUniform("uProjection", combined);
        shaders.setUniform("uUseTexture", vbo.getBoundTexture() != null);

        vbo.end();
        vbo.draw();

        shaders.unbind();

        GL33.glEnable(GL33.GL_CULL_FACE);
        GL33.glDisable(GL33.GL_BLEND);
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
        start();
        x += translation.x;
        y += translation.y;
        text.drawText(x, y, str);
        end();
    }

    public void drawTextWithShadow(int x, int y, String str) {
        start();
        x += translation.x;
        y += translation.y;
        text.drawTextWithShadow(x, y, str);
        end();
    }

    public void drawCenteredTextWithShadow(int x, int y, String str) {
        start();
        x += translation.x;
        y += translation.y;
        text.drawTextWithShadow(x - text.measureText(str) / 2, y, str);
        end();
    }

    public void drawCenteredTextWithShadow(int x, int y, String str, Color clr) {
        start();
        x += translation.x;
        y += translation.y;
        text.drawTextWithShadow(x - text.measureText(str) / 2, y, str, clr);
        end();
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

        vbo.bind((Texture) null);
        start();
        vbo.c(color);
        vbo.quadxy(left, top,
                right, top,
                right, bottom,
                left, bottom);
        end();
    }

    public void drawTexturedRect(Texture tex, int left, int top, int right, int bottom, int u, int v, int uvWidth, int uvHeight) {
        left += translation.x;
        top += translation.y;
        right += translation.x;
        bottom += translation.y;

        start();
        vbo.bind(tex);
        vbo.c(255, 255, 255);

        vbo.quadxyuv(left, top, u, v,
                   right, top, u + uvWidth, v,
                   right, bottom, u + uvWidth, v + uvHeight,
                   left, bottom, u, v + uvHeight);
        end();
    }

    public void drawTexturedRect(Texture tex, Rectangle rect, int u, int v, int uvWidth, int uvHeight) {
        drawTexturedRect(tex, rect.getLeft(), rect.getTop(), rect.getRight(), rect.getBottom(), u, v, uvWidth, uvHeight);
    }

    public void drawTexturedRect(Texture tex, Rectangle rect, int u, int v) {
        Vector2i size = rect.getSize();
        drawTexturedRect(tex, rect, u, v, size.x, size.y);
    }

    public void drawGradientRect(Rectangle rect, Color topColor, Color bottomColor) {
        int left = rect.getLeft() + translation.x;
        int right = rect.getRight() + translation.x;
        int top = rect.getTop() + translation.y;
        int bottom = rect.getBottom() + translation.y;

        start();

        vbo.bind((Texture) null);

        vbo.quadxyc(
                left, top, topColor,
                right, top, topColor,
                right, bottom, bottomColor,
                left, bottom, bottomColor
        );

        end();
    }

    public Texture loadTex(String path) {
        return vbo.loadTex(path);
    }

    public void drawBlock(Block block, int x, int y, int scale) {
        scale *= 0.7f;

        x += translation.x;
        y += translation.y;

        end();

        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();

        Matrix4f view = new Matrix4f()
                .translate(
                        x + scale * 0.7f,
                        y + scale * 0.7f,
                        0.0f
                )
                .rotateX((float) Math.toRadians(-30))
                .rotateY((float) Math.toRadians(45))
                .scale(scale, -scale, scale)
                .translate(-0.5f, -0.5f, -0.5f);

        GL11.glEnable(GL11.GL_DEPTH_TEST);

        start();
        block.render(null, vbo, 0, 0, 0);
        blockEnd(view);

        GL11.glDisable(GL11.GL_DEPTH_TEST);

        GL11.glPopMatrix();
    }
}
