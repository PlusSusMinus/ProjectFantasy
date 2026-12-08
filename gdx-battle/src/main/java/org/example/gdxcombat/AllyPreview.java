package org.example.gdxcombat;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import org.example.combat.ActionId;
import org.example.combat.CombatantState;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Read-only party preview. Only one ally is on stage and one requested ally is remembered. */
final class AllyPreview extends Group {
    private static final float FIRST_SLOT = 220;
    private static final float SLOT_WIDTH = 186;
    private static final float SLOT_HEIGHT = 105;
    private static final float SLOT_PITCH = 208;
    private static final float SLOT_Y = 12;
    private static final float PORTRAIT_SECONDS = 0.22f;
    private static final float FIRST_SKILL_DELAY = 0.12f;
    private static final float SKILL_SECONDS = 0.18f;
    private static final float EXIT_SECONDS = 0.16f;
    private static final float HIDDEN_Y = -172;
    private static final Color AVAILABLE = Color.valueOf("D5EAE3");
    private static final Color UNAVAILABLE = Color.valueOf("D5DADD");

    private record Slot(ActionId action, Group motion, Container<Label> tile) {}
    record Skill(CombatantState owner, ActionId action, float centreX) {}
    private final Vector2 hitPoint = new Vector2();
    private final List<Slot> slots = new ArrayList<>();
    private final BoardWidgets ui;
    private final Group row = new Group();
    private final Container<Actor> portrait = new Container<>();
    private final Label fallback;
    private final Map<String, ? extends Drawable> faces;
    private final Drawable availableTile;
    private final Drawable unavailableTile;
    private CombatantState unit;
    private CombatantState requested;
    private boolean exiting;
    private float elapsed;
    private float pointerX = -1;
    private float pointerY = -1;
    private String expression;
    private int hovered = -1;

    AllyPreview(BoardWidgets ui, Map<String, ? extends Drawable> faces) {
        this.ui = ui;
        this.faces = faces;
        availableTile = ui.box(BoardWidgets.LEGAL, AVAILABLE, 3);
        unavailableTile = ui.box(BoardWidgets.MUTED, UNAVAILABLE, 3);
        setPosition(60, 16);
        setTouchable(Touchable.disabled);
        fallback = ui.label("", 1.65f);
        fallback.setAlignment(Align.center);
        portrait.background(ui.box(BoardWidgets.MUTED, Color.WHITE, 3)).pad(3).fill();
        portrait.setBounds(0, 0, 188, 138);
        row.addActor(portrait);
        addActor(row);
    }

    void show(CombatantState ally) {
        if (requested == ally) return;
        requested = ally;
        if (unit == null) reveal();
        else if (!exiting) {
            elapsed = 0;
            exiting = true;
        }
    }

    private void reveal() {
        unit = requested;
        exiting = false;
        row.setY(0);
        Drawable face = faces.get(unit.definition().id());
        portrait.setActor(face == null ? fallback : new Image(face, Scaling.fit, Align.center));
        expression = null;
        hovered = -1;
        for (Slot slot : slots) slot.motion().remove();
        slots.clear();
        for (ActionId action : unit.definition().actions().stream().sorted().toList()) {
            int index = slots.size();
            Group motion = new Group();
            motion.setBounds(slotX(index), SLOT_Y, SLOT_WIDTH, SLOT_HEIGHT);
            motion.setOrigin(Align.center);
            Label label = ui.label(action.displayName() + "\nSkill placeholder", 1.5f);
            label.setAlignment(Align.center);
            Container<Label> tile = new Container<>(label);
            tile.fill().pad(5);
            tile.setBounds(0, HIDDEN_Y, SLOT_WIDTH, SLOT_HEIGHT);
            motion.addActor(tile);
            row.addActor(motion);
            slots.add(new Slot(action, motion, tile));
        }
        updateHover();
    }

    void advance(float delta) {
        if (unit == null) return;
        elapsed += delta;
        if (exiting) {
            if (elapsed < EXIT_SECONDS) {
                row.setY(HIDDEN_Y * Interpolation.smooth.apply(elapsed / EXIT_SECONDS));
                return;
            }
            elapsed -= EXIT_SECONDS;
            reveal();
        }
        portrait.setY(entranceY(0, PORTRAIT_SECONDS));
        for (int i = 0; i < slots.size(); i++) {
            slots.get(i).tile().setY(entranceY(FIRST_SKILL_DELAY + i * SKILL_SECONDS, SKILL_SECONDS));
        }
    }

    private float entranceY(float delay, float duration) {
        float progress = MathUtils.clamp((elapsed - delay) / duration, 0, 1);
        return Interpolation.smooth.apply(HIDDEN_Y, 0, progress);
    }

    void display(CombatantState subject, float displayedHp, int displayedSp, boolean canAct) {
        if (subject != unit) return;
        String current = expression(displayedHp, subject.definition().maximumHp());
        if (!current.equals(expression)) {
            expression = current;
            fallback.setText(subject.definition().name() + "\n" + current + "\nPortrait placeholder");
        }
        for (Slot slot : slots) {
            boolean usable = canAct && displayedSp >= slot.action().spCost();
            Drawable background = usable ? availableTile : unavailableTile;
            if (slot.tile().getBackground() == background) continue;
            slot.tile().setBackground(background);
            slot.tile().getActor().setColor(usable ? BoardWidgets.INK : BoardWidgets.MUTED);
        }
    }

    static String expression(float hp, int maximum) {
        float percent = 100 * hp / maximum;
        if (percent > 70) return "Full";
        if (percent > 40) return "Serious";
        if (percent > 10) return "Injured";
        return "Weak";
    }

    private static float slotX(int index) { return FIRST_SLOT + index * SLOT_PITCH; }

    Skill skillAt(float stageX, float stageY) {
        if (exiting) return null;
        for (int i = 0; i < slots.size(); i++) {
            Slot slot = slots.get(i);
            slot.tile().stageToLocalCoordinates(hitPoint.set(stageX, stageY));
            if (slot.tile().hit(hitPoint.x, hitPoint.y, false) != null)
                return new Skill(unit, slot.action(), getX() + slotX(i) + SLOT_WIDTH / 2);
        }
        return null;
    }

    void pointAt(float stageX, float stageY) {
        pointerX = stageX - getX();
        pointerY = stageY - getY();
        if (!exiting) updateHover();
    }

    private void updateHover() {
        int next = -1;
        if (pointerY >= SLOT_Y && pointerY < SLOT_Y + SLOT_HEIGHT) {
            for (int i = 0; i < slots.size(); i++) {
                if (pointerX >= slotX(i) && pointerX < slotX(i) + SLOT_WIDTH) next = i;
            }
        }
        if (next == hovered) return;
        hovered = next;
        for (int i = 0; i < slots.size(); i++) {
            Group motion = slots.get(i).motion();
            float shift = hovered >= 0 && Math.abs(i - hovered) == 1 ? 14 * (i - hovered) : 0;
            float scale = i == hovered ? 1.13f : 1;
            motion.clearActions();
            motion.addAction(Actions.parallel(
                    Actions.scaleTo(scale, scale, 0.14f, Interpolation.smooth),
                    Actions.moveTo(slotX(i) + shift, SLOT_Y, 0.14f, Interpolation.smooth)));
        }
    }
}
