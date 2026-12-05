package org.example.combat;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.example.content.ProvisionalCombatDefinitions.*;
import static org.junit.jupiter.api.Assertions.*;

class HealingAndEnemyTest {
    private BattleState battle(int ifritHp, int sariaHp) {
        return new BattleState(List.of(new CombatantState("ifrit", IFRIT, Team.PARTY, ifritHp),
                new CombatantState("saria", SARIA, Team.PARTY, sariaHp),
                new CombatantState("enemy", PLACEHOLDER_ENEMY, Team.ENEMY, 60)));
    }
    private Object snapshot(BattleState b) {
        return List.of(b.participants().stream().map(unit -> List.of(unit.hp(), unit.sp(), unit.isShielding())).toList(),
                b.roundNumber(), b.activeCombatant().map(CombatantState::instanceId), b.outcome());
    }
    private void reject(BattleState b, ActionRequest r) {
        Object before = snapshot(b);
        ActionResult result = b.execute(r);
        assertFalse(result.accepted());
        assertEquals(0, result.healing());
        assertEquals(before, snapshot(b));
    }
    @Test void healingThresholdCapAndFullHealthConsumeTurn() {
        int[][] cases = {{60,12},{49,24},{50,12},{95,5},{100,0}};
        for (int[] c : cases) {
            BattleState b = battle(c[0],140);
            b.passTurnForDevelopment("ifrit");
            ActionResult result = b.execute(new ActionRequest("saria",ActionId.FIRST_AID,"ifrit"));
            assertTrue(result.accepted());
            assertEquals(c[1], result.healing());
            assertEquals(c[0]+c[1], result.resultingHp());
            assertEquals(c[0]+c[1], b.participants().get(0).hp());
            assertEquals(0,result.damage());
            assertTrue(result.message().contains("HP: " + (c[0]+c[1])));
            assertEquals("enemy",b.activeCombatant().orElseThrow().instanceId());
        }
    }
    @Test void selfHealingAndRejections() {
        BattleState b = battle(100,60);
        reject(b,new ActionRequest("saria",ActionId.FIRST_AID,"saria"));
        reject(b,new ActionRequest("ifrit",ActionId.FIRST_AID,"ifrit"));
        b.passTurnForDevelopment("ifrit");
        for (String target : new String[]{null,"missing","enemy"})
            reject(b,new ActionRequest("saria",ActionId.FIRST_AID,target));
        reject(b,new ActionRequest("saria",ActionId.SWORD_SWING,"enemy"));
        ActionResult heal = b.execute(new ActionRequest("saria",ActionId.FIRST_AID,"saria"));
        assertEquals(24,heal.healing());
        assertEquals(84,heal.resultingHp());
        reject(b,new ActionRequest("enemy",ActionId.FIRST_AID,"enemy"));
        reject(b,new ActionRequest("enemy",ActionId.BASIC_ATTACK,"enemy"));
        reject(b,new ActionRequest("enemy",ActionId.BASIC_ATTACK,"missing"));
        BattleState dead = battle(0,140);
        reject(dead,new ActionRequest("saria",ActionId.FIRST_AID,"ifrit"));
    }
    @Test void policyIsPureUsesLowestHpAndBreaksTiesById() {
        for (int[] hp : new int[][]{{80,40},{40,40}}) {
            BattleState b = battle(hp[0],hp[1]);
            EnemyPolicy policy = new EnemyPolicy();
            assertTrue(policy.select(b).isEmpty());
            b.passTurnForDevelopment("ifrit"); b.passTurnForDevelopment("saria");
            Object before = snapshot(b);
            ActionRequest request = policy.select(b).orElseThrow();
            assertEquals(hp[0]==hp[1] ? "ifrit" : "saria",request.targetId());
            assertEquals(request,policy.select(b).orElseThrow());
            assertEquals(before,snapshot(b));
            ActionResult result = b.execute(request);
            assertTrue(result.accepted());
            assertEquals(hp[0]==hp[1] ? 10 : 3,result.damage());
        }
    }
    @Test void enemyKillsBothAlliesAndStopsScheduling() {
        BattleState b = battle(1,1);
        b.passTurnForDevelopment("ifrit"); b.passTurnForDevelopment("saria");
        EnemyPolicy policy = new EnemyPolicy();
        assertTrue(b.execute(policy.select(b).orElseThrow()).targetDefeated());
        assertEquals("saria",b.activeCombatant().orElseThrow().instanceId());
        b.passTurnForDevelopment("saria");
        assertEquals("saria",policy.select(b).orElseThrow().targetId());
        reject(b,new ActionRequest("enemy",ActionId.BASIC_ATTACK,"ifrit"));
        assertTrue(b.execute(policy.select(b).orElseThrow()).targetDefeated());
        assertEquals(BattleOutcome.DEFEAT,b.outcome());
        assertTrue(b.activeCombatant().isEmpty());
        assertTrue(policy.select(b).isEmpty());
        reject(b,new ActionRequest("enemy",ActionId.BASIC_ATTACK,"saria"));
        assertFalse(b.passTurnForDevelopment("enemy").accepted());
    }
}


