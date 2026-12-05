package org.example.presentation;

import org.example.combat.*;
import org.example.content.CombatantDefinition;
import org.junit.jupiter.api.Test;
import java.io.*;
import java.util.*;
import java.util.function.Supplier;
import static org.example.content.ProvisionalCombatDefinitions.*;
import static org.junit.jupiter.api.Assertions.*;

class ConsoleApplicationTest {
    private String run(String input, Supplier<BattleState> factory) {
        StringWriter text = new StringWriter();
        new ConsoleApplication(new StringReader(input), new PrintWriter(text), factory, new EnemyPolicy()).run();
        return text.toString();
    }
    private Object snapshot(BattleState b) {
        return List.of(b.participants().stream().map(unit -> List.of(unit.hp(), unit.sp(), unit.isShielding())).toList(),
                b.roundNumber(), b.activeCombatant().map(CombatantState::instanceId), b.outcome());
    }
    @Test void pyroclasmFeedbackAndCostDisplay() {
        BattleState b = newBattle(0L);
        String text = run("2\n1\n1\n1\n1\n1\n2\n1\nq\n", () -> b);
        assertTrue(text.contains("1/3 SP"));
        assertTrue(text.contains("2 SP:"));
        assertTrue(text.contains("Insufficient SP"));
        assertTrue(text.contains("used Pyroclasm"));
        assertEquals(1,b.participants().get(0).sp());
        assertEquals(8,b.participants().get(2).hp());
    }
    @Test void swordSwingAndAutomaticEnemyAction() {
        BattleState b = newBattle(0L);
        String text = run("1\n1\n1\n1\nq\n", () -> b);
        assertEquals(38,b.participants().get(2).hp());
        assertEquals(90,b.participants().get(0).hp());
        assertEquals(2,b.roundNumber());
        assertTrue(text.contains("Sword Swing"));
        assertTrue(text.contains("Basic Attack"));
        assertTrue(text.contains("PARTY | Ifrit | 100/100 HP | living"));
    }
    @Test void firstAidOnAllyAndSelf() {
        for (int target : List.of(1,2)) {
            BattleState b = new BattleState(List.of(
                    new CombatantState("a",IFRIT,Team.PARTY,60),
                    new CombatantState("b",SARIA,Team.PARTY,100),
                    new CombatantState("c",PLACEHOLDER_ENEMY,Team.ENEMY,60)));
            b.passTurnForDevelopment("a");
            String text = run("1\n"+target+"\nq\n", () -> b);
            assertTrue(text.contains("restoring 12 HP"));
            assertTrue(text.contains(target==1 ? "First Aid on Ifrit" : "First Aid on Saria"));
            assertEquals(target==1 ? 62 : 50,b.participants().get(0).hp());
            assertEquals(target==2 ? 112 : 100,b.participants().get(1).hp());
        }
    }
    @Test void invalidInputRecoversWithoutExtraTurns() {
        BattleState b = newBattle(0L);
        String text = run("\nabc\n0\n3\n99999999999999999\n1\n\nwrong\n0\n2\n1\nq\n", () -> b);
        assertTrue(text.contains("Invalid input"));
        assertEquals(38,b.participants().get(2).hp());
        assertEquals(1,b.roundNumber());
        assertEquals("saria-1",b.activeCombatant().orElseThrow().instanceId());
    }
    @Test void cancellationQuitAndEofNeverConsumeTurns() {
        for (String input : List.of("q\n","quit\n","","1\nq\n","1\n","1\nc\nq\n","1\nc\n")) {
            BattleState b = newBattle(0L);
            Object before = snapshot(b);
            String text = run(input, () -> b);
            assertEquals(before,snapshot(b));
            assertTrue(text.contains("Session ended."));
            assertFalse(text.contains("Battle ended:"));
        }
    }
    @Test void cancellationCanBeFollowedByValidSelection() {
        BattleState b = newBattle(0L);
        run("1\nc\n1\n1\nq\n", () -> b);
        assertEquals(38,b.participants().get(2).hp());
        assertEquals("saria-1",b.activeCombatant().orElseThrow().instanceId());
    }
    // Complete normal battle: three swings and two First Aid turns.
    private static final String WIN = "1\n1\n1\n1\n1\n1\n1\n1\n1\n1\n";
    @Test void repeatedRestartUsesFreshFactoryState() {
        List<BattleState> battles = new ArrayList<>();
        String text = run(WIN+"1\n"+WIN+"1\nq\n", () -> {
            BattleState b = newBattle(0L); battles.add(b); return b;
        });
        assertEquals(3,battles.size());
        assertEquals(BattleOutcome.VICTORY,battles.get(0).outcome());
        assertEquals(BattleOutcome.VICTORY,battles.get(1).outcome());
        BattleState fresh = battles.get(2);
        assertEquals(List.of(100,140,60),fresh.participants().stream().map(CombatantState::hp).toList());
        assertEquals(1,fresh.roundNumber());
        assertEquals(List.of(1,1,1),fresh.participants().stream().map(CombatantState::sp).toList());
        assertEquals(BattleOutcome.IN_PROGRESS,fresh.outcome());
        assertEquals("ifrit-1",fresh.activeCombatant().orElseThrow().instanceId());
        assertNotSame(battles.get(0).participants().get(0),fresh.participants().get(0));
        assertTrue(text.contains("Final party HP:"));
    }
    @Test void exitAndEofAtCompletionDoNotRestart() {
        for (String end : List.of("2\n","q\n","","bad\n2\n")) {
            List<BattleState> battles = new ArrayList<>();
            String text = run(WIN+end, () -> { BattleState b=newBattle(0L); battles.add(b); return b; });
            assertEquals(1,battles.size());
            assertEquals(BattleOutcome.VICTORY,battles.get(0).outcome());
            assertTrue(text.contains("Battle ended: VICTORY"));
        }
    }
    @Test void defeatCanRestartAndShowsFinalPartyHp() {
        CombatantDefinition lethal = new CombatantDefinition("enemy","Training Enemy",60,1000,8,40,Set.of(ActionId.BASIC_ATTACK));
        BattleState b = new BattleState(List.of(new CombatantState("a",IFRIT,Team.PARTY,1),
                new CombatantState("b",SARIA,Team.PARTY,1),new CombatantState("c",lethal,Team.ENEMY,60)));
        List<BattleState> supplied = new ArrayList<>();
        String text = run("1\n1\n1\nq\n", () -> {
            BattleState next = supplied.isEmpty() ? b : newBattle(0L); supplied.add(next); return next;
        });
        assertEquals(BattleOutcome.DEFEAT,b.outcome());
        assertEquals(2,supplied.size());
        assertTrue(text.contains("Battle ended: DEFEAT"));
        assertTrue(text.contains("Saria | 0/140 HP | defeated"));
        assertEquals(BattleOutcome.IN_PROGRESS,supplied.get(1).outcome());
    }
    @Test void missingEnemyActionStopsWithDiagnostic() {
        CombatantDefinition idle = new CombatantDefinition("idle","Training Enemy",60,15,8,40,Set.of());
        BattleState b = new BattleState(List.of(new CombatantState("party",IFRIT,Team.PARTY,100),
                new CombatantState("enemy",idle,Team.ENEMY,60)));
        Object before = snapshot(b);
        String text = run("", () -> b);
        assertTrue(text.contains("no selectable action"));
        assertEquals(before,snapshot(b));
    }
}



