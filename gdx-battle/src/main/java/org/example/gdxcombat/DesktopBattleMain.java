package org.example.gdxcombat;

import org.example.content.ProvisionalCombatDefinitions;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

/** Desktop launcher for the playable encounter. */
public final class DesktopBattleMain {
    private DesktopBattleMain() {}

    public static void main(String[] args) {
        var config = new Lwjgl3ApplicationConfiguration();
        var display = Lwjgl3ApplicationConfiguration.getDisplayMode();
        config.setTitle("Project Fantasy | Combat");
        config.setWindowedMode(Math.min(1440, display.width * 4 / 5), Math.min(810, display.height * 4 / 5));
        config.disableAudio(true);
        config.useVsync(true);
        var options = java.util.Arrays.asList(args);
        CombatScreen screen;
        if (options.contains("--two-enemies")) {
            screen = new CombatScreen(ProvisionalCombatDefinitions::twoEnemyBattle);
        } else if (options.contains("--ignite-review")) {
            screen = new CombatScreen(ProvisionalCombatDefinitions::igniteReviewBattle);
        } else if (options.contains("--calc-review")) {
            screen = new CombatScreen(ProvisionalCombatDefinitions::calcReviewBattle);
        } else {
            screen = new CombatScreen(ProvisionalCombatDefinitions::newBattle);
        }
        new Lwjgl3Application(screen, config);
    }
}
