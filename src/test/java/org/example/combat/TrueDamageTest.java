package org.example.combat;

import org.example.content.CombatantDefinition;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.example.content.ProvisionalCombatDefinitions.PLACEHOLDER_ENEMY;
import static org.junit.jupiter.api.Assertions.*;

class TrueDamageTest {
    private static final ActionRequest CAST = new ActionRequest("caster", ActionId.PYROCLASM, "guard");

    // Only this encounter supplies a fixed true hit for its caster. A second opponent
    // can make a normal physical attack before the protected unit's turn comes around.
    private BattleState shieldedEncounter(int amount, int defence, int resistance, int hp) {
        var guard = new CombatantDefinition("guard", "Guard", Integer.MAX_VALUE, 0, defence,
                30, 0, resistance, Set.of(ActionId.SHIELDING));
        var caster = new CombatantDefinition("caster", "Caster", 100, 150, 0,
                20, 250, 0, Set.of(ActionId.PYROCLASM));
        var battle = new BattleState(List.of(
                new CombatantState("guard", guard, Team.PARTY, hp),
                new CombatantState("caster", caster, Team.ENEMY, 100),
                new CombatantState("soldier", PLACEHOLDER_ENEMY, Team.ENEMY, 60)),
                (action, attacker) -> action == ActionId.PYROCLASM
                        ? new Damage(Damage.Type.TRUE, amount) : Damage.forAttack(action, attacker));
        assertTrue(battle.execute(new ActionRequest("guard", ActionId.SHIELDING, "guard")).accepted());
        battle.activeCombatant().orElseThrow().regenerateSp(); // Controlled starting balance of 2.
        return battle;
    }

    @Test void sourceAmountBypassesBothDefencesAndShielding() {
        for (int[] defences : List.of(new int[]{0, 0}, new int[]{12, 10},
                new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE})) {
            BattleState battle = shieldedEncounter(7, defences[0], defences[1], 50);
            ActionResult result = battle.execute(CAST);
            assertTrue(result.accepted());
            assertEquals(7, result.damage());
            assertEquals(43, result.resultingHp());
            CombatantState guard = battle.participants().get(0);
            assertEquals(43, guard.hp());
            assertTrue(guard.isShielding());
            assertEquals(1, battle.participants().get(1).sp());
            assertEquals("soldier", battle.activeCombatant().orElseThrow().instanceId());
            ActionResult physical = battle.execute(new ActionRequest("soldier", ActionId.BASIC_ATTACK, "guard"));
            assertTrue(physical.accepted());
            assertEquals(Math.max(0, 15 - defences[0]) / 2, physical.damage());
            assertFalse(guard.isShielding()); // The guard's next turn has now begun.
        }
    }

    @Test void zeroIsAnAcceptedHitAndEndsTheTurn() {
        BattleState battle = shieldedEncounter(0, 12, 10, 50);
        ActionResult result = battle.execute(CAST);
        assertTrue(result.accepted());
        assertEquals(0, result.damage());
        assertEquals(50, battle.participants().get(0).hp());
        assertTrue(battle.participants().get(0).isShielding());
        assertEquals("soldier", battle.activeCombatant().orElseThrow().instanceId());
        assertEquals(1, battle.participants().get(1).sp());
    }

    @Test void negativeSourceAmountRejectsBeforePaymentOrTurnAdvancement() {
        BattleState battle = shieldedEncounter(-1, 12, 10, 50);
        var before = snapshot(battle);
        ActionResult result = battle.execute(CAST);
        assertFalse(result.accepted());
        assertTrue(result.message().contains("negative"));
        assertEquals(before, snapshot(battle));
    }

    private List<?> snapshot(BattleState battle) {
        return List.of(battle.participants().stream().map(u -> List.of(u.hp(), u.sp(), u.isShielding())).toList(),
                battle.roundNumber(), battle.activeCombatant().map(CombatantState::instanceId), battle.outcome());
    }

    @Test void maximumHitReportsActualLossAndStopsBattleOnDefeat() {
        for (int hp : List.of(3, Integer.MAX_VALUE)) {
            BattleState battle = shieldedEncounter(Integer.MAX_VALUE, 12, 10, hp);
            ActionResult result = battle.execute(CAST);
            assertTrue(result.accepted());
            assertEquals(hp, result.damage());
            assertEquals(0, result.resultingHp());
            assertTrue(result.targetDefeated());
            assertTrue(battle.participants().get(0).isDefeated());
            assertEquals(BattleOutcome.DEFEAT, battle.outcome());
            assertTrue(battle.activeCombatant().isEmpty());
            assertEquals(1, battle.participants().get(1).sp());
        }
    }
}
