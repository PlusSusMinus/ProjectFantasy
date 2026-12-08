package org.example.combat;

import org.example.content.ProvisionalCombatDefinitions;
import org.example.content.CombatantDefinition;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import static org.example.combat.CombatEvent.Kind.*;
import static org.example.content.ProvisionalCombatDefinitions.*;

/** Owns participant state and validates actions before mutation. Single-threaded;
 * owns the scheduler; has no enemy AI or presentation dependencies.
 */
public final class BattleState {
    private final Map<String, CombatantState> participants = new LinkedHashMap<>();
    private final TurnScheduler turns = new TurnScheduler();
    private final Random random;
    private final BiFunction<ActionId, CombatantDefinition, Damage> attackDamage;

    /** Copies supplied participant HP to prevent sharing; initializes fresh SP for this new battle.
     * Duplicate instance IDs throw IllegalArgumentException; null inputs are invalid.
     */
    public BattleState(Collection<CombatantState> initialParticipants) {
        this(initialParticipants, Damage::forAttack, new Random());
    }

    public BattleState(Collection<CombatantState> initialParticipants, long seed) {
        this(initialParticipants, Damage::forAttack, new Random(seed));
    }

    /** Controlled encounters may supply a hit for an attack. Validation and turn resolution stay here. */
    BattleState(Collection<CombatantState> initialParticipants,
                BiFunction<ActionId, CombatantDefinition, Damage> attackDamage) {
        this(initialParticipants, attackDamage, new Random());
    }

    BattleState(Collection<CombatantState> initialParticipants,
                BiFunction<ActionId, CombatantDefinition, Damage> attackDamage, Random random) {
        this.random = java.util.Objects.requireNonNull(random);
        this.attackDamage = java.util.Objects.requireNonNull(attackDamage);
        for (CombatantState initial : initialParticipants) {
            CombatantState copy = new CombatantState(initial.instanceId(), initial.definition(),
                    initial.team(), initial.hp());
            if (participants.putIfAbsent(copy.instanceId(), copy) != null) {
                throw new IllegalArgumentException("Duplicate instance ID: " + copy.instanceId());
            }
        }
        if (outcome() == BattleOutcome.IN_PROGRESS) {
            turns.beginRound(participants.values());
        }
    }

    /** Unmodifiable roster with live, publicly read-only HP views in insertion order. */
    public List<CombatantState> participants() {
        return List.copyOf(participants.values());
    }

    /** Resolves an available action against one legal living participant.
     * Invalid requests (including null) return a reason without any state change.
     * Only the active combatant may act. Acceptance ends its turn, even at zero damage.
     */
    public ActionResult execute(ActionRequest request) {
        if (request == null) {
            return reject("An action request is required.");
        }
        String rejection = actorRejection(request.actorId());
        if (rejection != null) {
            return reject(rejection);
        }
        CombatantState actor = participants.get(request.actorId());
        CombatantState target = participants.get(request.targetId());
        if (request.action() == null || !actor.definition().actions().contains(request.action())) {
            return reject("Action is not available to this combatant.");
        }
        if (!request.action().targeting().allows(actor, target)) {
            return reject("Action requires " + request.action().targeting() + " in this battle.");
        }
        if (actor.sp() < request.action().spCost()) {
            return reject("Insufficient SP: requires " + request.action().spCost() + ", available " + actor.sp() + ".");
        }
        var events = new Resolution();
        if (request.action() == ActionId.SHIELDING) {
            actor.paySp(request.action().spCost());
            actor.activateShielding();
            actor.regenerateSp();
            String message = actor.definition().name() + " activated Shielding until the start of their next turn.";
            events.record(ACTION, target, message);
            return finishTurn(events, actor, 0, 0, target);
        }
        if (request.action() == ActionId.FIRST_AID) {
            actor.paySp(request.action().spCost());
            int amount = 2L * target.hp() < target.definition().maximumHp()
                    ? ProvisionalCombatDefinitions.FIRST_AID_BOOSTED_HEALING
                    : ProvisionalCombatDefinitions.FIRST_AID_BASE_HEALING;
            int restored = target.heal(amount);
            String message = actor.definition().name() + " used First Aid on "
                    + target.definition().name() + " restoring " + restored + " HP. HP: "
                    + target.hp() + "/" + target.definition().maximumHp() + ".";
            actor.regenerateSp();
            events.record(ACTION, target, message);
            return finishTurn(events, actor, 0, restored, target);
        }

        Damage damage;
        try {
            damage = attackDamage.apply(request.action(), actor.definition());
        } catch (IllegalArgumentException invalidDamage) {
            return reject(invalidDamage.getMessage());
        }
        actor.paySp(request.action().spCost());
        Damage.Hit hit = damage.applyTo(target);
        int lostHp = hit.hpLost();
        String actionName = request.action().displayName();
        String message = actor.definition().name() + " used " + actionName + " on "
                + target.definition().name() + " for " + lostHp + " damage. HP: "
                + target.hp() + "/" + target.definition().maximumHp() + "."
                + hit.shieldingFeedback()
                + (target.isDefeated() ? " Target defeated." : "");
        actor.regenerateSp();
        events.record(ACTION, target, message);
        // Once per resolved attack action, including a landed hit mitigated to zero.
        if (actor.team() == Team.ENEMY && target.gainCalc()) {
            events.record(CALC_GAINED, target, target.definition().name() + " gained 1 Calc ("
                    + target.calc() + "/" + MAXIMUM_CALC + ").");
        }
        if (lostHp > 0 && !target.isDefeated()) {
            tryIgnite(events, actor.definition(), request.action(), target);
        }
        return finishTurn(events, actor, lostHp, 0, target);
    }

    private void tryIgnite(Resolution events, CombatantDefinition attacker, ActionId attack, CombatantState target) {
        if (!attacker.id().equals(IFRIT.id()) || (attack != ActionId.SWORD_SWING && attack != ActionId.PYROCLASM)) return;
        int strength = attack == ActionId.SWORD_SWING ? attacker.attack() : attacker.artsAttack();
        long chance = Math.min(IGNITE_MAX_CHANCE_PERCENT, (long) strength * IGNITE_PERCENT_PER_STRENGTH);
        if (random.nextInt(100) >= chance) return;

        boolean refresh = target.igniteTicks() > 0;
        target.refreshIgnite();
        events.record(refresh ? IGNITE_REFRESHED : IGNITE_APPLIED, target, target.definition().name()
                + (refresh ? ": Ignite refreshed" : ": Ignite applied") + " (" + target.igniteTicks() + " turns).");
    }

    /** Development aid, not a character ability. A living active participant may end
     * its turn, including due turn-end effects. Invalid IDs/ownership or completed battles reject
     * without mutation. No target, cost, or effect is involved.
     */
    public ActionResult passTurnForDevelopment(String actorId) {
        String rejection = actorRejection(actorId);
        if (rejection != null) {
            return reject(rejection);
        }
        String message = participants.get(actorId).definition().name() + " passed (development aid).";
        var actor = participants.get(actorId);
        var events = new Resolution();
        events.record(ACTION, actor, message);
        return finishTurn(events, actor, 0, 0, null);
    }

    /** One-based round; zero if the battle was already complete at construction.
     * Completion preserves the last round number.
     */
    public int roundNumber() { return turns.round(); }

    /** Live read-only participant view, absent once scheduling has stopped. */
    public Optional<CombatantState> activeCombatant() {
        return turns.activeId().map(participants::get);
    }

    /** Derived from authoritative HP. If neither side lives, player defeat takes priority. */
    public BattleOutcome outcome() {
        boolean partyAlive = participants.values().stream()
                .anyMatch(unit -> unit.team() == Team.PARTY && !unit.isDefeated());
        boolean enemyAlive = participants.values().stream()
                .anyMatch(unit -> unit.team() == Team.ENEMY && !unit.isDefeated());
        if (!partyAlive) {
            return BattleOutcome.DEFEAT;
        }
        return enemyAlive ? BattleOutcome.IN_PROGRESS : BattleOutcome.VICTORY;
    }

    private String actorRejection(String actorId) {
        if (outcome() != BattleOutcome.IN_PROGRESS) {
            return "Battle is complete: " + outcome() + ".";
        }
        CombatantState actor = participants.get(actorId);
        if (actor == null) {
            return "Actor is not in this battle.";
        }
        if (actor.isDefeated()) {
            return "Defeated combatants cannot act.";
        }
        return turns.activeId().filter(actorId::equals).isPresent()
                ? null : "Only the active combatant may act.";
    }

    private ActionResult finishTurn(Resolution events, CombatantState actor, int damage, int healing,
                                    CombatantState directTarget) {
        // Preserve the direct action result even if the turn-end effect hits a different unit.
        Integer resultingHp = directTarget == null ? null : directTarget.hp();
        boolean defeated = directTarget != null && directTarget.isDefeated();
        if (outcome() == BattleOutcome.IN_PROGRESS && actor.igniteTicks() > 0) {
            resolveIgniteTick(events, actor);
        }
        if (outcome() == BattleOutcome.IN_PROGRESS) {
            turns.advance(participants);
            var active = activeCombatant().orElseThrow();
            if (active.expireShieldingAtTurnStart()) {
                events.record(SHIELDING_EXPIRED, active, active.definition().name() + "'s Shielding expired at turn start.");
            }
        } else {
            turns.stop();
        }
        String message = events.steps.stream().map(CombatEvent::message).collect(Collectors.joining("\n"));
        return new ActionResult(true, message, damage, defeated, healing, resultingHp, events.steps);
    }

    private void resolveIgniteTick(Resolution events, CombatantState unit) {
        int lost = new Damage(Damage.Type.TRUE, IGNITE_TICK_DAMAGE).applyTo(unit).hpLost();
        String name = unit.definition().name();
        boolean expires = unit.igniteTicks() == 1;
        if (!unit.isDefeated() && !expires) unit.consumeIgniteTick();
        String timing = expires ? " (final tick)." : " (" + unit.igniteTicks() + " ticks left).";
        events.record(IGNITE_TICK, unit, name + " lost " + lost + " HP to Ignite" + timing);
        if (unit.isDefeated()) {
            events.record(DEFEAT, unit, name + " defeated.");
        } else if (expires) {
            unit.consumeIgniteTick();
            events.record(IGNITE_EXPIRED, unit, name + ": Ignite expired.");
        }
    }

    private Map<String, CombatEvent.Values> snapshot() {
        return participants.values().stream().collect(Collectors.toUnmodifiableMap(
                CombatantState::instanceId, CombatEvent.Values::of));
    }

    private final class Resolution {
        private final List<CombatEvent> steps = new ArrayList<>();
        private Map<String, CombatEvent.Values> previous = snapshot();

        void record(CombatEvent.Kind kind, CombatantState unit, String message) {
            var current = snapshot();
            steps.add(new CombatEvent(kind, unit.instanceId(), message, previous, current));
            previous = current;
        }
    }

    private ActionResult reject(String reason) {
        return new ActionResult(false, reason, 0, false);
    }
}




