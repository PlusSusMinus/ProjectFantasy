package org.example.content;

import org.example.combat.ActionId;
import org.example.combat.BattleState;
import org.example.combat.CombatantState;
import org.example.combat.Team;

import java.util.List;
import java.util.ArrayList;
import java.util.Set;

/** Temporary prototype balance, not final character stats. Ifrit has two prototype actions. */
public final class ProvisionalCombatDefinitions {
    public static final int SHIELDING_DAMAGE_DIVISOR = 2;
    public static final int HEAVY_STRIKE_POWER_BONUS = 16;
    // Provisional Ignite balance. Strength is the attacking stat before mitigation.
    public static final int IGNITE_PERCENT_PER_STRENGTH = 1;
    public static final int IGNITE_MAX_CHANCE_PERCENT = 50;
    public static final int IGNITE_TICK_DAMAGE = 4;
    public static final int IGNITE_DURATION_TICKS = 5;
    public static final int INITIAL_SP = 1;
    public static final int MAXIMUM_SP = 3;
    public static final int SP_REGENERATION = 1;
    public static final int FIRST_AID_BASE_HEALING = 12;
    public static final int FIRST_AID_BOOSTED_HEALING = 24;
    public static final CombatantDefinition IFRIT = new CombatantDefinition(
            "ifrit", "Ifrit", 100, 30, 5, 30, 40, 5, Set.of(ActionId.SWORD_SWING, ActionId.PYROCLASM));
    public static final CombatantDefinition SARIA = new CombatantDefinition(
            "saria", "Saria", 140, 20, 12, 20, 0, 10, Set.of(ActionId.FIRST_AID, ActionId.SHIELDING));
    public static final CombatantDefinition ASTGENNE = new CombatantDefinition(
            "astgenne", "Astgenne", 110, 32, 6, 25, 0, 5, Set.of(ActionId.STRIKE, ActionId.HEAVY_STRIKE));
    public static final CombatantDefinition PLACEHOLDER_ENEMY = new CombatantDefinition(
            "placeholder_enemy", "Training Enemy", 60, 15, 8, 10, 0, 10, Set.of(ActionId.BASIC_ATTACK));

    private ProvisionalCombatDefinitions() { }

    /** Creates fresh full-health state for the three-unit demonstration. */
    public static BattleState newBattle() {
        return new BattleState(roster(PLACEHOLDER_ENEMY));
    }

    public static BattleState newBattle(long seed) {
        return new BattleState(roster(PLACEHOLDER_ENEMY), seed);
    }

    /** Isolated desktop review. Only enemy maximum HP differs from normal play. */
    public static BattleState igniteReviewBattle() {
        return new BattleState(roster(trainingVariant(PLACEHOLDER_ENEMY.name(), 200)), 2L);
    }

    public static BattleState twoEnemyBattle() {
        return new BattleState(twoEnemyRoster());
    }

    public static BattleState twoEnemyBattle(long seed) {
        return new BattleState(twoEnemyRoster(), seed);
    }

    private static List<CombatantState> twoEnemyRoster() {
        var units = new ArrayList<>(roster(PLACEHOLDER_ENEMY));
        units.add(new CombatantState("astgenne-1", ASTGENNE, Team.PARTY, ASTGENNE.maximumHp()));
        var reinforced = trainingVariant("Reinforced Training Enemy", 120);
        units.add(new CombatantState("enemy-2", reinforced, Team.ENEMY, reinforced.maximumHp()));
        return units;
    }

    // Both dummies use the training enemy content ID for artwork. Battle events use instance IDs.
    private static CombatantDefinition trainingVariant(String name, int maximumHp) {
        var enemy = PLACEHOLDER_ENEMY;
        return new CombatantDefinition(enemy.id(), name, maximumHp, enemy.attack(), enemy.defence(),
                enemy.speed(), enemy.artsAttack(), enemy.resistance(), enemy.actions());
    }

    private static List<CombatantState> roster(CombatantDefinition enemy) {
        return List.of(
                new CombatantState("ifrit-1", IFRIT, Team.PARTY, IFRIT.maximumHp()),
                new CombatantState("saria-1", SARIA, Team.PARTY, SARIA.maximumHp()),
                new CombatantState("enemy-1", enemy, Team.ENEMY, enemy.maximumHp()));
    }
}



