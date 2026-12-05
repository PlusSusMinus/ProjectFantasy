package org.example.presentation.battle;

import org.example.combat.BattleOutcome;
import org.example.content.ProvisionalCombatDefinitions;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.util.ArrayDeque;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class BattleViewTest {
    @Test void buttonsPlayEncounterShowProtectionAndRestartWithoutOldInputs() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var queue = new ArrayDeque<Runnable>();
            var view = new BattleView(() -> {});
            view.setSize(1000, 600);
            var session = new BattleController(() -> ProvisionalCombatDefinitions.newBattle(0L), queue::add, view::render);
            session.restart(0);

            JButton costly = button(view, "Pyroclasm");
            assertFalse(costly.isEnabled());
            assertTrue(costly.getText().contains("Insufficient SP"));
            button(view, "Sword Swing").doClick(0);
            button(view, "Training Enemy").doClick(0);
            JButton oldConfirm = button(view, "Confirm");
            oldConfirm.doClick(0);

            play(view, "Shielding", "Saria");
            assertTrue(hasLabel(view, "Shielding active"));
            queue.remove().run();
            play(view, "Pyroclasm", "Training Enemy");
            assertFalse(hasLabel(view, "Shielding active"));
            play(view, "First Aid", "Ifrit");
            queue.remove().run();
            play(view, "Sword Swing", "Training Enemy");
            assertEquals(BattleOutcome.VICTORY, session.outcome());
            assertTrue(hasLabel(view, "VICTORY"));
            assertTrue(queue.isEmpty());

            button(view, "Play again").doClick(0);
            // Even with an identical target selected in the new encounter, an old
            // button cannot confirm it. The current selection stays available.
            button(view, "Sword Swing").doClick(0);
            button(view, "Training Enemy").doClick(0);
            oldConfirm.doClick(0);
            assertTrue(session.messages().isEmpty());
            assertEquals("enemy-1", session.target());
            assertEquals(60, session.units().get(2).hp());
            assertEquals(1, session.active().sp());
            view.getActionMap().get("cancel").actionPerformed(null);
            assertNull(session.action());
            assertNull(session.target());
            assertFalse(button(view, "Confirm").isEnabled());
        });
    }

    private static void play(BattleView view, String action, String target) {
        button(view, action).doClick(0);
        button(view, target).doClick(0);
        button(view, "Confirm").doClick(0);
    }

    private static boolean hasLabel(BattleView view, String text) {
        return Arrays.stream(view.getComponents()).anyMatch(c -> c instanceof JLabel label
                && label.getText().contains(text));
    }

    private static JButton button(BattleView view, String text) {
        view.doLayout();
        return Arrays.stream(view.getComponents()).filter(JButton.class::isInstance)
                .map(JButton.class::cast).filter(b -> b.getText().contains(text)).findFirst().orElseThrow();
    }
}
