package org.example.combat;

import org.example.content.CombatantDefinition;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.example.combat.ActionId.*;
import static org.example.combat.CombatEvent.Kind.*;
import static org.example.content.ProvisionalCombatDefinitions.*;
import static org.junit.jupiter.api.Assertions.*;

class IgniteTest {
    private static class Rolls extends Random {
        private final int[] values;
        private int count;
        Rolls(int... values) { this.values = values; }
        @Override public int nextInt(int bound) {
            assertEquals(100, bound);
            assertTrue(count < values.length, "unexpected Ignite roll");
            return values[count++];
        }
    }

    private static final String HERO = "alternate-instance";
    private static final String ENEMY = "target";
    private static final CombatantDefinition DURABLE = new CombatantDefinition("durable", "Guard",
            500, 15, 8, 10, 0, 10, Set.of(BASIC_ATTACK, SHIELDING));

    private BattleState battle(CombatantDefinition hero, int heroHp, CombatantDefinition enemy,
                               int enemyHp, Rolls rolls, boolean reserve) {
        var units = new ArrayList<>(List.of(new CombatantState(HERO, hero, Team.PARTY, heroHp),
                new CombatantState(ENEMY, enemy, Team.ENEMY, enemyHp)));
        if (reserve) units.add(new CombatantState("z-reserve", DURABLE, Team.ENEMY, 500));
        return new BattleState(units, Damage::forAttack, rolls);
    }

    private ActionResult act(BattleState battle, String actor, ActionId action, String target) {
        var result = battle.execute(new ActionRequest(actor, action, target));
        assertTrue(result.accepted(), result.message());
        return result;
    }

    private List<CombatEvent.Kind> kinds(ActionResult result) {
        return result.events().stream().map(CombatEvent::kind).toList();
    }

    @Test void strengthBoundariesForBothAttacksAndCap() {
        for (int strength : List.of(30, 40, 70)) {
            int chance = Math.min(50, strength);
            for (int roll : List.of(chance - 1, chance)) {
                var hero = new CombatantDefinition(IFRIT.id(), "Renamed", 100, strength, 5, 30,
                        strength, 0, IFRIT.actions());
                var rolls = new Rolls(roll);
                var battle = battle(hero, 100, DURABLE, 500, rolls, false);
                var action = strength == 40 ? PYROCLASM : SWORD_SWING;
                if (action == PYROCLASM) battle.participants().get(0).regenerateSp();
                act(battle, HERO, action, ENEMY);
                assertEquals(roll < chance ? 5 : 0, battle.participants().get(1).igniteTicks());
                assertEquals(1, rolls.count);
            }
        }
        // Different physical and Arts stats distinguish the source of Pyroclasm's chance.
        var battle = battle(IFRIT, 100, DURABLE, 500, new Rolls(39), false);
        battle.participants().get(0).regenerateSp();
        assertEquals(List.of(ACTION, IGNITE_APPLIED), kinds(act(battle, HERO, PYROCLASM, ENEMY)));
    }

    @Test void rejectionsReadsNonTalentZeroAndLethalHitsConsumeNoRoll() {
        var noRolls = new Rolls();
        var battle = battle(IFRIT, 100, DURABLE, 1, noRolls, false);
        assertFalse(battle.execute(new ActionRequest(HERO, PYROCLASM, ENEMY)).accepted());
        assertFalse(battle.execute(new ActionRequest(HERO, SWORD_SWING, HERO)).accepted());
        battle.activeCombatant(); battle.outcome(); battle.participants().get(1).igniteTicks();
        assertEquals(List.of(ACTION), kinds(act(battle, HERO, SWORD_SWING, ENEMY)));

        var impostor = new CombatantDefinition("other", IFRIT.name(), 100, 30, 5, 30, IFRIT.actions());
        battle = battle(impostor, 100, DURABLE, 500, noRolls, false);
        assertEquals(List.of(ACTION), kinds(act(battle, HERO, SWORD_SWING, ENEMY)));
        var armour = new CombatantDefinition("wall", "Wall", 100, 0, 30, 1, Set.of());
        battle = battle(IFRIT, 100, armour, 100, noRolls, false);
        assertEquals(0, act(battle, HERO, SWORD_SWING, ENEMY).damage());
        assertEquals(0, noRolls.count);
    }

    @Test void astgennePhysicalHitsUseSpAndNeverRollIgnite() {
        var rolls = new Rolls();
        var battle = battle(ASTGENNE, 110, DURABLE, 120, rolls, false);
        var actor = battle.activeCombatant().orElseThrow();
        var before = battle.participants().stream().map(CombatEvent.Values::of).toList();
        var rejected = battle.execute(new ActionRequest(HERO, HEAVY_STRIKE, ENEMY));
        assertFalse(rejected.accepted());
        assertTrue(rejected.message().contains("Insufficient SP"));
        assertEquals(before, battle.participants().stream().map(CombatEvent.Values::of).toList());
        assertEquals(actor, battle.activeCombatant().orElseThrow());
        assertEquals(1, battle.roundNumber());
        assertEquals(BattleOutcome.IN_PROGRESS, battle.outcome());

        assertEquals(96, act(battle, HERO, STRIKE, ENEMY).resultingHp());
        assertEquals(2, actor.sp());
        act(battle, ENEMY, BASIC_ATTACK, HERO);
        assertEquals(56, act(battle, HERO, HEAVY_STRIKE, ENEMY).resultingHp());
        assertEquals(1, actor.sp());
        act(battle, ENEMY, BASIC_ATTACK, HERO);
        assertEquals(24, act(battle, HERO, STRIKE, ENEMY).damage());
        assertEquals(32, actor.definition().attack());
        assertEquals(0, battle.participants().get(1).igniteTicks());
        assertEquals(0, rolls.count);
    }

    @Test void firstTickRefreshFailureAndSpShieldingInvariants() {
        var rolls = new Rolls(29, 30, 0);
        var battle = battle(IFRIT, 100, DURABLE, 500, rolls, false);
        var target = battle.participants().get(1);
        var hit = act(battle, HERO, SWORD_SWING, ENEMY);
        assertEquals(List.of(ACTION, IGNITE_APPLIED), kinds(hit));
        assertEquals(478, target.hp());
        assertEquals(2, battle.participants().get(0).sp());
        var shield = act(battle, ENEMY, SHIELDING, ENEMY);
        assertEquals(List.of(ACTION, IGNITE_TICK), kinds(shield));
        assertTrue(target.isShielding());
        assertEquals(474, target.hp());
        assertEquals(1, target.sp());
        assertEquals(4, target.igniteTicks());
        assertEquals(List.of(ACTION, SHIELDING_EXPIRED), kinds(act(battle, HERO, SWORD_SWING, ENEMY)));
        assertEquals(4, target.igniteTicks());
        assertFalse(target.isShielding());
        battle.passTurnForDevelopment(ENEMY);
        assertEquals(3, target.igniteTicks());
        var refresh = act(battle, HERO, SWORD_SWING, ENEMY);
        assertEquals(List.of(ACTION, IGNITE_REFRESHED), kinds(refresh));
        assertEquals(5, target.igniteTicks());
        assertEquals(3, rolls.count);
        assertEquals(5, hit.events().get(1).after().get(ENEMY).igniteTicks());
        assertThrows(UnsupportedOperationException.class, () -> hit.events().clear());
        assertThrows(UnsupportedOperationException.class, () -> hit.events().get(0).after().clear());
        assertEquals(0, new BattleState(battle.participants()).participants().get(1).igniteTicks());
    }

    @Test void reviewSeedReplaysFiveTicksAndExactExpiry() {
        var first = igniteReviewBattle();
        var replay = igniteReviewBattle();
        int[] expectedHp = {174, 148, 122, 96, 70, 48};
        for (int round = 0; round < expectedHp.length; round++) {
            var swing = new ActionRequest("ifrit-1", SWORD_SWING, "enemy-1");
            assertEquals(first.execute(swing), replay.execute(swing));
            var heal = new ActionRequest("saria-1", FIRST_AID, "ifrit-1");
            assertEquals(first.execute(heal), replay.execute(heal));
            var attack = new ActionRequest("enemy-1", BASIC_ATTACK, "ifrit-1");
            var result = first.execute(attack);
            assertEquals(result, replay.execute(attack));
            var expected = round == 5 ? List.of(ACTION) : round == 4
                    ? List.of(ACTION, IGNITE_TICK, IGNITE_EXPIRED) : List.of(ACTION, IGNITE_TICK);
            assertEquals(expected, kinds(result));
            var enemy = first.participants().get(2);
            assertEquals(expectedHp[round], enemy.hp());
            assertEquals(Math.max(0, 4 - round), enemy.igniteTicks());
        }
    }

    @Test void lethalTickStopsOrAdvancesAccordingToSurvivingTeams() {
        for (boolean reserve : List.of(false, true)) {
            var battle = battle(IFRIT, 100, DURABLE, 25, new Rolls(0), reserve);
            act(battle, HERO, SWORD_SWING, ENEMY);
            var result = act(battle, ENEMY, BASIC_ATTACK, HERO);
            assertEquals(List.of(ACTION, IGNITE_TICK, DEFEAT), kinds(result));
            var tick = result.events().get(1);
            assertEquals(3, tick.before().get(ENEMY).hp());
            assertEquals(0, tick.after().get(ENEMY).hp());
            assertEquals(0, tick.after().get(ENEMY).igniteTicks());
            assertEquals(2, tick.after().get(ENEMY).sp());
            assertEquals(1, battle.roundNumber());
            assertEquals(reserve ? BattleOutcome.IN_PROGRESS : BattleOutcome.VICTORY, battle.outcome());
            assertEquals(reserve ? "z-reserve" : null, battle.activeCombatant().map(CombatantState::instanceId).orElse(null));
        }
    }

    @Test void directLastAllyDefeatStopsBeforeDueTick() {
        var battle = battle(IFRIT, 1, DURABLE, 25, new Rolls(0), false);
        act(battle, HERO, SWORD_SWING, ENEMY);
        var result = act(battle, ENEMY, BASIC_ATTACK, HERO);
        assertEquals(List.of(ACTION), kinds(result));
        assertEquals(3, battle.participants().get(1).hp());
        assertEquals(5, battle.participants().get(1).igniteTicks());
        assertEquals(BattleOutcome.DEFEAT, battle.outcome());
        assertTrue(battle.activeCombatant().isEmpty());
    }
}
