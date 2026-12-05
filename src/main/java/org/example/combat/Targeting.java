package org.example.combat;

/** Relationship/life checks shared by menus and authoritative execution. Membership is battle-owned. */
public enum Targeting {
    LIVING_ALLY, LIVING_OPPONENT, SELF;
    public boolean allows(CombatantState actor, CombatantState target) {
        return actor != null && target != null && !target.isDefeated()
                && (this == SELF ? actor == target : this == LIVING_ALLY ? actor.team() == target.team() : actor.team() != target.team());
    }
}

