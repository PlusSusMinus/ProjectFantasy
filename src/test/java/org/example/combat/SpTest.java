package org.example.combat;
import org.example.content.CombatantDefinition;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.example.content.ProvisionalCombatDefinitions.*;
import static org.junit.jupiter.api.Assertions.*;
class SpTest {
    Object snapshot(BattleState b) {
        return List.of(b.participants().stream().map(u -> List.of(u.hp(),u.sp(),u.isShielding())).toList(),
                b.roundNumber(),b.activeCombatant().map(CombatantState::instanceId),b.outcome());
    }
    void cycle(BattleState b) {
        b.passTurnForDevelopment("saria-1"); b.passTurnForDevelopment("enemy-1");
    }
    @Test void rejectionAndExactlyEnoughAndPasses() {
        BattleState b=newBattle(0L); Object before=snapshot(b);
        assertFalse(b.execute(new ActionRequest("ifrit-1",ActionId.PYROCLASM,"enemy-1")).accepted());
        assertEquals(before,snapshot(b));
        b.execute(new ActionRequest("ifrit-1",ActionId.SWORD_SWING,"enemy-1"));
        assertEquals(2,b.participants().get(0).sp()); cycle(b);
        before=snapshot(b);
        assertFalse(b.execute(new ActionRequest("ifrit-1",ActionId.PYROCLASM,"saria-1")).accepted());
        assertEquals(before,snapshot(b));
        var result=b.execute(new ActionRequest("ifrit-1",ActionId.PYROCLASM,"enemy-1"));
        assertEquals(30,result.damage()); assertEquals(1,b.participants().get(0).sp());
        assertEquals(1,b.participants().get(1).sp()); assertEquals(1,b.participants().get(2).sp());
    }
    @Test void healingAndBasicAttackRegenerateAndCap() {
        BattleState b=newBattle(0L);
        for(int i=0;i<4;i++) {
            b.passTurnForDevelopment("ifrit-1");
            b.execute(new ActionRequest("saria-1",ActionId.FIRST_AID,"ifrit-1"));
            b.execute(new ActionRequest("enemy-1",ActionId.BASIC_ATTACK,"ifrit-1"));
        }
        assertEquals(List.of(1,3,3),b.participants().stream().map(CombatantState::sp).toList());
    }
    @Test void artsIgnoresDefenceZeroDamageOverkillAndFinalRegeneration() {
        for(int res : List.of(10,100)) for(int hp : List.of(5,100)) {
            var enemy=new CombatantDefinition("e","Enemy",100,0,999,0,0,res,Set.of());
            BattleState b=new BattleState(List.of(new CombatantState("i",IFRIT,Team.PARTY,100),
                    new CombatantState("e",enemy,Team.ENEMY,hp)));
            var physical=b.execute(new ActionRequest("i",ActionId.SWORD_SWING,"e"));
            assertEquals(0,physical.damage()); b.passTurnForDevelopment("e");
            var arts=b.execute(new ActionRequest("i",ActionId.PYROCLASM,"e"));
            assertEquals(Math.min(hp,Math.max(0,40-res)),arts.damage());
            assertEquals(1,b.participants().get(0).sp());
            if(res==10 && hp==5) assertEquals(BattleOutcome.VICTORY,b.outcome());
        }
    }
    @Test void physicalIgnoresResistanceAndFreshBattlesResetSp() {
        var enemy=new CombatantDefinition("e","Enemy",100,0,8,0,0,999,Set.of());
        BattleState b=new BattleState(List.of(new CombatantState("i",IFRIT,Team.PARTY,100),new CombatantState("e",enemy,Team.ENEMY,5)));
        assertEquals(5,b.execute(new ActionRequest("i",ActionId.SWORD_SWING,"e")).damage());
        assertEquals(2,b.participants().get(0).sp());
        BattleState fresh=newBattle(0L); assertEquals(List.of(1,1,1),fresh.participants().stream().map(CombatantState::sp).toList());
        assertEquals(BattleOutcome.IN_PROGRESS,fresh.outcome());
        assertThrows(IllegalArgumentException.class,()->new CombatantDefinition("x","x",1,0,0,0,-1,0,Set.of()));
        assertThrows(IllegalArgumentException.class,()->new CombatantDefinition("x","x",1,0,0,0,0,-1,Set.of()));
    }
}

