package org.example.gdxcombat;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import org.example.combat.ActionRequest;
import org.example.combat.BattleOutcome;
import org.example.combat.CombatantState;
import org.example.gdxcombat.AllyPreview.Skill;
import org.example.presentation.battle.BattleController;

/** One listener per rendered revision. Only a completed legal drop reaches the controller. */
final class SkillControls extends InputListener {
    interface TargetPicker { CombatantState at(float x, float y); }
    private static final float DRAG_PIXELS = 6;
    private final Stage stage;
    private final AllyPreview preview;
    private final BattleController session;
    private final BoardWidgets ui;
    private final TargetPicker picker;
    private final long revision;
    private final Vector2 start = new Vector2();
    private final Vector2 screen = new Vector2();
    private Skill pressed;
    private int pointer;
    private boolean moved;
    private Label dragLabel;
    private Table details;
    private Image stem;
    private float highlightTime;

    SkillControls(Stage stage, AllyPreview preview, BattleController session, BoardWidgets ui, TargetPicker picker) {
        this.stage = stage;
        this.preview = preview;
        this.session = session;
        this.ui = ui;
        this.picker = picker;
        revision = session.revision();
    }

    boolean holding() { return pressed != null; }

    @Override public boolean touchDown(InputEvent event, float x, float y, int id, int button) {
        if (button != Input.Buttons.LEFT || holding() || session.revision() != revision || !session.playerTurn()) return false;
        pressed = preview.skillAt(event.getStageX(), event.getStageY());
        if (pressed == null) {
            if (details != null && !details.isAscendantOf(event.getTarget())) closeDetails();
            return false;
        }
        pointer = id;
        stage.stageToScreenCoordinates(start.set(event.getStageX(), event.getStageY()));
        return true;
    }

    @Override public void touchDragged(InputEvent event, float x, float y, int id) {
        if (holding() && id == pointer) move(event.getStageX(), event.getStageY());
    }

    private void move(float x, float y) {
        stage.stageToScreenCoordinates(screen.set(x, y));
        if (!moved && start.dst2(screen) >= DRAG_PIXELS * DRAG_PIXELS) {
            moved = true;
            if (session.revision() == revision && unavailable(pressed) == null) {
                closeDetails();
                dragLabel = ui.label(pressed.action().displayName(), 1.65f);
                dragLabel.getStyle().background = ui.box(BoardWidgets.LEGAL, Color.WHITE, 2);
                dragLabel.setAlignment(Align.center);
                dragLabel.setSize(195, 44);
                dragLabel.setTouchable(Touchable.disabled);
                stage.addActor(dragLabel);
            }
        }
        if (dragLabel != null) dragLabel.setPosition(x + 16, y + 12);
    }

    @Override public void touchUp(InputEvent event, float x, float y, int id, int button) {
        if (!holding() || id != pointer || button != Input.Buttons.LEFT) return;
        if (event.isTouchFocusCancel() || session.revision() != revision) {
            cancel();
            return;
        }
        move(event.getStageX(), event.getStageY());
        Skill skill = pressed;
        CombatantState target = picker.at(event.getStageX(), event.getStageY());
        boolean submit = legal(target);
        boolean inspect = !moved;
        endPress();
        if (submit) {
            session.submit(revision, new ActionRequest(skill.owner().instanceId(), skill.action(), target.instanceId()));
        } else if (inspect) {
            openDetails(skill);
        }
    }

    private boolean legal(CombatantState unit) {
        return dragLabel != null && session.revision() == revision && pressed.action().targeting().allows(pressed.owner(), unit);
    }

    void advance(float delta) {
        if (dragLabel != null) highlightTime = Math.min(1, highlightTime + delta / 0.15f);
    }

    float brightness(CombatantState unit) {
        return legal(unit) ? Interpolation.smooth.apply(highlightTime) : 0;
    }

    private String unavailable(Skill skill) {
        if (session.feedback() != null) return "Action feedback is playing.";
        if (session.outcome() != BattleOutcome.IN_PROGRESS) return "The battle has ended.";
        if (session.halted()) return "The battle is halted.";
        if (skill.owner().isDefeated()) return "This ally is defeated.";
        if (session.active() != skill.owner()) return "It is " + session.active().definition().name() + "'s turn.";
        if (skill.owner().sp() < skill.action().spCost()) return "Insufficient SP (" + skill.owner().sp() + " available).";
        return null;
    }

    private void openDetails(Skill skill) {
        closeDetails();
        details = new Table();
        details.background(ui.box(BoardWidgets.INK, Color.WHITE, 3));
        details.pad(18);
        details.defaults().width(510).left().padBottom(6);
        details.add(ui.label(skill.action().displayName(), 2.2f)).row();
        details.add(ui.label(skill.action().spCost() + " SP", 1.6f)).row();
        details.add(ui.label(skill.action().description(), 1.6f)).row();
        details.add(ui.label(effect(skill.action()), 1.6f)).row();
        String reason = unavailable(skill);
        if (reason != null) details.add(ui.label(reason, 1.6f)).row();
        details.pack();
        details.setPosition(Math.max(16, skill.centreX() - details.getWidth() / 2), 162);
        stem = new Image(ui.box(BoardWidgets.INK, BoardWidgets.INK, 0));
        stem.setBounds(skill.centreX() - 2, 141, 4, 21);
        stage.addActor(stem);
        stage.addActor(details);
    }

    static String effect(org.example.combat.ActionId action) {
        return switch (action) {
            case SWORD_SWING, BASIC_ATTACK, STRIKE -> "Base damage: ATK minus target DEF, minimum 0.";
            case HEAVY_STRIKE -> "Add the attack bonus before subtracting target DEF. Minimum damage is 0.";
            case PYROCLASM -> "Base damage: Arts ATK minus target RES, minimum 0.";
            case FIRST_AID -> "Target any living ally, including Saria. Healing stops at maximum HP.";
            case SHIELDING -> "Protects Saria against each incoming physical hit.";
        };
    }

    private void closeDetails() {
        if (details == null) return;
        details.remove();
        stem.remove();
        details = null;
    }

    private void endPress() {
        if (dragLabel != null) dragLabel.remove();
        dragLabel = null;
        pressed = null;
        moved = false;
        highlightTime = 0;
    }

    void cancel() {
        endPress();
        closeDetails();
    }
}
