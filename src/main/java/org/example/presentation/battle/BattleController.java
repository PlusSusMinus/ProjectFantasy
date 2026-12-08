package org.example.presentation.battle;

import org.example.combat.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Single-threaded session. Every rendered control and deferred enemy turn captures its revision. */
public final class BattleController {
    private final Supplier<BattleState> factory;
    private final Consumer<Runnable> defer;
    private final Consumer<BattleController> render;
    private final EnemyPolicy enemy = new EnemyPolicy();
    private final List<String> log = new ArrayList<>();
    private final boolean paced;
    private Feedback feedback;

    /** Accepted action awaiting presentation. Contains values only and holds no battle reference. */
    public record Feedback(ActionRequest request, ActionResult result, int round, String actorName, int index) {
        public CombatEvent event() { return result.events().get(index); }

        private Feedback next() {
            return index + 1 < result.events().size()
                    ? new Feedback(request, result, round, actorName, index + 1) : null;
        }
    }

    private BattleState battle;
    private long revision;
    private boolean closed;
    private boolean halted;
    private ActionId action;
    private String target;
    private String actor;

    BattleController(Supplier<BattleState> factory, Consumer<Runnable> defer, Consumer<BattleController> render) {
        this(factory, defer, render, false);
    }

    /** Creates a polling client. Complete each feedback revision before another turn is offered. */
    public static BattleController paced(Supplier<BattleState> factory, Consumer<Runnable> defer) {
        return new BattleController(factory, defer, ignored -> {}, true);
    }

    private BattleController(Supplier<BattleState> factory, Consumer<Runnable> defer,
                             Consumer<BattleController> render, boolean paced) {
        this.paced = paced;
        this.factory = factory;
        this.defer = defer;
        this.render = render;
    }

    public void restart(long from) {
        if (!current(from)) return;
        feedback = null;
        battle = factory.get();
        log.clear();
        halted = false;
        clearSelection();
        refresh();
    }

    public void close() {
        closed = true;
        feedback = null;
        clearSelection();
        revision++;
    }

    public long revision() { return revision; }
    public List<CombatantState> units() { return battle.participants(); }
    public CombatantState active() { return battle.activeCombatant().orElse(null); }
    public int round() { return battle.roundNumber(); }
    public BattleOutcome outcome() { return battle.outcome(); }
    public List<String> messages() { return List.copyOf(log); }
    public ActionId action() { return action; }
    public String target() { return target; }
    public boolean halted() { return halted; }

    public boolean playerTurn() {
        return !closed && !halted && feedback == null && active() != null && active().team() == Team.PARTY;
    }

    public boolean legalTarget(CombatantState unit) {
        return playerTurn() && action != null && action.targeting().allows(active(), unit);
    }

    public void choose(long from, ActionId choice) {
        if (!current(from) || !playerTurn() || !active().definition().actions().contains(choice)
                || active().sp() < choice.spCost()) return;
        actor = active().instanceId();
        action = choice;
        target = null;
        refresh();
    }

    public void selectTarget(long from, String id) {
        if (!current(from) || units().stream().noneMatch(u -> u.instanceId().equals(id) && legalTarget(u))) return;
        target = id;
        refresh();
    }

    public void cancel(long from) {
        if (!current(from) || action == null) return;
        clearSelection();
        refresh();
    }

    public void confirm(long from) {
        if (target != null) submit(from, new ActionRequest(actor, action, target));
    }

    /** A complete player gesture belongs to the revision where it began. */
    public void submit(long from, ActionRequest request) {
        if (current(from) && playerTurn()) resolve(request, false);
    }

    private void resolve(ActionRequest request, boolean enemyTurn) {
        int round = round();
        String actorName = active().definition().name();
        ActionResult result = battle.execute(request);
        if (paced && result.accepted()) {
            feedback = new Feedback(request, result, round, actorName, 0);
            appendMessage(feedback.event().message());
        } else {
            if (enemyTurn && !result.accepted()) halted = true;
            appendMessage((halted ? "Enemy turn stopped: " : "") + result.message());
        }
        clearSelection();
        refresh();
    }

    public Feedback feedback() { return feedback; }

    public void finishPresentation(long ticket) {
        if (!current(ticket) || feedback == null) return;
        feedback = feedback.next();
        if (feedback != null) appendMessage(feedback.event().message());
        refresh();
    }

    private void appendMessage(String message) {
        if (paced && log.size() == 3) log.remove(0);
        log.add(message);
    }

    private void clearSelection() {
        action = null;
        target = null;
        actor = null;
    }

    private boolean current(long from) { return !closed && revision == from; }

    private void refresh() {
        long ticket = ++revision;
        render.accept(this);
        if (!halted && feedback == null && active() != null && active().team() == Team.ENEMY) {
            defer.accept(() -> enemyTurn(ticket));
        }
    }

    private void enemyTurn(long ticket) {
        if (!current(ticket)) return;
        var request = enemy.select(battle);
        if (request.isPresent()) {
            resolve(request.get(), true);
        } else {
            halted = true;
            appendMessage("Enemy turn stopped: no selectable action.");
            refresh();
        }
    }
}
