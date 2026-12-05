package org.example.gdxcombat;

import org.example.presentation.battle.BattleController;
import org.example.presentation.battle.BattleController.Feedback;

/** A revision gets its own elapsed time. Advancing this clock never applies HP changes. */
final class Playback {
    private static final float SECONDS = 0.75f;
    private long revision = -1;
    private float elapsed;

    void advance(BattleController session, float delta) {
        if (revision != session.revision()) {
            revision = session.revision();
            elapsed = 0;
            return; // Show the starting pose even after a long previous frame.
        }
        if (session.feedback() != null) {
            elapsed = Math.min(SECONDS, elapsed + delta);
            if (elapsed >= SECONDS) {
                session.finishPresentation(revision);
                revision = session.revision();
                elapsed = 0;
            }
        }
    }

    float progress() { return elapsed / SECONDS; }

    int displayedHp(String id, int current, Feedback hit) {
        if (hit == null) return current;
        var step = hit.event();
        int from = step.before().get(id).hp();
        int to = step.after().get(id).hp();
        double t = Math.max(0, (progress() - 0.25) / 0.75);
        double remaining = 1 - t * t * (3 - 2 * t);
        return (int) Math.round(to + remaining * (from - to));
    }
}
