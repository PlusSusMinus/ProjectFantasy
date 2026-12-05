package org.example.presentation.battle;

import org.example.combat.*;
import org.example.presentation.mockup.LayoutModel;
import org.example.presentation.mockup.LayoutModel.Bounds;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.stream.Collectors;

/** Swing view of the default three-unit encounter in the editor's reference coordinate system. */
final class BattleView extends JPanel {
    private final List<LayoutModel.Guide> guides = new LayoutModel().guides();
    private final Runnable exit;
    private static final Color INK = new Color(37, 50, 65);
    private static final Color ACTIVE = new Color(30, 86, 160);
    private static final Color LEGAL = new Color(0, 111, 78);
    private static final Color SELECTED = new Color(152, 79, 0);

    BattleView(Runnable exit) {
        super(null);
        this.exit = exit;
        setBackground(new Color(237, 241, 245));
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "cancel");
    }

    void render(BattleController session) {
        removeAll();
        long ticket = session.revision();
        CombatantState active = session.active();
        boolean ended = session.outcome() != BattleOutcome.IN_PROGRESS;
        String title = ended ? session.outcome().name() : "Active: " + active.definition().name();
        panel(LayoutModel.ACTION_PANEL);
        label("Round " + session.round() + "   /   " + title, 40, 28, 1100, 82, 38);
        if (ended) {
            button("Play again", 1420, 38, 220, 60, () -> session.restart(ticket));
        }
        button("Exit", 1670, 38, 200, 60, () -> {
            if (ticket == session.revision()) exit.run();
        });
        label("PLAYER PARTY", 165, 142, 680, 55, 24);
        label("OPPONENT", 1420, 142, 385, 55, 24);

        int partySlot = 0;
        for (CombatantState unit : session.units()) {
            int index = unit.team() == Team.PARTY ? partySlot++ : 2;
            showUnit(session, ticket, unit, guides.get(index));
        }

        Bounds portrait = guides.get(3).bounds();
        JLabel portraitLabel = text(active == null ? "Battle over" : active.definition().name());
        portraitLabel.setHorizontalAlignment(SwingConstants.CENTER);
        portraitLabel.setBorder(BorderFactory.createLineBorder(ACTIVE, 2));
        place(portraitLabel, portrait, 22);
        label(ended ? "Final party HP" : "Actions", 64, 745, 900, 36, 25);

        List<ActionId> actions = active == null ? List.of() : active.definition().actions().stream().sorted().toList();
        for (int i = 0; i < 4; i++) {
            Bounds slot = LayoutModel.actionSlot(i);
            ActionId action = i < actions.size() ? actions.get(i) : null;
            boolean affordable = action != null && active.sp() >= action.spCost();
            String caption = action == null ? "Unused" : "<html><center>" + action.displayName() + "<br>"
                    + action.spCost() + " SP" + (affordable ? "" : "<br>Insufficient SP") + "</center></html>";
            JButton control = new JButton(caption);
            control.setMargin(new Insets(1, 1, 1, 1));
            control.setEnabled(session.playerTurn() && affordable);
            if (action != null) {
                var icon = new SlotIcon(guides.get(i + 4), i + 1);
                control.setIcon(icon);
                control.setDisabledIcon(icon);
                control.setVerticalTextPosition(SwingConstants.BOTTOM);
                control.setHorizontalTextPosition(SwingConstants.CENTER);
                control.setToolTipText(action.description());
                control.addActionListener(e -> session.choose(ticket, action));
                if (action == session.action()) control.setBorder(BorderFactory.createLineBorder(SELECTED, 3));
            }
            place(control, slot, 24);
        }

        String hint;
        if (ended) {
            hint = "Final party HP    " + session.units().stream().filter(u -> u.team() == Team.PARTY)
                    .map(u -> u.definition().name() + "  " + u.hp() + "/" + u.definition().maximumHp())
                    .collect(Collectors.joining("     "));
        } else if (session.action() != null) {
            hint = session.action().description() + (session.target() == null ? " Choose a highlighted target." : " Confirm to act.");
        } else {
            hint = session.halted() ? "Enemy turn stopped. See the combat log." :
                    session.playerTurn() ? "Choose an action." : "Enemy turn";
        }
        JTextArea feedback = area(hint);
        place(feedback, new Bounds(1260, 740, 620, 118), 24);
        JButton cancel = button("Cancel", 250, 975, 220, 55, () -> session.cancel(ticket));
        cancel.setEnabled(session.action() != null);
        JButton confirm = button("Confirm", 490, 975, 245, 55, () -> session.confirm(ticket));
        confirm.setEnabled(session.target() != null);
        getActionMap().put("cancel", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { session.cancel(ticket); }
        });
        label("Combat log", 1260, 858, 600, 40, 23);
        JTextArea log = area(String.join("\n", session.messages()));
        JScrollPane scroll = new JScrollPane(log);
        place(scroll, new Bounds(1260, 902, 620, 138), 22);
        log.setCaretPosition(log.getDocument().getLength());
        revalidate();
        repaint();
    }

    private void showUnit(BattleController session, long ticket, CombatantState unit, LayoutModel.Guide guide) {
        boolean legal = session.legalTarget(unit);
        boolean selected = unit.instanceId().equals(session.target());
        boolean active = unit == session.active();
        String name = unit.definition().name();
        Color border = unit.isDefeated() ? Color.GRAY : selected ? SELECTED : legal ? LEGAL : active ? ACTIVE : guide.color();
        String state = unit.isDefeated() ? "Defeated" : active ? "Active" : "Living";
        String cue = selected ? "<br>Selected target" : legal ? "<br>Valid target" : "";
        String caption = "<html><center>" + name + "<br>" + state + cue + "</center></html>";
        JComponent art;
        if (legal) {
            JButton pick = new JButton(caption);
            pick.addActionListener(e -> session.selectTarget(ticket, unit.instanceId()));
            art = pick;
        } else {
            art = new JLabel(caption, SwingConstants.CENTER);
        }
        art.setOpaque(true);
        art.setBackground(Color.WHITE);
        art.setBorder(BorderFactory.createLineBorder(border, selected || active || legal ? 4 : 2));
        place(art, guide.bounds(), 27);
        int x = guide.bounds().x();
        label(unit.team() + "  /  " + name, x, 558, 360, 45, 24);
        JProgressBar hp = new JProgressBar(0, unit.definition().maximumHp());
        hp.setValue(unit.hp());
        hp.setStringPainted(true);
        hp.setString(unit.hp() + " / " + unit.definition().maximumHp() + " HP");
        place(hp, new Bounds(x, 610, 280, 39), 21);
        label(unit.sp() + "/" + unit.maximumSp() + " SP" + (unit.isShielding() ? "  •  Shielding active" : "")
                        + (unit.igniteTicks() > 0 ? "  Ignite (" + unit.igniteTicks() + ")" : ""),
                x, 658, 340, 42, 22);
    }

    private void panel(Bounds bounds) {
        JPanel background = new JPanel();
        background.setBackground(Color.WHITE);
        background.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        place(background, bounds, 20);
    }

    /** Code-drawn skill placeholder sized from the reviewed guide in reference units. */
    private final class SlotIcon implements Icon {
        private final LayoutModel.Guide guide;
        private final int number;

        SlotIcon(LayoutModel.Guide guide, int number) {
            this.guide = guide;
            this.number = number;
        }

        @Override public int getIconWidth() {
            return (int) Math.round(guide.bounds().width() * LayoutModel.fit(getWidth(), getHeight()).scale());
        }

        @Override public int getIconHeight() { return getIconWidth(); }

        @Override public void paintIcon(Component component, Graphics g, int x, int y) {
            int side = getIconWidth();
            g.setColor(Color.WHITE);
            g.fillRect(x, y, side, side);
            g.setColor(component.isEnabled() ? guide.color() : Color.GRAY);
            g.drawRect(x, y, side - 1, side - 1);
            String id = Integer.toString(number);
            FontMetrics metrics = g.getFontMetrics();
            g.drawString(id, x + (side - metrics.stringWidth(id)) / 2,
                    y + (side - metrics.getHeight()) / 2 + metrics.getAscent());
        }
    }

    private JLabel text(String value) {
        JLabel label = new JLabel(value);
        label.setForeground(INK);
        return label;
    }

    private void label(String value, int x, int y, int w, int h, int size) {
        place(text(value), new Bounds(x, y, w, h), size);
    }

    private static JTextArea area(String value) {
        JTextArea text = new JTextArea(value);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setMargin(new Insets(3, 5, 3, 5));
        return text;
    }

    private JButton button(String name, int x, int y, int w, int h, Runnable onClick) {
        JButton button = new JButton(name);
        button.addActionListener(e -> onClick.run());
        place(button, new Bounds(x, y, w, h), 24);
        return button;
    }

    private void place(JComponent item, Bounds bounds, int fontSize) {
        item.putClientProperty("bounds", bounds);
        item.putClientProperty("fontSize", fontSize);
        add(item, 0);
    }

    @Override public void doLayout() {
        var fit = LayoutModel.fit(getWidth(), getHeight());
        for (Component child : getComponents()) {
            JComponent item = (JComponent) child;
            Bounds b = (Bounds) item.getClientProperty("bounds");
            item.setBounds((int) Math.round(fit.x() + b.x() * fit.scale()),
                    (int) Math.round(fit.y() + b.y() * fit.scale()),
                    (int) Math.round(b.width() * fit.scale()), (int) Math.round(b.height() * fit.scale()));
            float size = (float) Math.max(1, (int) item.getClientProperty("fontSize") * fit.scale());
            Component content = item instanceof JScrollPane pane ? pane.getViewport().getView() : item;
            if (content.getFont().getSize2D() != size) content.setFont(content.getFont().deriveFont(size));
        }
    }
}
