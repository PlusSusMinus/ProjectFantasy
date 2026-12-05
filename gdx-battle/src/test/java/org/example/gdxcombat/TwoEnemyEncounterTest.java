package org.example.gdxcombat;

import org.example.combat.*;
import org.example.presentation.battle.BattleController;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.List;

import static org.example.combat.ActionId.*;
import static org.example.content.ProvisionalCombatDefinitions.twoEnemyBattle;
import static org.junit.jupiter.api.Assertions.*;

class TwoEnemyEncounterTest {
    private static final String ORIGINAL = "enemy-1";
    private static final String REINFORCED = "enemy-2";
    private static final String ASTGENNE = "astgenne-1";
    private final ArrayDeque<Runnable> queue = new ArrayDeque<>();
    private BattleState battle;
    private BattleController session;

    private void start(long seed) {
        session = BattleController.paced(() -> battle = twoEnemyBattle(seed), queue::add);
        session.restart(session.revision());
    }

    private CombatantState unit(String id) {
        return session.units().stream().filter(u -> u.instanceId().equals(id)).findFirst().orElseThrow();
    }

    private void submit(ActionId action, String target) {
        session.choose(session.revision(), action);
        assertTrue(session.legalTarget(unit(target)));
        session.selectTarget(session.revision(), target);
        session.confirm(session.revision());
        assertEquals(target, session.feedback().request().targetId());
    }

    private void finishEvents() {
        while (session.feedback() != null) session.finishPresentation(session.revision());
    }

    private void heal() {
        assertEquals("saria-1", session.active().instanceId());
        submit(FIRST_AID, "ifrit-1");
        finishEvents();
    }

    private void strike(String target) {
        assertEquals(ASTGENNE, session.active().instanceId());
        submit(STRIKE, target);
        finishEvents();
    }

    private void enemyActs(String id) {
        assertEquals(1, queue.size());
        queue.remove().run();
        assertEquals(new ActionRequest(id, BASIC_ATTACK, "ifrit-1"), session.feedback().request());
        assertTrue(session.feedback().event().message().startsWith(unit(id).definition().name()));
    }

    private void assertFresh() {
        assertEquals(5, session.units().size());
        assertEquals(100, unit("ifrit-1").hp());
        assertEquals(140, unit("saria-1").hp());
        assertEquals(110, unit(ASTGENNE).hp());
        assertEquals(60, unit(ORIGINAL).definition().maximumHp());
        assertEquals(120, unit(REINFORCED).definition().maximumHp());
        assertEquals(60, unit(ORIGINAL).hp());
        assertEquals(120, unit(REINFORCED).hp());
        assertTrue(session.units().stream().allMatch(u -> u.igniteTicks() == 0 && u.sp() == 1));
        assertNull(session.feedback());
        assertNull(session.target());
        assertTrue(session.messages().isEmpty());
        assertEquals(1, session.round());
        assertEquals("ifrit-1", session.active().instanceId());
    }

    @Test void eitherCardIsSelectableAndRestartDuringReinforcedTickInvalidatesFeedback() {
        start(2L);
        assertFresh();
        submit(SWORD_SWING, REINFORCED);
        var direct = session.feedback().event();
        assertEquals(REINFORCED, direct.unitId());
        assertEquals(98, direct.after().get(REINFORCED).hp());
        assertEquals(60, direct.after().get(ORIGINAL).hp());
        assertTrue(direct.message().contains("Reinforced Training Enemy"));
        finishEvents();
        strike(ORIGINAL);
        heal();
        enemyActs(ORIGINAL);
        finishEvents();
        enemyActs(REINFORCED);
        session.finishPresentation(session.revision());
        assertEquals(CombatEvent.Kind.IGNITE_TICK, session.feedback().event().kind());
        assertEquals(REINFORCED, session.feedback().event().unitId());
        assertEquals(94, unit(REINFORCED).hp());
        assertEquals(36, unit(ORIGINAL).hp());
        long stale = session.revision();
        session.restart(stale);
        session.finishPresentation(stale);
        assertFresh();
        submit(SWORD_SWING, ORIGINAL);
        assertEquals(38, unit(ORIGINAL).hp());
        assertEquals(120, unit(REINFORCED).hp());
    }

    // Both paths start with full production HP. Seed 2 ignites on the opening Swing;
    // seed 0 misses both rolls, leaving the original alive for a direct finishing hit.
    @Test void directKillSkipsOriginalAndFinalKillWins() { playToVictory(false); }

    @Test void tickKillSkipsOriginalAndFinalKillWins() { playToVictory(true); }

    @Test void bothAttacksCanSelectEitherEnemyAndFirstAidCanSelectAstgenne() {
        for (String target : List.of(ORIGINAL, REINFORCED)) {
            start(0L);
            String other = target.equals(ORIGINAL) ? REINFORCED : ORIGINAL;
            submit(SWORD_SWING, other);
            finishEvents();
            session.choose(session.revision(), HEAVY_STRIKE);
            assertNull(session.action());
            strike(target);
            submit(FIRST_AID, ASTGENNE);
            assertEquals(110, session.feedback().result().resultingHp());
            finishEvents();
            enemyActs(ORIGINAL);
            finishEvents();
            enemyActs(REINFORCED);
            finishEvents();
            submit(SWORD_SWING, other);
            finishEvents();
            submit(HEAVY_STRIKE, target);
            assertEquals(Math.min(unit(target).definition().maximumHp() - 24, 40),
                    session.feedback().result().damage());
            assertEquals(1, unit(ASTGENNE).sp());
        }
    }

    private void playToVictory(boolean tickKill) {
        start(tickKill ? 2L : 0L);
        for (ActionId action : List.of(SWORD_SWING, PYROCLASM)) {
            submit(action, ORIGINAL);
            finishEvents();
            strike(REINFORCED);
            heal();
            enemyActs(ORIGINAL);
            if (tickKill && action == PYROCLASM) {
                session.finishPresentation(session.revision());
                var tick = session.feedback().event();
                assertEquals(CombatEvent.Kind.IGNITE_TICK, tick.kind());
                assertEquals(4, tick.before().get(ORIGINAL).hp());
                assertEquals(0, tick.after().get(ORIGINAL).hp());
            }
            finishEvents();
            enemyActs(REINFORCED);
            finishEvents();
        }
        if (!tickKill) {
            submit(SWORD_SWING, ORIGINAL);
            assertTrue(session.feedback().result().targetDefeated());
            finishEvents();
            strike(REINFORCED);
            heal();
            enemyActs(REINFORCED);
            finishEvents();
        }
        assertEquals(BattleOutcome.IN_PROGRESS, session.outcome());
        assertEquals(0, unit(ORIGINAL).hp());
        assertEquals(tickKill ? 72 : 48, unit(REINFORCED).hp());
        session.choose(session.revision(), SWORD_SWING);
        assertFalse(session.legalTarget(unit(ORIGINAL)));
        assertFalse(battle.execute(new ActionRequest("ifrit-1", SWORD_SWING, ORIGINAL)).accepted());
        assertFalse(battle.execute(new ActionRequest(ORIGINAL, BASIC_ATTACK, "ifrit-1")).accepted());
        while (session.outcome() == BattleOutcome.IN_PROGRESS) {
            assertEquals("ifrit-1", session.active().instanceId());
            submit(SWORD_SWING, REINFORCED);
            finishEvents();
            if (session.outcome() == BattleOutcome.IN_PROGRESS) strike(REINFORCED);
            if (session.outcome() == BattleOutcome.IN_PROGRESS) {
                heal();
                enemyActs(REINFORCED);
                finishEvents();
            }
        }
        assertEquals(0, unit(REINFORCED).hp());
        assertEquals(BattleOutcome.VICTORY, session.outcome());
        assertNull(session.active());
        assertTrue(queue.isEmpty());
        session.restart(session.revision());
        assertFresh();
    }
}
