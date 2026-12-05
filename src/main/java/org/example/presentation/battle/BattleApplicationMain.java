package org.example.presentation.battle;

import org.example.content.ProvisionalCombatDefinitions;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Starts the standalone graphical encounter. Swing and the session share the EDT. */
public final class BattleApplicationMain {
    private BattleApplicationMain() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BattleApplicationMain::open);
    }

    private static void open() {
        JFrame frame = new JFrame("Project Fantasy — Battle");
        BattleView view = new BattleView(() -> frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING)));
        BattleController session = new BattleController(ProvisionalCombatDefinitions::newBattle,
                SwingUtilities::invokeLater, view::render);
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) { session.close(); }
        });
        frame.setContentPane(view);
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setMinimumSize(new Dimension(Math.min(880, screen.width), Math.min(540, screen.height)));
        frame.setSize(Math.min(1440, screen.width), Math.min(870, screen.height));
        frame.setLocation(screen.x + (screen.width - frame.getWidth()) / 2,
                screen.y + (screen.height - frame.getHeight()) / 2);
        session.restart(session.revision());
        frame.setVisible(true);
    }
}
