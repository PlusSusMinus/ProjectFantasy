package org.example.combat;
import org.example.content.CombatantDefinition;
import org.example.presentation.ConsoleApplication;
import org.junit.jupiter.api.Test;
import java.io.*;
import java.util.*;
import static org.example.content.ProvisionalCombatDefinitions.*;
import static org.junit.jupiter.api.Assertions.*;
class ShieldingTest {
    BattleState battle() {
        return new BattleState(List.of(new CombatantState("i",IFRIT,Team.PARTY,100),
                new CombatantState("s",SARIA,Team.PARTY,50),new CombatantState("e",PLACEHOLDER_ENEMY,Team.ENEMY,60)), 0L);
    }
    Object snapshot(BattleState b) {
        return List.of(b.participants().stream().map(u->List.of(u.hp(),u.sp(),u.isShielding())).toList(),
                b.roundNumber(),b.activeCombatant().map(CombatantState::instanceId),b.outcome());
    }
    @Test void activationProtectedHitExpirationAndUnprotectedHit() {
        BattleState b=battle(); b.passTurnForDevelopment("i");
        CombatantState s=b.activeCombatant().orElseThrow();
        assertTrue(b.execute(new ActionRequest("s",ActionId.SHIELDING,"s")).accepted());
        assertEquals(1,s.sp()); assertTrue(s.isShielding());
        Object before=snapshot(b);
        for(int i=0;i<10;i++){ b.activeCombatant(); b.outcome(); b.participants(); }
        assertEquals(before,snapshot(b));
        EnemyPolicy policy=new EnemyPolicy();
        assertEquals(1,b.execute(policy.select(b).orElseThrow()).damage());
        assertTrue(s.isShielding()); assertEquals(2,b.roundNumber());
        String expiration=b.passTurnForDevelopment("i").message();
        assertTrue(expiration.contains("expired")); assertFalse(s.isShielding());
        b.passTurnForDevelopment("s");
        assertEquals(3,b.execute(policy.select(b).orElseThrow()).damage());
        assertEquals(46,s.hp());
    }
    @Test void invalidSelfTargetAvailabilityAndInsufficientSpAreAtomic() {
        BattleState b=battle(); b.passTurnForDevelopment("i");
        for(String id:new String[]{"i","e",null,"missing"}) {
            Object before=snapshot(b);
            assertFalse(b.execute(new ActionRequest("s",ActionId.SHIELDING,id)).accepted());
            assertEquals(before,snapshot(b));
        }
        CombatantState s=b.activeCombatant().orElseThrow(); s.paySp(1); // controlled zero-SP fixture
        Object before=snapshot(b);
        assertFalse(b.execute(new ActionRequest("s",ActionId.SHIELDING,"s")).accepted());
        assertEquals(before,snapshot(b));
        assertFalse(b.execute(new ActionRequest("i",ActionId.SHIELDING,"i")).accepted());
        assertEquals(before,snapshot(b));
    }
    @Test void multipleHitsZeroDamageArtsAndNoStacking() {
        for(int atk:List.of(10,15)) {
            var attacker=new CombatantDefinition("enemy","Enemy",100,atk,0,10,40,0,Set.of(ActionId.BASIC_ATTACK,ActionId.PYROCLASM));
            BattleState b=new BattleState(List.of(new CombatantState("s",SARIA,Team.PARTY,140),
                    new CombatantState("e1",attacker,Team.ENEMY,100),new CombatantState("e2",attacker,Team.ENEMY,100)));
            CombatantState s=b.activeCombatant().orElseThrow();
            b.execute(new ActionRequest("s",ActionId.SHIELDING,"s"));
            s.activateShielding(); // repeated application replaces a boolean, never multiplies reduction
            int expected=atk==15?1:0;
            assertEquals(expected,b.execute(new ActionRequest("e1",ActionId.BASIC_ATTACK,"s")).damage());
            assertTrue(s.isShielding());
            assertEquals(expected,b.execute(new ActionRequest("e2",ActionId.BASIC_ATTACK,"s")).damage());
            assertEquals(2,b.roundNumber()); assertFalse(s.isShielding());
            b.execute(new ActionRequest("s",ActionId.SHIELDING,"s"));
            assertEquals(30,b.execute(new ActionRequest("e1",ActionId.PYROCLASM,"s")).damage());
            assertTrue(s.isShielding());
            assertEquals(expected,b.execute(new ActionRequest("e2",ActionId.BASIC_ATTACK,"s")).damage());
        }
    }
    @Test void freshBattleClearsProtectionAndConsoleReportsLifecycle() {
        BattleState b=battle();
        StringWriter out=new StringWriter();
        // Ifrit attacks; Saria shields; enemy hits; Ifrit attacks, starting Saria's next turn.
        new ConsoleApplication(new StringReader("1\n1\n2\n1\n1\n1\nq\n"),new PrintWriter(out),()->b,new EnemyPolicy()).run();
        String log=out.toString();
        assertTrue(log.contains("activated Shielding"));
        assertTrue(log.contains("Shielding active"));
        assertTrue(log.contains("from 3 to 1"));
        assertTrue(log.contains("Shielding expired at turn start"));
        b.execute(new ActionRequest("s",ActionId.SHIELDING,"s"));
        assertTrue(b.participants().get(1).isShielding());
        BattleState fresh=new BattleState(b.participants());
        assertTrue(fresh.participants().stream().noneMatch(CombatantState::isShielding));
        assertTrue(newBattle(0L).participants().stream().noneMatch(CombatantState::isShielding));
    }
}
