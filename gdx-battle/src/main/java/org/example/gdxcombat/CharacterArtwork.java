package org.example.gdxcombat;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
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

    static TextureRegionDrawable load(FileHandle file) {
        if (!file.exists()) return null;
        try {
            // Decode before allocating a texture so a corrupt export needs no GPU cleanup.
            Pixmap pixels = new Pixmap(file);
            try {
                int height = groundedHeight(pixels);
                if (height == 0) throw new GdxRuntimeException("Image is fully transparent.");
                Texture texture = new Texture(pixels);
                texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                return new TextureRegionDrawable(new TextureRegion(texture, 0, 0, pixels.getWidth(), height));
            } finally {
                pixels.dispose();
            }
        } catch (GdxRuntimeException error) {
            System.getLogger(CharacterArtwork.class.getName()).log(System.Logger.Level.WARNING,
                    "Could not load " + file.path() + ". Using the character rectangle.", error);
            return null;
        }
    }

    // Keep the artist's horizontal framing. Remove only fully transparent rows below the stance.
    static int groundedHeight(Pixmap pixels) {
        for (int y = pixels.getHeight() - 1; y >= 0; y--) {
            for (int x = 0; x < pixels.getWidth(); x++) {
                if ((pixels.getPixel(x, y) & 0xff) != 0) return y + 1;
            }
        }
        return 0;
    }

    static void attach(Button card, Drawable artwork, float scale) {
        Image image = new Image(artwork, Scaling.fit, Align.bottom);
        float width = (card.getWidth() - 2 * INSET) * scale;
        float height = (card.getHeight() - 2 * INSET) * scale;
        image.setBounds((card.getWidth() - width) / 2, INSET, width, height);
        image.setTouchable(Touchable.disabled);
        card.setTouchable(Touchable.enabled);
        card.addActor(image);
    }
}
