package org.example.animation;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import static org.example.animation.DemoMotion.Cue.*;

final class AnimationScene extends ApplicationAdapter {
    static final String TITLE = "Animation prototype — sample data";
    private static final int WIDTH = 1920, HEIGHT = 1080;
    private static final int ART_WIDTH = 280, ART_HEIGHT = 320;
    private static final Color IFRIT = Color.valueOf("AC543B");
    private static final Color SARIA = Color.valueOf("34736B");
    private static final Color ENEMY = Color.valueOf("716397");
    private static final Color INK = Color.valueOf("283746");
    private static final Color PAPER = Color.valueOf("F1F3F2");
    private static final Color TRACK = Color.valueOf("C8D2D2");

    private final DemoMotion motion = new DemoMotion();
    private FitViewport viewport;
    private ShapeRenderer shapes;
    private SpriteBatch batch;
    private BitmapFont font;

    @Override public void create() {
        viewport = new FitViewport(WIDTH, HEIGHT);
        shapes = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.setColor(INK);
    }

    @Override public void resize(int width, int height) {
        if (width > 0 && height > 0) viewport.update(width, height, true);
    }

    @Override public void render() {
        motion.advance(Gdx.graphics.getDeltaTime());
        handleKeys();
        ScreenUtils.clear(0.10f, 0.14f, 0.17f, 1);
        viewport.apply();
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        batch.setProjectionMatrix(viewport.getCamera().combined);

        float ifritX = 640 + motion.attackX();
        float ifritY = 450 + motion.idleY(0);
        float sariaY = 450 + motion.idleY(1);
        float enemyX = 1420 + motion.recoilX();
        float enemyY = 450 + motion.idleY(2);
        float panelX = 100 - 1620 * (1 - motion.panelVisible());

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        rect(PAPER, 0, 0, WIDTH, HEIGHT);
        box(INK, panelX, 122, 1500, 120, 4);
        box(SARIA, 170, sariaY, ART_WIDTH, ART_HEIGHT, motion.defenceBorder());
        box(IFRIT, ifritX, ifritY, ART_WIDTH, ART_HEIGHT, 4);
        box(ENEMY, enemyX, enemyY, ART_WIDTH, ART_HEIGHT, 4);
        hpBar(170, 0.8f, SARIA);
        hpBar(640, 0.9f, IFRIT);
        hpBar(1420, motion.hpShown() / 100f, ENEMY);
        shapes.end();

        batch.begin();
        label(TITLE, 100, 1000, 3);
        String status = motion.active() == null ? "Ready" : motion.active().name();
        label(status + "    /    Idle " + (motion.idleEnabled() ? "on" : "off"), 100, 900, 1.8f);
        label("Saria", 200, sariaY + 177, 2.5f);
        label("Ifrit", ifritX + 30, ifritY + 177, 2.5f);
        label("Training Enemy", enemyX + 18, enemyY + 177, 2.1f);
        label("80 / 100 HP", 170, 356, 1.8f);
        label("90 / 100 HP", 640, 356, 1.8f);
        label(Math.round(motion.hpShown()) + " / 100 HP", 1420, 356, 1.8f);
        label("Action panel", panelX + 24, 217, 2);
        label("A   Attack       H   Hit response       D   Defence       B   HP feedback", panelX + 24, 166, 1.8f);
        label("I   Toggle idle       M   Slide panel       R   Reset demo       Esc   Close", 100, 78, 1.8f);
        batch.end();
    }

    private void handleKeys() {
        if (pressed(Keys.ESCAPE)) Gdx.app.exit();
        else if (pressed(Keys.R)) motion.reset();
        else if (pressed(Keys.I)) motion.toggleIdle();
        else if (pressed(Keys.A)) motion.start(ATTACK);
        else if (pressed(Keys.H)) motion.start(HIT);
        else if (pressed(Keys.D)) motion.start(DEFEND);
        else if (pressed(Keys.B)) motion.start(HP);
        else if (pressed(Keys.M)) motion.start(MENU);
    }

    private boolean pressed(int key) { return Gdx.input.isKeyJustPressed(key); }

    private void hpBar(float x, float fraction, Color color) {
        rect(TRACK, x, 380, ART_WIDTH, 20);
        rect(color, x, 380, ART_WIDTH * fraction, 20);
    }

    private void box(Color border, float x, float y, float width, float height, float thickness) {
        rect(border, x, y, width, height);
        rect(Color.WHITE, x + thickness, y + thickness, width - 2 * thickness, height - 2 * thickness);
    }

    private void rect(Color color, float x, float y, float width, float height) {
        shapes.setColor(color);
        shapes.rect(x, y, width, height);
    }

    private void label(String text, float x, float y, float scale) {
        font.getData().setScale(scale);
        font.draw(batch, text, x, y);
    }

    @Override public void dispose() {
        font.dispose();
        batch.dispose();
        shapes.dispose();
    }
}
