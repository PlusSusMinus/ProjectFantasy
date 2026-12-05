package org.example.combat;

import java.util.Comparator;
import java.util.Optional;

/** Pure request selection; callers submit through BattleState.execute for validation/mutation. */
public final class EnemyPolicy {
    /** Returns no request outside an ongoing, action-capable enemy turn. */
    public Optional<ActionRequest> select(BattleState battle) {
        return battle.activeCombatant()
                .filter(actor -> actor.team() == Team.ENEMY
                        && actor.definition().actions().contains(ActionId.BASIC_ATTACK))
                .flatMap(actor -> battle.participants().stream()
                        .filter(target -> target.team() == Team.PARTY && !target.isDefeated())
                        .min(Comparator.comparingInt(CombatantState::hp).thenComparing(CombatantState::instanceId))
                        .map(target -> new ActionRequest(actor.instanceId(), ActionId.BASIC_ATTACK, target.instanceId())));
    }
}
