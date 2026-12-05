package org.example.presentation;

import org.example.combat.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Reader;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

/** Blocking console adapter. Owns no combat rules or HP; injected streams remain caller-owned. */
public final class ConsoleApplication {
    private final BufferedReader input;
    private final PrintWriter output;
    private final Supplier<BattleState> battleFactory;
    private final EnemyPolicy enemyPolicy;

    /** Factory must return a fresh battle each time, including after repeated restarts. */
    public ConsoleApplication(Reader input, PrintWriter output,
                              Supplier<BattleState> battleFactory, EnemyPolicy enemyPolicy) {
        this.input = new BufferedReader(input);
        this.output = output;
        this.battleFactory = battleFactory;
        this.enemyPolicy = enemyPolicy;
    }

    /** Runs until quit, EOF, exit after completion, or a diagnostic. Never closes supplied streams. */
    public void run() {
        try {
            boolean again = true;
            while (again) {
                BattleState battle = battleFactory.get();
                output.println("New battle.");
                if (!play(battle)) break;
                output.println("Battle ended: " + battle.outcome());
                output.println("Final party HP:");
                battle.participants().stream().filter(unit -> unit.team() == Team.PARTY)
                        .forEach(this::showUnit);
                output.println("1. Play again\n2. Exit");
                again = choose("Choose", 2, false) == 1;
            }
        } catch (IOException error) {
            output.println("Input error; stopping session: " + error.getMessage());
        }
        output.println("Session ended.");
        output.flush();
    }

    private boolean play(BattleState battle) throws IOException {
        while (battle.outcome() == BattleOutcome.IN_PROGRESS) {
            CombatantState actor = battle.activeCombatant().orElseThrow();
            output.println("Round " + battle.roundNumber() + " - Active: " + actor.definition().name());
            battle.participants().forEach(this::showUnit);
            if (actor.team() == Team.ENEMY) {
                var request = enemyPolicy.select(battle);
                if (request.isEmpty()) {
                    output.println("Diagnostic: ongoing enemy turn has no selectable action; stopping session.");
                    return false;
                }
                ActionResult result = battle.execute(request.get());
                output.println(result.message());
                if (!result.accepted()) {
                    output.println("Diagnostic: enemy action rejected; stopping session.");
                    return false;
                }
            } else if (!playerTurn(battle, actor)) {
                return false;
            }
        }
        return true;
    }

    private boolean playerTurn(BattleState battle, CombatantState actor) throws IOException {
        List<ActionId> actions = actor.definition().actions().stream().sorted().toList();
        if (actions.isEmpty()) {
            output.println("Diagnostic: active party member has no actions; stopping session.");
            return false;
        }
        while (true) {
            for (int i = 0; i < actions.size(); i++) {
                output.println((i + 1) + ". " + actions.get(i).displayName() + " - " + actions.get(i).spCost() + " SP: " + actions.get(i).description() + (actor.sp() < actions.get(i).spCost() ? " [insufficient SP]" : ""));
            }
            int selected = choose("Action", actions.size(), false);
            if (selected == -1) return false;
            ActionId action = actions.get(selected - 1);
            // Menu filtering is a convenience. execute remains authoritative for every request.
            List<CombatantState> targets = battle.participants().stream()
                    .filter(unit -> action.targeting().allows(actor, unit))
                    .sorted(Comparator.comparing(CombatantState::instanceId)).toList();
            if (targets.isEmpty()) {
                output.println("No legal targets. Select another action or quit.");
                continue;
            }
            for (int i = 0; i < targets.size(); i++) {
                output.print((i + 1) + ". ");
                showUnit(targets.get(i));
            }
            int target = choose("Target", targets.size(), true);
            if (target == -1) return false;
            if (target == 0) continue;
            ActionResult result = battle.execute(new ActionRequest(actor.instanceId(), action,
                    targets.get(target - 1).instanceId()));
            output.println(result.message());
            // On rejection, re-read the authoritative active turn in the outer loop.
            return true;
        }
    }

    // -1 exits; 0 cancels target selection. Invalid lines never leave this prompt.
    private int choose(String label, int count, boolean cancellable) throws IOException {
        while (true) {
            output.print(label + " (1-" + count + (cancellable ? ", c = cancel" : "") + ", q = quit): ");
            output.flush();
            String line = input.readLine();
            if (line == null) return -1;
            line = line.trim();
            if (line.equalsIgnoreCase("q") || line.equalsIgnoreCase("quit")) return -1;
            if (cancellable && line.equalsIgnoreCase("c")) return 0;
            try {
                int value = Integer.parseInt(line);
                if (value >= 1 && value <= count) return value;
            } catch (NumberFormatException ignored) {
                // Blank, nonnumeric and overflowing input all receive the same useful prompt.
            }
            output.println("Invalid input. Enter a listed number" + (cancellable ? ", c to cancel" : "") + ", or q to quit.");
        }
    }

    private void showUnit(CombatantState unit) {
        output.println(unit.team() + " | " + unit.definition().name() + " | " + unit.hp()
                + "/" + unit.definition().maximumHp() + " HP | "
                + (unit.isDefeated() ? "defeated" : "living") + " | " + unit.sp() + "/" + unit.maximumSp()
                + " SP" + (unit.isShielding() ? " | Shielding active" : "")
                + (unit.igniteTicks() > 0 ? " | Ignite (" + unit.igniteTicks() + ")" : ""));
    }

}


