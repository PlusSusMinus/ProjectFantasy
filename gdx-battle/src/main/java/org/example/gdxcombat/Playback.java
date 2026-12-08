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

    float displayedHp(String id, int current, Feedback hit) {
        if (hit == null) return current;
        int from = hit.event().before().get(id).hp();
        int to = hit.event().after().get(id).hp();
        if (to < from) return progress() < 0.25f ? from : to;
        return easedHp(from, to, 0.25f);
    }

    float trailingHp(String id, int current, Feedback hit) {
        if (hit == null) return current;
        int from = hit.event().before().get(id).hp();
        int to = hit.event().after().get(id).hp();
        return easedHp(from, to, to < from ? 0.42f : 0.25f);
    }

    private float easedHp(int from, int to, float start) {
        float t = Math.max(0, (progress() - start) / (1 - start));
        float remaining = 1 - t * t * (3 - 2 * t);
        return to + remaining * (from - to);
    }
}
