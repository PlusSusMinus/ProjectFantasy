package org.example.gdxcombat;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;

/** Shared font and flat rectangle primitive for this screen. Owns both GPU resources. */
final class BoardWidgets implements Disposable {
    static final Color INK = Color.valueOf("203044");
    static final Color ACTIVE = Color.valueOf("315CAB");
    static final Color LEGAL = Color.valueOf("19765B");
    static final Color PICKED = Color.valueOf("A85613");
    static final Color MUTED = Color.valueOf("647381");
    private final BitmapFont font = new BitmapFont();
    private final Texture white;

    BoardWidgets() {
        Pixmap pixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixel.setColor(Color.WHITE);
        pixel.fill();
        white = new Texture(pixel);
        pixel.dispose();
    }

    Label label(String text, float scale) {
        Label label = new Label(text, new Label.LabelStyle(font, INK));
        label.setFontScale(scale);
        label.setWrap(true);
        label.setAlignment(Align.left);
        return label;
    }

    TextButton button(String text, Color edge, boolean enabled, Runnable click) {
        var style = new TextButton.TextButtonStyle();
        style.font = font;
        style.fontColor = INK;
        style.disabledFontColor = MUTED;
        style.up = box(edge, Color.WHITE, 4);
        style.down = box(PICKED, Color.WHITE, 7);
        var button = new TextButton(text, style);
        button.pad(8);
        button.getLabel().setFontScale(1.7f);
        button.getLabel().setWrap(true);
        button.getLabelCell().grow();
        button.setDisabled(!enabled);
        if (enabled) button.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) { click.run(); }
        });
        return button;
    }

    BaseDrawable box(Color edge, Color fill, float thickness) {
        return new BaseDrawable() {
            @Override public void draw(Batch batch, float x, float y, float width, float height) {
                float previous = batch.getPackedColor();
                batch.setColor(edge);
                batch.draw(white, x, y, width, height);
                if (thickness > 0 && width > 2 * thickness && height > 2 * thickness) {
                    batch.setColor(fill);
                    batch.draw(white, x + thickness, y + thickness, width - 2 * thickness, height - 2 * thickness);
                }
                batch.setPackedColor(previous);
            }
        };
    }

    BaseDrawable outline(Color edge, float thickness) {
        return new BaseDrawable() {
            @Override public void draw(Batch batch, float x, float y, float width, float height) {
                float previous = batch.getPackedColor();
                batch.setColor(edge);
                batch.draw(white, x, y, width, thickness);
                batch.draw(white, x, y + height - thickness, width, thickness);
                batch.draw(white, x, y, thickness, height);
                batch.draw(white, x + width - thickness, y, thickness, height);
                batch.setPackedColor(previous);
            }
        };
    }

    @Override public void dispose() { white.dispose(); font.dispose(); }
}
