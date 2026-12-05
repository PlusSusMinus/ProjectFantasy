package org.example.combat;

import org.example.content.CombatantDefinition;
import org.example.content.ProvisionalCombatDefinitions;

import java.util.Objects;

/** One hit before mitigation. The source chooses the amount, including for true damage. */
record Damage(Type type, long amount) {
    enum Type { PHYSICAL, ARTS, TRUE }

    Damage {
        Objects.requireNonNull(type);
        if (amount < 0) throw new IllegalArgumentException("Damage amount cannot be negative.");
    }

    static Damage forAttack(ActionId action, CombatantDefinition attacker) {
        return switch (action) {
            case SWORD_SWING, BASIC_ATTACK, STRIKE -> new Damage(Type.PHYSICAL, attacker.attack());
            case HEAVY_STRIKE -> new Damage(Type.PHYSICAL,
                    (long) attacker.attack() + ProvisionalCombatDefinitions.HEAVY_STRIKE_POWER_BONUS);
            case PYROCLASM -> new Damage(Type.ARTS, attacker.artsAttack());
            case FIRST_AID, SHIELDING -> throw new IllegalArgumentException("Action does not deal damage.");
        };
    }

    /** Apply mitigation, then let battle-owned HP enforce its lower bound and report actual loss. */
    Hit applyTo(CombatantState target) {
        long afterDefences = switch (type) {
            case PHYSICAL -> Math.max(0, amount - target.definition().defence());
            case ARTS -> Math.max(0, amount - target.definition().resistance());
            case TRUE -> amount;
        };
        long damage = afterDefences;
        String feedback = "";
        if (type == Type.PHYSICAL && target.isShielding()) {
            damage /= ProvisionalCombatDefinitions.SHIELDING_DAMAGE_DIVISOR;
            feedback = " Shielding reduced physical damage from " + afterDefences + " to " + damage + ".";
        }
        return new Hit(target.takeDamage((int) Math.min(damage, target.hp())), feedback);
    }

    record Hit(int hpLost, String shieldingFeedback) {}
}
