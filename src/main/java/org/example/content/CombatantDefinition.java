package org.example.content;

import org.example.combat.ActionId;

import java.util.Set;

/** Immutable shared content. HP must be positive and attack/defence/speed nonnegative.
 * Invalid values throw IllegalArgumentException; null actions are rejected.
 */
public record CombatantDefinition(String id, String name, int maximumHp,
                                  int attack, int defence, int speed, int artsAttack, int resistance, Set<ActionId> actions) {
    /** Physical-only fixture/content convenience; Arts stats default to zero. */
    public CombatantDefinition(String id, String name, int maximumHp, int attack, int defence,
                               int speed, Set<ActionId> actions) {
        this(id, name, maximumHp, attack, defence, speed, 0, 0, actions);
    }
    public CombatantDefinition {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Definition ID and name must be nonblank.");
        }
        if (maximumHp <= 0 || attack < 0 || defence < 0 || speed < 0 || artsAttack < 0 || resistance < 0) {
            throw new IllegalArgumentException("Maximum HP must be positive; stats cannot be negative.");
        }
        actions = Set.copyOf(actions);
    }
}

