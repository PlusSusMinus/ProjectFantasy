package org.example.combat;

import java.util.Map;

/** One immutable presentation step. Roster snapshots keep later changes to other units hidden. */
public record CombatEvent(Kind kind, String unitId, String message,
                          Map<String, Values> before, Map<String, Values> after) {
    public enum Kind { ACTION, CALC_GAINED, IGNITE_APPLIED, IGNITE_REFRESHED, IGNITE_TICK, IGNITE_EXPIRED, DEFEAT, SHIELDING_EXPIRED }

    public record Values(int hp, int sp, boolean shielding, int igniteTicks, int calc) {
        public static Values of(CombatantState unit) {
            return new Values(unit.hp(), unit.sp(), unit.isShielding(), unit.igniteTicks(), unit.calc());
        }
    }

    public CombatEvent {
        before = Map.copyOf(before);
        after = Map.copyOf(after);
    }
}
