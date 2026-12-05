package org.example.presentation.battle;

import org.example.combat.*;
import org.example.content.CombatantDefinition;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Set;

import static org.example.content.ProvisionalCombatDefinitions.*;
import static org.junit.jupiter.api.Assertions.*;

class BattleControllerTest {
    private final ArrayDeque<Runnable> queue = new ArrayDeque<>();
    private final BattleState first = newBattle(0L);
    private final BattleController session = new BattleController(() -> first, queue::add, c -> {});

    @Test void selectionUsesOwnershipTargetingAndAffordabilityAndCancelIsPure() {
        session.restart(0);
        var before = state();
        session.choose(session.revision(), ActionId.PYROCLASM);
        assertNull(session.action());
        session.choose(session.revision(), ActionId.SWORD_SWING);
        assertFalse(session.legalTarget(session.active()));
        assertTrue(session.legalTarget(session.units().get(2)));
        session.selectTarget(session.revision(), "saria-1");
        assertNull(session.target());
        session.selectTarget(session.revision(), "enemy-1");
        long pending = session.revision();
        session.cancel(pending);
        session.confirm(pending);
        assertNull(session.action());
        assertNull(session.target());
        assertEquals(before, state());
    }

    @Test void duplicateSubmitAndEnemyCallbacksCannotActAgainEvenOnSameActorsNextTurn() {
        session.restart(0);
        long staleConfirm = act(ActionId.SWORD_SWING, "enemy-1");
        session.confirm(staleConfirm);
        assertEquals(38, session.units().get(2).hp());
        act(ActionId.SHIELDING, "saria-1");
        assertFalse(session.playerTurn());
        assertTrue(session.units().get(1).isShielding());
        session.choose(session.revision(), ActionId.BASIC_ATTACK);
        assertNull(session.action());
        Runnable enemy = queue.remove();
        enemy.run();
        var nextRound = state();
        enemy.run();
        session.confirm(staleConfirm);
        assertEquals(nextRound, state());
        assertEquals(2, session.round());
        assertEquals(90, session.active().hp());
        act(ActionId.PYROCLASM, "enemy-1");
        assertFalse(session.active().isShielding());
        assertTrue(session.messages().get(3).contains("expired"));
    }

    @Test void authoritativeRejectionIsDisplayedAndLeavesBattleIntact() {
        session.restart(0);
        session.choose(session.revision(), ActionId.SWORD_SWING);
        session.selectTarget(session.revision(), "enemy-1");
        // Simulate invalidation between the menu preview and domain execution.
        first.passTurnForDevelopment("ifrit-1");
        var before = state();
        session.confirm(session.revision());
        assertTrue(session.messages().get(0).contains("active combatant"));
        assertEquals(before, state());
        assertNull(session.target());
    }

    @Test void previousEnemyCallbackCannotAffectFreshBattleOrClosedSession() {
        var controller = new BattleController(() -> enemyFirst(true), queue::add, c -> {});
        controller.restart(0);
        Runnable old = queue.remove();
        controller.restart(controller.revision());
        old.run();
        assertTrue(controller.messages().isEmpty());
        assertEquals(1, controller.units().get(0).hp());
        Runnable fresh = queue.remove();
        fresh.run();
        assertEquals(BattleOutcome.DEFEAT, controller.outcome());
        assertNull(controller.active());
        controller.restart(controller.revision());
        controller.close();
        queue.remove().run();
        assertTrue(controller.messages().isEmpty());
        assertEquals(BattleOutcome.IN_PROGRESS, controller.outcome());
        assertEquals(1, controller.units().get(0).hp());
    }

    @Test void missingEnemyActionStopsWithDiagnostic() {
        var controller = new BattleController(() -> enemyFirst(false), queue::add, c -> {});
        controller.restart(0);
        queue.remove().run();
        assertTrue(queue.isEmpty());
        assertFalse(controller.playerTurn());
        assertTrue(controller.messages().get(0).contains("no selectable action"));
    }

    private BattleState enemyFirst(boolean armed) {
        var enemy = new CombatantDefinition("enemy", "Enemy", 60, 15, 8, 40,
                armed ? Set.of(ActionId.BASIC_ATTACK) : Set.of());
        return new BattleState(List.of(new CombatantState("party", IFRIT, Team.PARTY, 1),
                new CombatantState("enemy", enemy, Team.ENEMY, 60)));
    }

    private long act(ActionId action, String target) {
        session.choose(session.revision(), action);
        session.selectTarget(session.revision(), target);
        long ticket = session.revision();
        session.confirm(ticket);
        return ticket;
    }

    private List<?> state() {
        return List.of(session.units().stream().map(u -> List.of(u.hp(), u.sp(), u.isShielding())).toList(),
                session.active().instanceId(), session.round(), session.outcome());
    }
}
