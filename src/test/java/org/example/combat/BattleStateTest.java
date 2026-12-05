package org.example.combat;

import org.example.content.CombatantDefinition;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.example.content.ProvisionalCombatDefinitions.*;

class BattleStateTest {
    private ActionRequest swing(String actor, String target) {
        return new ActionRequest(actor, ActionId.SWORD_SWING, target);
    }

    private List<Integer> health(BattleState battle) {
        return battle.participants().stream().map(CombatantState::hp).toList();
    }

    @Test
    void swordSwingChangesOnlyTargetAndReportsActualDamage() {
        BattleState battle = newBattle(0L);
        ActionResult result = battle.execute(swing("ifrit-1", "enemy-1"));
        assertTrue(result.accepted());
        assertEquals(22, result.damage());
        assertFalse(result.targetDefeated());
        assertEquals(List.of(100, 140, 38), health(battle));
        assertTrue(result.message().contains("Sword Swing"));
        assertEquals(60, PLACEHOLDER_ENEMY.maximumHp());
    }

    @Test
    void overkillClampsToZeroAndDefeatedTargetCannotBeAttackedAgain() {
        BattleState battle = newBattle(0L);
        assertTrue(battle.execute(swing("ifrit-1", "enemy-1")).accepted());
        assertTrue(battle.passTurnForDevelopment("saria-1").accepted());
        assertTrue(battle.passTurnForDevelopment("enemy-1").accepted());
        assertTrue(battle.execute(swing("ifrit-1", "enemy-1")).accepted());
        assertTrue(battle.passTurnForDevelopment("saria-1").accepted());
        assertTrue(battle.passTurnForDevelopment("enemy-1").accepted());
        ActionResult lethal = battle.execute(swing("ifrit-1", "enemy-1"));
        assertEquals(16, lethal.damage());
        assertTrue(lethal.targetDefeated());
        assertTrue(battle.participants().get(2).isDefeated());
        assertTrue(lethal.message().contains("defeated"));
        assertRejectedUnchanged(battle, swing("ifrit-1", "enemy-1"));
        assertEquals(List.of(100, 140, 0), health(battle));
    }

    @Test
    void invalidRequestsLeaveEveryParticipantUnchanged() {
        BattleState battle = newBattle(0L);
        assertRejectedUnchanged(battle, null);
        assertRejectedUnchanged(battle, swing(null, "enemy-1"));
        assertRejectedUnchanged(battle, swing("missing", "enemy-1"));
        assertRejectedUnchanged(battle, swing("ifrit-1", null));
        assertRejectedUnchanged(battle, swing("ifrit-1", "missing"));
        assertRejectedUnchanged(battle, swing("ifrit-1", "ifrit-1"));
        assertRejectedUnchanged(battle, swing("ifrit-1", "saria-1"));
        assertRejectedUnchanged(battle, swing("saria-1", "enemy-1"));
        assertRejectedUnchanged(battle, swing("enemy-1", "ifrit-1"));
        assertRejectedUnchanged(battle, new ActionRequest("ifrit-1", null, "enemy-1"));
        assertTrue(battle.passTurnForDevelopment("ifrit-1").accepted());
        assertRejectedUnchanged(battle, swing("saria-1", "enemy-1"));
        assertTrue(battle.passTurnForDevelopment("saria-1").accepted());
        assertRejectedUnchanged(battle, swing("enemy-1", "ifrit-1"));
    }

    @Test
    void defeatedActorCannotAct() {
        BattleState battle = new BattleState(List.of(
                new CombatantState("ifrit", IFRIT, Team.PARTY, 0),
                new CombatantState("saria", SARIA, Team.PARTY, 140),
                new CombatantState("enemy", PLACEHOLDER_ENEMY, Team.ENEMY, 60)));
        assertRejectedUnchanged(battle, swing("ifrit", "enemy"));
    }

    @Test
    void defenceAtOrAboveAttackDoesNotHealOrDamageTarget() {
        for (int defence : List.of(30, 50, Integer.MAX_VALUE)) {
            CombatantDefinition armoured = new CombatantDefinition("armoured", "Armoured", 60,
                    0, defence, 0, Set.of());
            BattleState battle = new BattleState(List.of(
                    new CombatantState("ifrit", IFRIT, Team.PARTY, 100),
                    new CombatantState("enemy", armoured, Team.ENEMY, 40)));
            ActionResult result = battle.execute(swing("ifrit", "enemy"));
            assertTrue(result.accepted());
            assertEquals(0, result.damage());
            assertEquals(List.of(100, 40), health(battle));
        }
    }

    @Test
    void hpInitializationClampsBothBounds() {
        assertEquals(100, new CombatantState("a", IFRIT, Team.PARTY, Integer.MAX_VALUE).hp());
        assertTrue(new CombatantState("b", IFRIT, Team.PARTY, Integer.MIN_VALUE).isDefeated());
        assertEquals(47, new CombatantState("c", IFRIT, Team.PARTY, 47).hp());
    }

    @Test
    void battlesCopyStateEvenWhenConstructedFromSameParticipants() {
        BattleState first = newBattle(0L);
        BattleState second = new BattleState(first.participants());
        first.execute(swing("ifrit-1", "enemy-1"));
        assertEquals(List.of(100, 140, 60), health(second));
        assertEquals(List.of(100, 140, 60), health(newBattle(0L)));
        assertThrows(UnsupportedOperationException.class, () -> first.participants().clear());
    }

    @Test
    void definitionsDefensivelyCopyActionsAndValidateStats() {
        Set<ActionId> actions = new HashSet<>(Set.of(ActionId.SWORD_SWING));
        CombatantDefinition definition = new CombatantDefinition("test", "Test", 1, 0, 0, 0, actions);
        actions.clear();
        assertEquals(Set.of(ActionId.SWORD_SWING), definition.actions());
        assertThrows(UnsupportedOperationException.class, () -> definition.actions().clear());
        assertThrows(IllegalArgumentException.class,
                () -> new CombatantDefinition("test", "Test", 0, 0, 0, 0, Set.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new CombatantDefinition("test", "Test", 1, -1, 0, 0, Set.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new CombatantDefinition("test", "Test", 1, 0, -1, 0, Set.of()));
    }

    @Test
    void duplicateInstanceIdsCannotSilentlyReplaceParticipants() {
        CombatantState unit = new CombatantState("same", IFRIT, Team.PARTY, 100);
        assertThrows(IllegalArgumentException.class, () -> new BattleState(List.of(unit, unit)));
    }

    private void assertRejectedUnchanged(BattleState battle, ActionRequest request) {
        List<Integer> before = health(battle);
        int round = battle.roundNumber();
        var active = battle.activeCombatant().map(CombatantState::instanceId);
        var sp = battle.participants().stream().map(CombatantState::sp).toList();
        var outcome = battle.outcome();
        ActionResult result = battle.execute(request);
        assertFalse(result.accepted());
        assertEquals(0, result.damage());
        assertFalse(result.message().isBlank());
        assertEquals(before, health(battle));
        assertEquals(round, battle.roundNumber());
        assertEquals(active, battle.activeCombatant().map(CombatantState::instanceId));
        assertEquals(sp, battle.participants().stream().map(CombatantState::sp).toList());
        assertEquals(outcome, battle.outcome());
    }
}


