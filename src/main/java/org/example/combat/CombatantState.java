package org.example.combat;

import org.example.content.CombatantDefinition;

import java.util.Objects;
import org.example.content.ProvisionalCombatDefinitions;

/** Battle-owned HP with read-only public access. No public mutation or revival API. */
public final class CombatantState {
    private final String instanceId;
    private final CombatantDefinition definition;
    private final Team team;
    private int hp;
    private int calc;
    public int calc() { return calc; }
    public boolean hasCalcTalent() { return definition.id().equals(ProvisionalCombatDefinitions.SARIA.id()); }
    boolean gainCalc() {
        if (!hasCalcTalent() || calc >= ProvisionalCombatDefinitions.MAXIMUM_CALC) return false;
        calc++;
        return true;
    }

    private int igniteTicks;
    public int igniteTicks() { return igniteTicks; }
    void refreshIgnite() { igniteTicks = ProvisionalCombatDefinitions.IGNITE_DURATION_TICKS; }
    void consumeIgniteTick() { igniteTicks--; }
    // One temporary effect, not a condition slot or a stack counter.
    private boolean shielding;
    public boolean isShielding() { return shielding; }
    void activateShielding() { shielding = true; }
    /** Called only by explicit turn advancement, never by a read accessor. */
    boolean expireShieldingAtTurnStart() {
        boolean expired = shielding;
        shielding = false;
        return expired;
    }
    private int sp = ProvisionalCombatDefinitions.INITIAL_SP;

    /** Creates independent state, clamping supplied HP to [0, maximumHp]. */
    public CombatantState(String instanceId, CombatantDefinition definition, Team team, int hp) {
        if (instanceId == null || instanceId.isBlank()) {
            throw new IllegalArgumentException("Instance ID must be nonblank.");
        }
        this.instanceId = instanceId;
        this.definition = Objects.requireNonNull(definition);
        this.team = Objects.requireNonNull(team);
        this.hp = Math.max(0, Math.min(hp, definition.maximumHp()));
    }

    public String instanceId() { return instanceId; }
    public CombatantDefinition definition() { return definition; }
    public Team team() { return team; }
    public int hp() { return hp; }
    public int sp() { return sp; }
    public int maximumSp() { return ProvisionalCombatDefinitions.MAXIMUM_SP; }
    void paySp(int cost) {
        if (cost < 0 || cost > sp) throw new IllegalArgumentException("Invalid SP cost.");
        sp -= cost;
    }
    void regenerateSp() {
        sp = Math.min(maximumSp(), sp + ProvisionalCombatDefinitions.SP_REGENERATION);
    }

    /** Defeat is derived from HP, so it cannot become inconsistent with health. */
    public boolean isDefeated() { return hp == 0; }

    // Healing never revives and uses remaining capacity to avoid integer overflow.
    int heal(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Healing cannot be negative.");
        if (isDefeated()) return 0;
        int restored = Math.min(amount, definition.maximumHp() - hp);
        hp += restored;
        return restored;
    }

    // Only the combat package can apply damage; returns actual HP lost on overkill.
    int takeDamage(int damage) {
        if (damage < 0) {
            throw new IllegalArgumentException("Damage cannot be negative.");
        }
        int lostHp = Math.min(hp, damage);
        hp -= lostHp;
        if (hp == 0) igniteTicks = 0;
        return lostHp;
    }
}



