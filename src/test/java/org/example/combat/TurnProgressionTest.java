package org.example.combat;

import org.example.content.CombatantDefinition;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.example.content.ProvisionalCombatDefinitions.*;
import static org.junit.jupiter.api.Assertions.*;

class TurnProgressionTest {
    private CombatantState unit(String id, Team team, int speed, int hp) {
        return new CombatantState(id, new CombatantDefinition(id, id, 100, 30, 0,
                speed, Set.of(ActionId.SWORD_SWING)), team, hp);
    }

    private String active(BattleState battle) {
        return battle.activeCombatant().orElseThrow().instanceId();
    }

    // Includes HP, scheduling and outcome so rejection cannot silently advance a turn.
    private List<Object> snapshot(BattleState battle) {
        return List.of(battle.participants().stream().map(unit -> List.of(unit.hp(), unit.sp(), unit.isShielding())).toList(),
                battle.roundNumber(), battle.activeCombatant().map(CombatantState::instanceId), battle.outcome());
    }

    @Test
    void descendingSpeedOrderAndNewRoundAreIndependentOfRosterInsertionOrder() {
        BattleState battle = new BattleState(List.of(
                unit("slow", Team.ENEMY, 0, 100),
                unit("fast", Team.PARTY, Integer.MAX_VALUE, 100),
                unit("middle", Team.PARTY, 20, 100)));
        for (int round = 1; round <= 2; round++) {
            for (String expected : List.of("fast", "middle", "slow")) {
                assertEquals(round, battle.roundNumber());
                assertEquals(expected, active(battle));
                assertTrue(battle.passTurnForDevelopment(expected).accepted());
            }
        }
        assertEquals(3, battle.roundNumber());
        assertEquals("fast", active(battle));
    }

    @Test
    void equalSpeedTiesUseAscendingInstanceIdsRegardlessOfInputOrder() {
        CombatantState a = unit("a", Team.PARTY, 10, 100);
        CombatantState b = unit("b", Team.ENEMY, 10, 100);
        CombatantState c = unit("c", Team.PARTY, 10, 100);
        for (List<CombatantState> roster : List.of(List.of(c, b, a), List.of(b, a, c))) {
            BattleState battle = new BattleState(roster);
            for (String expected : List.of("a", "b", "c")) {
                assertEquals(expected, active(battle));
                assertTrue(battle.passTurnForDevelopment(expected).accepted());
            }
            assertEquals("a", active(battle));
            assertEquals(2, battle.roundNumber());
        }
    }

    @Test
    void outOfTurnActionWithOtherwiseLegalActorAndTargetDoesNotMutate() {
        BattleState battle = new BattleState(List.of(
                unit("fast", Team.PARTY, 20, 100), unit("slow", Team.ENEMY, 10, 100)));
        List<Object> before = snapshot(battle);
        ActionResult result = battle.execute(new ActionRequest("slow", ActionId.SWORD_SWING, "fast"));
        assertFalse(result.accepted());
        assertTrue(result.message().contains("active"));
        assertEquals(before, snapshot(battle));
    }

    @Test
    void successfulActionAdvancesAndInvalidActionPreservesTurn() {
        BattleState battle = newBattle(0L);
        List<Object> before = snapshot(battle);
        assertFalse(battle.execute(new ActionRequest("ifrit-1", ActionId.SWORD_SWING, "saria-1")).accepted());
        assertEquals(before, snapshot(battle));
        assertTrue(battle.execute(new ActionRequest("ifrit-1", ActionId.SWORD_SWING, "enemy-1")).accepted());
        assertEquals("saria-1", active(battle));
        assertEquals(1, battle.roundNumber());
    }

    @Test
    void zeroDamageStillEndsTurn() {
        CombatantDefinition defender = new CombatantDefinition("armour", "Armour", 100, 0, 100, 0, Set.of());
        BattleState battle = new BattleState(List.of(unit("actor", Team.PARTY, 1, 100),
                new CombatantState("target", defender, Team.ENEMY, 100)));
        ActionResult result = battle.execute(new ActionRequest("actor", ActionId.SWORD_SWING, "target"));
        assertTrue(result.accepted());
        assertEquals(0, result.damage());
        assertEquals("target", active(battle));
    }

    @Test
    void developmentPassValidatesMembershipLifeAndOwnershipAndNeverChangesHp() {
        BattleState battle = new BattleState(List.of(
                unit("active", Team.PARTY, 30, 100), unit("other", Team.ENEMY, 20, 100),
                unit("dead", Team.PARTY, 40, 0)));
        for (String invalid : new String[]{null, "missing", "other", "dead"}) {
            List<Object> before = snapshot(battle);
            ActionResult result = battle.passTurnForDevelopment(invalid);
            assertFalse(result.accepted());
            assertFalse(result.message().isBlank());
            assertEquals(before, snapshot(battle));
        }
        ActionResult pass = battle.passTurnForDevelopment("active");
        assertTrue(pass.accepted());
        assertEquals(0, pass.damage());
        assertFalse(pass.targetDefeated());
        assertEquals(List.of(100, 100, 0), battle.participants().stream().map(CombatantState::hp).toList());
        assertEquals("other", active(battle));
    }

    @Test
    void killedScheduledUnitIsSkippedAndExcludedFromSubsequentRounds() {
        BattleState battle = new BattleState(List.of(
                unit("attacker", Team.PARTY, 30, 100), unit("victim", Team.ENEMY, 20, 10),
                unit("survivor", Team.ENEMY, 10, 100)));
        assertTrue(battle.execute(new ActionRequest("attacker", ActionId.SWORD_SWING, "victim")).accepted());
        assertEquals("survivor", active(battle));
        assertEquals(1, battle.roundNumber());
        assertTrue(battle.passTurnForDevelopment("survivor").accepted());
        assertEquals(2, battle.roundNumber());
        assertEquals("attacker", active(battle));
        List<Object> before = snapshot(battle);
        assertFalse(battle.execute(new ActionRequest("attacker", ActionId.SWORD_SWING, "victim")).accepted());
        assertEquals(before, snapshot(battle));
        assertTrue(battle.passTurnForDevelopment("attacker").accepted());
        assertEquals("survivor", active(battle));
    }

    @Test
    void skippingDefeatedLastUnitStartsNextRound() {
        BattleState battle = new BattleState(List.of(
                unit("enemy", Team.ENEMY, 30, 100), unit("actor", Team.PARTY, 20, 100),
                unit("victim", Team.ENEMY, 10, 10)));
        assertTrue(battle.passTurnForDevelopment("enemy").accepted());
        assertTrue(battle.execute(new ActionRequest("actor", ActionId.SWORD_SWING, "victim")).accepted());
        assertEquals(2, battle.roundNumber());
        assertEquals("enemy", active(battle));
    }

    @Test
    void lethalActionStopsSchedulingForEitherOutcomeAndRejectsFurtherOperations() {
        // Give each side the same lethal attack to test both outcomes independently of encounter balance.
        for (Team attackingTeam : Team.values()) {
            Team targetTeam = attackingTeam == Team.PARTY ? Team.ENEMY : Team.PARTY;
            BattleState battle = new BattleState(List.of(
                    unit("actor", attackingTeam, 20, 100), unit("target", targetTeam, 10, 10)));
            assertTrue(battle.execute(new ActionRequest("actor", ActionId.SWORD_SWING, "target")).accepted());
            assertEquals(attackingTeam == Team.PARTY ? BattleOutcome.VICTORY : BattleOutcome.DEFEAT, battle.outcome());
            assertEquals(1, battle.roundNumber());
            assertStopped(battle);
        }
    }

    @Test
    void initiallyCompletedBattlesNeverStartARound() {
        BattleState victory = new BattleState(List.of(unit("party", Team.PARTY, 10, 100)));
        BattleState defeat = new BattleState(List.of(unit("enemy", Team.ENEMY, 10, 100)));
        BattleState bothDead = new BattleState(List.of(unit("party", Team.PARTY, 10, 0),
                unit("enemy", Team.ENEMY, 10, 0)));
        assertEquals(BattleOutcome.VICTORY, victory.outcome());
        assertEquals(BattleOutcome.DEFEAT, defeat.outcome());
        assertEquals(BattleOutcome.DEFEAT, bothDead.outcome());
        for (BattleState battle : List.of(victory, defeat, bothDead, new BattleState(List.of()))) {
            assertEquals(0, battle.roundNumber());
            assertStopped(battle);
        }
    }

    @Test
    void negativeSpeedIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> unit("bad", Team.PARTY, -1, 100));
    }

    private void assertStopped(BattleState battle) {
        assertTrue(battle.activeCombatant().isEmpty());
        List<Object> before = snapshot(battle);
        for (CombatantState unit : battle.participants()) {
            assertFalse(battle.execute(new ActionRequest(unit.instanceId(), ActionId.SWORD_SWING, "target")).accepted());
            assertFalse(battle.passTurnForDevelopment(unit.instanceId()).accepted());
        }
        assertFalse(battle.passTurnForDevelopment(null).accepted());
        assertFalse(battle.execute(null).accepted());
        assertEquals(before, snapshot(battle));
    }
}


