package org.example.gdxcombat;

import org.example.combat.*;
import org.example.presentation.battle.BattleController;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.List;

import static org.example.content.ProvisionalCombatDefinitions.*;
import static org.junit.jupiter.api.Assertions.*;

class PlaybackSessionTest {
    private final ArrayDeque<Runnable> queued = new ArrayDeque<>();
    private final Playback clock = new Playback();
    private BattleController session = BattleController.paced(
            () -> newBattle(0L), queued::add);

    private long submit(ActionId action, String id) {
        session.choose(session.revision(), action);
        session.selectTarget(session.revision(), id);
        long ticket = session.revision();
        session.confirm(ticket);
        return ticket;
    }

    private void finish() {
        clock.advance(session, 0);
        clock.advance(session, 1);
    }

    @Test void dropConsumesOneRevisionAndOldReleaseCannotActAfterRestart() {
        session.restart(session.revision());
        var swing = new ActionRequest("ifrit-1", ActionId.SWORD_SWING, "enemy-1");
        long oldPress = session.revision();
        session.restart(oldPress);
        session.submit(oldPress, swing);
        assertNull(session.feedback());
        assertTrue(session.messages().isEmpty());
        long freshPress = session.revision();
        session.submit(freshPress, swing);
        session.submit(freshPress, swing);
        assertEquals(swing, session.feedback().request());
        assertEquals(38, session.units().get(2).hp());
        assertEquals(2, session.units().get(0).sp());
        assertEquals(1, session.messages().size());
        finish();
        session.submit(freshPress, swing);
        assertNull(session.feedback());
        assertEquals("saria-1", session.active().instanceId());
    }

    @Test void acceptedHitIsPresentedOnceAndHpInterpolatesWithoutMutatingBattle() {
        session.restart(0);
        long input = submit(ActionId.SWORD_SWING, "enemy-1");
        session.confirm(input);
        session.choose(session.revision(), ActionId.FIRST_AID);
        assertNull(session.action());
        assertFalse(session.playerTurn());
        assertEquals(1, session.messages().size());
        clock.advance(session, 2); // first frame always shows starting HP
        assertEquals(60, clock.displayedHp("enemy-1", 38, session.feedback()));
        clock.advance(session, 0.45f);
        assertEquals(38, clock.displayedHp("enemy-1", 38, session.feedback()));
        float shown = clock.trailingHp("enemy-1", 38, session.feedback());
        assertTrue(shown > 38 && shown < 60);
        assertEquals(38, session.units().get(2).hp());
        finish();
        assertTrue(session.playerTurn());
        assertEquals(38, clock.displayedHp("enemy-1", 38, session.feedback()));
    }

    @Test void enemyRunsOnlyAfterPlayerFeedbackAndHasItsOwnInputLock() {
        session.restart(0);
        submit(ActionId.SWORD_SWING, "enemy-1");
        finish();
        submit(ActionId.SHIELDING, "saria-1");
        assertTrue(queued.isEmpty());
        finish();
        Runnable enemy = queued.remove();
        enemy.run();
        enemy.run();
        assertEquals(ActionId.BASIC_ATTACK, session.feedback().request().action());
        assertFalse(session.playerTurn());
        assertEquals(90, session.units().get(0).hp());
        finish();
        assertTrue(queued.isEmpty());
        assertTrue(session.playerTurn());
        assertEquals(2, session.round());
    }

    @Test void terminalHitKeepsFeedbackUntilCompletionAndNeverSchedulesAnEnemy() {
        session = BattleController.paced(() -> new BattleState(List.of(
                new CombatantState("i", IFRIT, Team.PARTY, 100),
                new CombatantState("e", PLACEHOLDER_ENEMY, Team.ENEMY, 4))), queued::add);
        session.restart(0);
        submit(ActionId.SWORD_SWING, "e");
        assertEquals(BattleOutcome.VICTORY, session.outcome());
        assertEquals(4, session.feedback().result().damage());
        assertEquals(1, session.feedback().round());
        assertFalse(session.playerTurn());
        finish();
        assertNull(session.feedback());
        assertNull(session.active());
        assertTrue(queued.isEmpty());
    }

    @Test void restartDuringPresentationDiscardsOldClockSelectionLogAndHp() {
        session.restart(0);
        submit(ActionId.SWORD_SWING, "enemy-1");
        long old = session.revision();
        clock.advance(session, 0);
        clock.advance(session, 0.65f);
        session.restart(old);
        assertTrue(session.messages().isEmpty());
        assertNull(session.feedback());
        assertNull(session.action());
        assertNull(session.target());
        assertEquals(60, session.units().get(2).hp());
        submit(ActionId.SWORD_SWING, "enemy-1");
        session.finishPresentation(old);
        clock.advance(session, 0.2f);
        assertEquals(0, clock.progress());
        assertNotNull(session.feedback());
    }

    @Test void rejectedRequestLogsReasonWithoutStartingPlayback() {
        var battle = newBattle(0L);
        session = BattleController.paced(() -> battle, queued::add);
        session.restart(0);
        session.choose(session.revision(), ActionId.SWORD_SWING);
        session.selectTarget(session.revision(), "enemy-1");
        battle.passTurnForDevelopment("ifrit-1"); // invalidate the prepared request
        session.confirm(session.revision());
        assertNull(session.feedback());
        assertNull(session.target());
        assertEquals(60, session.units().get(2).hp());
        assertEquals(1, session.units().get(0).sp());
        assertEquals("saria-1", session.active().instanceId());
        assertTrue(session.messages().get(0).contains("active combatant"));
        assertTrue(queued.isEmpty());
    }

    private long startIgnitedEnemyAttack() {
        session.restart(0);
        long confirm = submit(ActionId.SWORD_SWING, "enemy-1");
        session.confirm(confirm);
        assertEquals(CombatEvent.Kind.ACTION, session.feedback().event().kind());
        assertEquals(0, session.feedback().event().after().get("enemy-1").igniteTicks());
        assertTrue(session.messages().stream().noneMatch(m -> m.contains("Ignite")));
        finish();
        assertEquals(CombatEvent.Kind.IGNITE_APPLIED, session.feedback().event().kind());
        assertEquals(5, session.feedback().event().after().get("enemy-1").igniteTicks());
        session.confirm(confirm);
        assertFalse(session.playerTurn());
        finish();
        submit(ActionId.FIRST_AID, "ifrit-1");
        finish();
        Runnable enemy = queued.remove();
        enemy.run();
        enemy.run();
        return confirm;
    }

    @Test void enemyAttackThenTickShowsOnlyCurrentHpAndRestartInvalidatesTick() {
        session = BattleController.paced(() -> newBattle(2L), queued::add);
        long confirm = startIgnitedEnemyAttack();
        var attack = session.feedback();
        clock.advance(session, 0);
        assertEquals(100, clock.displayedHp("ifrit-1", 90, attack));
        assertEquals(38, clock.displayedHp("enemy-1", 34, attack));
        clock.advance(session, 0.45f);
        assertEquals(90, clock.displayedHp("ifrit-1", 90, attack));
        float allyHp = clock.trailingHp("ifrit-1", 90, attack);
        assertTrue(allyHp > 90 && allyHp < 100);
        assertEquals(38, clock.displayedHp("enemy-1", 34, attack));
        assertEquals(38, clock.trailingHp("enemy-1", 34, attack));
        assertEquals(5, attack.event().after().get("enemy-1").igniteTicks());
        assertTrue(session.messages().stream().noneMatch(m -> m.contains("lost 4 HP")));
        finish();
        long tickTicket = session.revision();
        var tick = session.feedback();
        assertEquals(CombatEvent.Kind.IGNITE_TICK, tick.event().kind());
        assertEquals(90, clock.displayedHp("ifrit-1", 90, tick));
        assertEquals(38, clock.displayedHp("enemy-1", 34, tick));
        clock.advance(session, 0.45f);
        assertEquals(34, clock.displayedHp("enemy-1", 34, tick));
        float enemyHp = clock.trailingHp("enemy-1", 34, tick);
        assertTrue(enemyHp < 38 && enemyHp > 34);
        assertFalse(session.playerTurn());
        assertTrue(queued.isEmpty());
        session.confirm(confirm);
        session.restart(tickTicket);
        session.finishPresentation(tickTicket);
        assertNull(session.feedback());
        assertTrue(session.messages().isEmpty());
        assertEquals(60, session.units().get(2).hp());
        assertEquals(0, session.units().get(2).igniteTicks());
        assertEquals(1, session.round());
        assertTrue(session.playerTurn());
        submit(ActionId.SWORD_SWING, "enemy-1");
        finish();
        assertEquals(CombatEvent.Kind.IGNITE_APPLIED, session.feedback().event().kind());
    }

    @Test void lethalTickFinishesBeforeDefeatAndOutcome() {
        session = BattleController.paced(() -> new BattleState(List.of(
                new CombatantState("ifrit-1", IFRIT, Team.PARTY, 100),
                new CombatantState("saria-1", SARIA, Team.PARTY, 140),
                new CombatantState("enemy-1", PLACEHOLDER_ENEMY, Team.ENEMY, 25)), 2L), queued::add);
        startIgnitedEnemyAttack();
        assertEquals(3, clock.displayedHp("enemy-1", 0, session.feedback()));
        assertEquals(BattleOutcome.VICTORY, session.outcome());
        finish();
        assertEquals(CombatEvent.Kind.IGNITE_TICK, session.feedback().event().kind());
        assertFalse(session.messages().stream().anyMatch(m -> m.contains("defeated")));
        finish();
        assertEquals(CombatEvent.Kind.DEFEAT, session.feedback().event().kind());
        assertEquals(0, clock.displayedHp("enemy-1", 0, session.feedback()));
        finish();
        assertNull(session.feedback());
        assertNull(session.active());
        assertTrue(queued.isEmpty());
        assertEquals(1, session.round());
    }

    @Test void reviewShowsSeparateExpirationAfterFifthTick() {
        session = BattleController.paced(org.example.content.ProvisionalCombatDefinitions::igniteReviewBattle, queued::add);
        startIgnitedEnemyAttack();
        for (int i = 1; i <= 5; i++) {
            if (i > 1) {
                submit(ActionId.SWORD_SWING, "enemy-1");
                finish();
                submit(ActionId.FIRST_AID, "ifrit-1");
                finish();
                queued.remove().run();
            }
            finish();
            assertEquals(CombatEvent.Kind.IGNITE_TICK, session.feedback().event().kind());
            assertFalse(session.messages().stream().anyMatch(m -> m.contains("Ignite expired")));
            finish();
        }
        assertEquals(CombatEvent.Kind.IGNITE_EXPIRED, session.feedback().event().kind());
        assertEquals(1, session.feedback().event().before().get("enemy-1").igniteTicks());
        assertEquals(0, session.feedback().event().after().get("enemy-1").igniteTicks());
        assertFalse(session.playerTurn());
        finish();
        assertEquals(70, session.units().get(2).hp());
        assertTrue(session.playerTurn());
    }

    @Test void defaultEncounterPlaysAllFiveActionsThroughVictoryAndFreshRestart() {
        session.restart(0);
        submit(ActionId.SWORD_SWING, "enemy-1");
        finish();
        submit(ActionId.SHIELDING, "saria-1");
        finish();
        queued.remove().run();
        finish();
        submit(ActionId.PYROCLASM, "enemy-1");
        finish();
        assertEquals(CombatEvent.Kind.SHIELDING_EXPIRED, session.feedback().event().kind());
        finish();
        assertFalse(session.active().isShielding());
        submit(ActionId.FIRST_AID, "ifrit-1");
        clock.advance(session, 0);
        assertEquals(90, clock.displayedHp("ifrit-1", 100, session.feedback()));
        assertEquals(10, session.feedback().result().healing());
        clock.advance(session, 0.45f);
        float healing = clock.displayedHp("ifrit-1", 100, session.feedback());
        assertTrue(healing > 90 && healing < 100);
        assertEquals(healing, clock.trailingHp("ifrit-1", 100, session.feedback()));
        assertTrue(queued.isEmpty());
        finish();
        queued.remove().run();
        finish();
        submit(ActionId.SWORD_SWING, "enemy-1");
        assertEquals(8, session.feedback().result().damage());
        finish();
        assertEquals(BattleOutcome.VICTORY, session.outcome());
        assertEquals(3, session.messages().size());
        session.restart(session.revision());
        assertEquals(1, session.round());
        assertEquals(1, session.active().sp());
        assertEquals(100, session.active().hp());
        assertTrue(session.messages().isEmpty());
        assertTrue(queued.isEmpty());
    }
}
