package org.example.combat;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Package-private cursor over a frozen round of IDs. HP remains owned by BattleState. */
final class TurnScheduler {
    private List<String> order = List.of();
    private int position;
    private int round;

    void beginRound(Collection<CombatantState> participants) {
        order = participants.stream().filter(unit -> !unit.isDefeated())
                .sorted(Comparator.comparingInt((CombatantState unit) -> unit.definition().speed())
                        .reversed().thenComparing(CombatantState::instanceId))
                .map(CombatantState::instanceId).toList();
        position = 0;
        round++;
    }

    // Called only after an accepted operation and while both teams still live.
    void advance(Map<String, CombatantState> participants) {
        position++;
        while (position < order.size() && participants.get(order.get(position)).isDefeated()) {
            position++;
        }
        if (position == order.size()) {
            beginRound(participants.values());
        }
    }

    void stop() {
        order = List.of();
        position = 0;
    }

    Optional<String> activeId() {
        return order.isEmpty() ? Optional.empty() : Optional.of(order.get(position));
    }

    int round() { return round; }
}
