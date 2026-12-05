package org.example.animation;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

/** Standalone desktop launcher for the geometric motion study. */
public final class AnimationDemoMain {
    private AnimationDemoMain() {}

    public static void main(String[] args) {
        var config = new Lwjgl3ApplicationConfiguration();
        config.setTitle(AnimationScene.TITLE);
        var display = Lwjgl3ApplicationConfiguration.getDisplayMode();
        int width = Math.min(1280, display.width * 4 / 5);
        int height = Math.min(720, display.height * 4 / 5);
        config.setWindowedMode(width, height);
        config.disableAudio(true);
        config.useVsync(true);
        new Lwjgl3Application(new AnimationScene(), config);
    }
}
