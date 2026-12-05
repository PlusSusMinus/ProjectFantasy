package org.example.combat;

import java.util.List;

/** Actual HP lost/restored. resultingHp is null for rejection or a development pass. */
public record ActionResult(boolean accepted, String message, int damage, boolean targetDefeated,
                           int healing, Integer resultingHp, List<CombatEvent> events) {
    public ActionResult {
        events = List.copyOf(events);
    }
    public ActionResult(boolean accepted, String message, int damage, boolean targetDefeated,
                        int healing, Integer resultingHp) {
        this(accepted, message, damage, targetDefeated, healing, resultingHp, List.of());
    }
    public ActionResult(boolean accepted, String message, int damage, boolean targetDefeated) {
        this(accepted, message, damage, targetDefeated, 0, null);
    }
}
