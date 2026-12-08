package org.example.gdxcombat;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.badlogic.gdx.utils.Scaling;

import static org.example.content.ProvisionalCombatDefinitions.*;

/** One still per combat definition. Scale is a fraction of the card's aspect-fit area. */
enum CharacterArtwork {
    IFRIT_IDLE(IFRIT.id(), "ifrit_idle.png", 1f),
    SARIA_IDLE(SARIA.id(), "saria_idle.png", 1f),
    ASTGENNE_IDLE(ASTGENNE.id(), "astgenne_idle.png", 1f),
    DUMMY_IDLE(PLACEHOLDER_ENEMY.id(), "dummy_idle.png", 1f);

    private static final float INSET = 8;
    final String contentId;
    final String resource;
    final float scale;

    CharacterArtwork(String contentId, String filename, float scale) {
        this.contentId = contentId;
        this.resource = "art/characters/" + filename;
        this.scale = scale;
    }

    record Still(TextureRegionDrawable drawable, Rectangle visibleFraction) {}

    static Still load(FileHandle file) { return load(file, true); }

    static TextureRegionDrawable loadPortrait(FileHandle file) {
        Still still = load(file, false);
        return still == null ? null : still.drawable();
    }

    private static Still load(FileHandle file, boolean trimGround) {
        if (!file.exists()) return null;
        try {
            // Decode before allocating a texture so a corrupt export needs no GPU cleanup.
            Pixmap pixels = new Pixmap(file);
            try {
                Rectangle bounds = visibleBounds(pixels);
                int height = trimGround ? (int)(bounds.y + bounds.height) : pixels.getHeight();
                Rectangle fraction = new Rectangle(bounds.x / pixels.getWidth(),
                        (height - bounds.y - bounds.height) / height,
                        bounds.width / pixels.getWidth(), bounds.height / height);
                Texture texture = new Texture(pixels);
                texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                return new Still(new TextureRegionDrawable(new TextureRegion(texture, 0, 0, pixels.getWidth(), height)), fraction);
            } finally {
                pixels.dispose();
            }
        } catch (GdxRuntimeException error) {
            System.getLogger(CharacterArtwork.class.getName()).log(System.Logger.Level.WARNING,
                    "Could not load " + file.path() + ". Using the labelled fallback.", error);
            return null;
        }
    }

    // Keep the artist's horizontal framing. Remove only fully transparent rows below the stance.
    private static Rectangle visibleBounds(Pixmap pixels) {
        int left = pixels.getWidth(), top = pixels.getHeight(), right = -1, bottom = -1;
        for (int y = 0; y < pixels.getHeight(); y++) {
            for (int x = 0; x < pixels.getWidth(); x++) {
                if ((pixels.getPixel(x, y) & 0xff) == 0) continue;
                left = Math.min(left, x);
                top = Math.min(top, y);
                right = Math.max(right, x);
                bottom = y;
            }
        }
        if (right < 0) throw new GdxRuntimeException("Image is fully transparent.");
        return new Rectangle(left, top, right - left + 1, bottom - top + 1);
    }

    static Image attach(Button card, Drawable artwork, float scale) {
        Image image = new Image(artwork, Scaling.fit, Align.bottom);
        float width = (card.getWidth() - 2 * INSET) * scale;
        float height = (card.getHeight() - 2 * INSET) * scale;
        image.setBounds((card.getWidth() - width) / 2, INSET, width, height);
        image.setTouchable(Touchable.disabled);
        card.setTouchable(Touchable.enabled);
        card.addActor(image);
        return image;
    }
}
