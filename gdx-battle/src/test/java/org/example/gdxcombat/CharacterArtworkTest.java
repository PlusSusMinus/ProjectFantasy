package org.example.gdxcombat;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Files;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable;
import com.badlogic.gdx.utils.GdxNativesLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CharacterArtworkTest {
    @Test void missingAndUnreadableExportsFallBack(@TempDir Path directory) throws IOException {
        Path export = directory.resolve("ifrit_idle.png");
        var file = new FileHandle(export.toFile());
        assertNull(CharacterArtwork.load(file));
        java.nio.file.Files.writeString(export, "invalid PNG");
        GdxNativesLoader.load();
        assertNull(CharacterArtwork.load(file));
    }

    @Test void portraitAndLandscapeFitAtFootAnchorAndLeaveWholeCardClickable() {
        Files previous = Gdx.files;
        Gdx.files = new Lwjgl3Files();
        try {
            checkFit(100, 300, 1f, 83, 249);
            checkFit(300, 100, 1f, 324, 108);
            checkFit(648, 498, 1f, 324, 249);
            checkFit(300, 100, 0.5f, 162, 54);
        } finally {
            Gdx.files = previous;
        }
    }

    private void checkFit(int width, int height, float scale, int expectedWidth, int expectedHeight) {
        Button card = new Button(new Button.ButtonStyle());
        card.setBounds(125, 595, 340, 265);
        // Dimension-only drawable. This check does not create or render an image.
        var drawable = new BaseDrawable();
        drawable.setMinWidth(width);
        drawable.setMinHeight(height);
        CharacterArtwork.attach(card, drawable, scale);
        Image image = (Image) card.getChildren().peek();
        image.validate();
        assertEquals(expectedWidth, image.getImageWidth(), 0.01f);
        assertEquals(expectedHeight, image.getImageHeight(), 0.01f);
        // Scene2D aligns to integral reference units.
        float localCentre = image.getX() + image.getImageX() + image.getImageWidth() / 2;
        assertEquals(295, card.getX() + localCentre, 0.5f);
        assertEquals(603, card.getY() + image.getY() + image.getImageY());
        assertNull(image.hit(1, 1, true));
        assertSame(card, card.hit(1, 1, true));
        assertSame(card, card.hit(170, 130, true));
        assertSame(card, card.hit(339, 264, true));
        assertNull(card.hit(340, 265, true));
    }
}
