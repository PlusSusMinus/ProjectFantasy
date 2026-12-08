package org.example.combat;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.example.combat.ActionId.*;
import static org.example.combat.CombatEvent.Kind.*;
import static org.example.content.ProvisionalCombatDefinitions.*;
import static org.junit.jupiter.api.Assertions.*;

class CalcTest {
    private static final String SARIA_ID = "saria-1";

    @Test void eachEnemyActionGrantsOnceEvenAtZeroDamageAndStopsAtFive() {
        var battle = calcReviewBattle();
        var saria = battle.participants().stream().filter(CombatantState::hasCalcTalent).findFirst().orElseThrow();
        var policy = new EnemyPolicy();
        assertEquals(0, saria.calc());
        for (int round = 1; round <= 3; round++) {
            act(battle, "ifrit-1", SWORD_SWING, "enemy-1");
            act(battle, "astgenne-1", STRIKE, "enemy-2");
            act(battle, SARIA_ID, FIRST_AID, "ifrit-1");
            for (int enemy = 1; enemy <= 2; enemy++) {
                var request = policy.select(battle).orElseThrow();
                assertEquals(new ActionRequest("enemy-" + enemy, BASIC_ATTACK, SARIA_ID), request);
                int before = (round - 1) * 2 + enemy - 1;
                var result = battle.execute(request);
                assertEquals(enemy == 1 ? 3 : 0, result.damage());
                var steps = result.events();
                var action = steps.get(0);
                assertEquals(ACTION, action.kind());
                assertEquals(before, action.after().get(SARIA_ID).calc());
                if (before < 5) {
                    var gain = steps.get(1);
                    assertEquals(1, steps.stream().filter(event -> event.kind() == CALC_GAINED).count());
                    assertEquals(CALC_GAINED, gain.kind());
                    assertEquals(SARIA_ID, gain.unitId());
                    assertEquals(action.after(), gain.before());
                    assertEquals(before + 1, gain.after().get(SARIA_ID).calc());
                    assertEquals(action.after().get(SARIA_ID).hp(), gain.after().get(SARIA_ID).hp());
                } else {
                    assertFalse(kinds(result).contains(CALC_GAINED));
                }
                assertEquals(Math.min(5, before + 1), saria.calc());
            }
        }
        var fresh = new BattleState(battle.participants());
        assertTrue(fresh.participants().stream().allMatch(unit -> unit.calc() == 0));
    }

    @Test void igniteOnSariaHealingAndRejectionCannotGrantCalc() {
        // Enemy Ifrit rolls 8 with seed 2 and applies Ignite with a real Sword Swing.
        var battle = new BattleState(List.of(
                new CombatantState("attacker", IFRIT, Team.ENEMY, 100),
                new CombatantState("defender", SARIA, Team.PARTY, 100)), 2L);
        var saria = battle.participants().get(1);
        var rejected = battle.execute(new ActionRequest("attacker", PYROCLASM, "defender"));
        assertFalse(rejected.accepted());
        assertTrue(rejected.events().isEmpty());
        assertEquals(0, saria.calc());
        var hit = act(battle, "attacker", SWORD_SWING, "defender");
        assertEquals(List.of(ACTION, CALC_GAINED, IGNITE_APPLIED), kinds(hit));
        var heal = act(battle, "defender", FIRST_AID, "defender");
        assertEquals(List.of(ACTION, IGNITE_TICK), kinds(heal));
        var tick = heal.events().get(1);
        assertEquals(4, tick.before().get("defender").hp() - tick.after().get("defender").hp());
        assertEquals(1, tick.before().get("defender").calc());
        assertEquals(1, saria.calc());
    }

    @Test void enemyAttackOnAnotherAllyLeavesSariaAtZero() {
        var battle = newBattle(2L);
        act(battle, "ifrit-1", SWORD_SWING, "enemy-1");
        act(battle, SARIA_ID, FIRST_AID, SARIA_ID);
        var result = act(battle, "enemy-1", BASIC_ATTACK, "ifrit-1");
        assertFalse(kinds(result).contains(CALC_GAINED));
        assertTrue(battle.participants().stream().allMatch(unit -> unit.calc() == 0));
    }

    private static List<CombatEvent.Kind> kinds(ActionResult result) {
        return result.events().stream().map(CombatEvent::kind).toList();
    }

    private static ActionResult act(BattleState battle, String actor, ActionId skill, String target) {
        var result = battle.execute(new ActionRequest(actor, skill, target));
        assertTrue(result.accepted(), result.message());
        return result;
    }
}
