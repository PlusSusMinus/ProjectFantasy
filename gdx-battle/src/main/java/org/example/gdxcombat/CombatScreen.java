package org.example.gdxcombat;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import org.example.combat.*;
import org.example.combat.CombatEvent.Kind;
import java.util.function.Supplier;
import org.example.presentation.battle.BattleController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.example.gdxcombat.BoardWidgets.*;

/** Scene2D uses the same card actors and viewport for drawing and picking. */
final class CombatScreen extends ApplicationAdapter {
    private static final float WORLD_WIDTH = 1950;
    private static final float WORLD_HEIGHT = 1000;
    private static final float CARD_Y = 595;
    private static final float ENEMY_WIDTH_FRACTION = 0.20f;
    // Ifrit's original inspection magnification at the two battlefield card sizes.
    private static final float ALLY_ZOOM_2V1 = 2.178771f, ALLY_ZOOM_3V2 = 2.4511173f;
    private static final float CAPTION_BOTTOM = 437;
    private static final float INSPECTION_BOTTOM = 165, INSPECTION_TOP = 885;
    private static final Color TRACK = Color.valueOf("CAD4D8");
    private static final Color BOARD = Color.valueOf("E8EEF0");
    private static final Color HP = Color.valueOf("349778");
    private static final Color HP_TRAIL = Color.valueOf("185540");
    private static final Color SP = Color.valueOf("467AB3");

    private record Card(CombatantState unit, float x, TextButton art, Group captions, Color highlight, Image hp, Image trail, float barWidth) {}
    private final List<Card> cards = new ArrayList<>();
    private final Playback playback = new Playback();
    private final Supplier<BattleState> factory;

    CombatScreen(Supplier<BattleState> factory) {
        this.factory = factory;
    }

    private Stage stage;
    private final Group battlefield = new Group();
    private final Group messages = new Group();
    private UnitInspection inspection;
    private String inspectedId;
    private float allyInspectionZoom, tallestAllyPose;
    private Image shade;
    private final Vector2 hitPoint = new Vector2();
    private AllyPreview preview;
    private SkillControls skills;
    private CombatantState partyTurnOwner;
    private final Vector2 pointer = new Vector2();
    private BoardWidgets ui;
    private record Sprite(TextureRegionDrawable drawable, Rectangle visibleFraction, float scale) {}
    private final Map<String, Sprite> sprites = new HashMap<>();
    private final Map<String, TextureRegionDrawable> faces = new HashMap<>();
    private BattleController session;
    private long drawnRevision = -1;

    @Override public void create() {
        stage = new Stage(new FitViewport(WORLD_WIDTH, WORLD_HEIGHT)) {
            @Override public boolean mouseMoved(int screenX, int screenY) {
                if (skills != null && !skills.holding()) trackPreview(screenToStageCoordinates(pointer.set(screenX, screenY)));
                return super.mouseMoved(screenX, screenY);
            }
            @Override public boolean keyDown(int key) {
                if (key == Input.Keys.ESCAPE && skills != null) {
                    closeInspection();
                    skills.cancel();
                    return true;
                }
                if (key == Input.Keys.R) {
                    restart(drawnRevision);
                    return true;
                }
                return super.keyDown(key);
            }
        };
        ui = new BoardWidgets();
        for (CharacterArtwork art : CharacterArtwork.values()) {
            var still = CharacterArtwork.load(Gdx.files.classpath(art.resource));
            if (still != null) sprites.put(art.contentId, new Sprite(still.drawable(), still.visibleFraction(), art.scale));
        }
        session = BattleController.paced(factory, Gdx.app::postRunnable);
        session.restart(session.revision());
        for (CombatantState unit : session.units()) {
            if (unit.team() != Team.PARTY) continue;
            String id = unit.definition().id();
            var face = CharacterArtwork.loadPortrait(Gdx.files.classpath("art/portraits/" + id + "_face.png"));
            if (face != null) faces.put(id, face);
        }
        preview = new AllyPreview(ui, faces);
        Gdx.input.setInputProcessor(stage);
    }

    @Override public void resize(int width, int height) {
        if (width > 0 && height > 0) stage.getViewport().update(width, height, true);
    }

    @Override public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        playback.advance(session, delta);
        if (drawnRevision != session.revision()) rebuild();
        preview.advance(delta);
        skills.advance(delta);
        animateCards();
        ScreenUtils.clear(0.10f, 0.14f, 0.17f, 1);
        stage.act(delta);
        for (Card card : cards) card.captions().setScale(1 / battlefield.getScaleX());
        stage.draw();
    }

    private void rebuild() {
        resetFraming();
        if (skills != null) skills.cancel();
        stage.clear();
        battlefield.clearChildren();
        messages.clearChildren();
        cards.clear();
        Image backdrop = new Image(ui.box(BOARD, BOARD, 0));
        place(backdrop, 0, 0, WORLD_WIDTH, WORLD_HEIGHT);
        backdrop.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) { closeInspection(); }
        });
        battlefield.setTouchable(Touchable.childrenOnly);
        stage.addActor(battlefield);
        long ticket = session.revision();
        drawnRevision = ticket;
        var feedback = session.feedback();
        var active = session.active();
        boolean ended = feedback == null && session.outcome() != BattleOutcome.IN_PROGRESS;
        String title;
        if (feedback != null) {
            String subject = feedback.event().kind() == Kind.ACTION ? feedback.actorName()
                    : session.units().stream().filter(unit -> unit.instanceId().equals(feedback.event().unitId()))
                            .findFirst().orElseThrow().definition().name();
            title = "Round " + feedback.round() + "    /    " + subject
                    + "    /    " + switch (feedback.event().kind()) {
                        case ACTION -> feedback.request().action().displayName();
                        case DEFEAT -> "Defeated";
                        case SHIELDING_EXPIRED -> "Shielding";
                        case CALC_GAINED -> "Calc";
                        default -> "Ignite";
                    };
        } else if (ended) {
            title = session.outcome().name() + "    /    Final party HP below";
        } else {
            title = "Round " + session.round() + "    /    Active: " + active.definition().name();
        }
        label(stage.getRoot(), title, 60, 883, 1260, 100, 2.8f);
        control(ended ? "Play again" : "Restart", 1410, 908, 210, 60, true, () -> restart(ticket));
        control("Exit", 1650, 908, 210, 60, true, () -> {
            if (ticket == session.revision()) Gdx.app.exit();
        });

        var units = session.units();
        boolean fiveCards = units.size() == 5;
        allyInspectionZoom = fiveCards ? ALLY_ZOOM_3V2 : ALLY_ZOOM_2V1;
        tallestAllyPose = 0;
        float width = fiveCards ? 304 : 340;
        float nextAlly = fiveCards ? 40 : 125;
        float nextEnemy = fiveCards ? 1240 : 1460;
        for (CombatantState unit : units) {
            float x;
            if (unit.team() == Team.ENEMY) {
                x = nextEnemy;
                nextEnemy += width + 60;
            } else {
                x = nextAlly;
                nextAlly += width + (fiveCards ? 12 : 95);
            }
            boolean acting = feedback == null ? unit == active : unit.instanceId().equals(
                    feedback.event().kind() == Kind.ACTION ? feedback.request().actorId() : feedback.event().unitId());
            addCard(unit, x, width, acting);
        }

        String prompt;
        if (feedback != null) prompt = feedback.event().message();
        else if (ended) prompt = "Choose Play again for a fresh encounter.";
        else if (session.halted()) prompt = "Enemy action stopped. See log.";
        else if (!session.playerTurn()) prompt = "Enemy choosing an action.";
        else prompt = "Click a unit to inspect. Click a skill for details or drag it to a target.";
        stage.addActor(messages);
        label(messages, prompt, 960, 334, 890, 106, 1.7f);
        label(messages, "Recent actions", 960, 276, 890, 54, 2);
        int y = 196;
        for (String message : session.messages()) {
            label(messages, message, 960, y, 890, 80, 1.45f);
            y -= 82;
        }
        CombatantState owner = session.playerTurn() ? active : null;
        if (owner != null && owner != partyTurnOwner) preview.show(owner);
        partyTurnOwner = owner;
        stage.addActor(preview);
        skills = new SkillControls(stage, preview, session, ui, this::unitAt);
        stage.addCaptureListener(skills);
        stage.addCaptureListener(new InputListener() {
            @Override public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (skills.holding()) closeInspection();
                return false;
            }
        });
    }

    private void restart(long ticket) {
        if (session.revision() != ticket) return;
        resetFraming();
        skills.cancel();
        session.restart(ticket);
        cards.clear();
        preview = new AllyPreview(ui, faces);
        partyTurnOwner = null;
    }

    private CombatantState unitAt(float x, float y) {
        for (Card card : cards) {
            card.art().stageToLocalCoordinates(hitPoint.set(x, y));
            if (card.art().hit(hitPoint.x, hitPoint.y, false) != null) return card.unit();
        }
        return null;
    }

    private void trackPreview(Vector2 position) {
        preview.pointAt(position.x, position.y);
    }

    private void addCard(CombatantState unit, float x, float width, boolean acting) {
        Color edge = acting ? ACTIVE : BOARD;
        String cue = acting ? "Acting" : "";
        // During a lethal hit, show defeat once the presentation finishes.
        var feedback = session.feedback();
        int startingHp = feedback == null ? unit.hp() : feedback.event().before().get(unit.instanceId()).hp();
        String life = startingHp == 0 ? "Defeated" : "";
        Group group = new Group();
        group.setTouchable(Touchable.childrenOnly);
        Rectangle figure = new Rectangle(x, CARD_Y, width, 265);
        long ticket = session.revision();
        TextButton art = ui.button(unit.definition().name(), edge, session.playerTurn(), () -> {
            if (ticket == session.revision() && session.playerTurn() && !skills.holding()) inspect(unit, group, figure);
        });
        battlefield.addActor(group);
        art.setBounds(x, CARD_Y, width, 265);
        group.addActor(art);
        Sprite sprite = sprites.get(unit.definition().id());
        if (sprite != null) {
            art.getStyle().up = acting ? ui.outline(edge, 4) : null;
            art.getStyle().down = art.getStyle().up;
            art.getLabel().setVisible(false);
            Image image = CharacterArtwork.attach(art, sprite.drawable(), sprite.scale());
            image.validate();
            figure.set(x + image.getX() + image.getImageX(), CARD_Y + image.getY() + image.getImageY(),
                    image.getImageWidth(), image.getImageHeight());
            if (unit.team() == Team.ENEMY) {
                Rectangle f = sprite.visibleFraction();
                figure.set(figure.x + f.x * figure.width, figure.y + f.y * figure.height,
                        f.width * figure.width, f.height * figure.height);
            }
        }
        if (unit.team() == Team.PARTY) {
            tallestAllyPose = Math.max(tallestAllyPose, figure.y + figure.height - CARD_Y);
        }
        Color highlight = LEGAL.cpy();
        highlight.a = 0;
        Image frame = new Image(ui.outline(highlight, 7));
        frame.setSize(width, art.getHeight());
        frame.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.disabled);
        art.addActor(frame);
        float groupWidth = width - 56;
        float groupX = x + (width - groupWidth) / 2;
        Group captions = new Group();
        captions.setTouchable(Touchable.disabled);
        captions.setOrigin(x + width / 2, CARD_Y);
        group.addActor(captions);
        label(captions, unit.definition().name(), groupX, 537, groupWidth, 58, 1.6f);
        label(captions, "HP", groupX, 501, 44, 34, 1.4f);
        label(captions, "SP", groupX, 472, 44, 34, 1.4f);
        float barX = groupX + 44;
        float barWidth = groupWidth - 44;
        bar(captions, TRACK, barX, 511, barWidth);
        Image trail = bar(captions, HP_TRAIL, barX, 511, barWidth);
        Image hp = bar(captions, HP, barX, 511, barWidth);
        var values = feedback == null ? CombatEvent.Values.of(unit) : feedback.event().after().get(unit.instanceId());
        bar(captions, TRACK, barX, 482, barWidth);
        bar(captions, SP, barX, 482, barWidth * values.sp() / unit.maximumSp());
        String status = values.shielding() ? "  Shielding" : "";
        if (values.igniteTicks() > 0) status += "  Ignite (" + values.igniteTicks() + ")";
        label(captions, (life.isEmpty() ? cue : life) + status, groupX, CAPTION_BOTTOM, groupWidth, 37, 1.35f);
        cards.add(new Card(unit, x, art, captions, highlight, hp, trail, barWidth));
    }

    private void inspect(CombatantState unit, Group group, Rectangle figure) {
        if (unit.instanceId().equals(inspectedId)) return;
        inspectedId = unit.instanceId();
        if (inspection != null) inspection.remove();
        skills.cancel();
        messages.setVisible(false);
        if (shade == null) {
            shade = new Image();
            shade.setColor(0.1f, 0.13f, 0.17f, 0);
            shade.setDrawable(ui.box(shade.getColor(), BOARD, 0));
            shade.setBounds(-WORLD_WIDTH, -WORLD_HEIGHT, 3 * WORLD_WIDTH, 3 * WORLD_HEIGHT);
            shade.setTouchable(Touchable.disabled);
            battlefield.addActor(shade);
        }
        shade.toFront();
        group.toFront();
        float captionHeight = CARD_Y - CAPTION_BOTTOM;
        boolean ally = unit.team() == Team.PARTY;
        // A common foot line leaves room above for the tallest ally and below for the captions.
        float poseHeight = ally ? tallestAllyPose : figure.y + figure.height - CARD_Y;
        float zoom = ally ? allyInspectionZoom : Math.min(WORLD_WIDTH * ENEMY_WIDTH_FRACTION / figure.width,
                (INSPECTION_TOP - INSPECTION_BOTTOM - captionHeight) / poseHeight);
        // Leave the neighbouring dummy in reach at the right edge of a two-enemy close-up.
        boolean enemyToRight = !ally && cards.stream().anyMatch(card ->
                card.unit().team() == Team.ENEMY && card.x() > figure.x + figure.width);
        float subjectX = WORLD_WIDTH * (ally ? 0.25f : enemyToRight ? 0.60f : 0.75f);
        float footY = (INSPECTION_TOP + INSPECTION_BOTTOM + captionHeight - zoom * poseHeight) / 2;
        glide(subjectX - (figure.x + figure.width / 2) * zoom, footY - CARD_Y * zoom, zoom, 0.55f);
        var face = faces.get(unit.definition().id());
        var sprite = sprites.get(unit.definition().id());
        if (unit.team() == Team.ENEMY && sprite != null) face = sprite.drawable();
        inspection = new UnitInspection(ui, unit, face, this::closeInspection);
        float panelWidth = 670, panelHeight = 420;
        inspection.setTouchable(Touchable.enabled);
        float panelCenter = WORLD_WIDTH * (ally ? 0.75f : 0.25f);
        place(inspection, panelCenter - panelWidth / 2, (WORLD_HEIGHT - panelHeight) / 2, panelWidth, panelHeight);
        stage.setScrollFocus(inspection.scroll);
    }

    private void closeInspection() {
        if (inspection == null) return;
        removePanel();
        glide(0, 0, 1, 0);
    }

    private void glide(float x, float y, float scale, float dim) {
        battlefield.clearActions();
        shade.clearActions();
        float seconds = 0.38f;
        var motion = Actions.parallel(Actions.moveTo(x, y, seconds, Interpolation.smooth),
                Actions.scaleTo(scale, scale, seconds, Interpolation.smooth));
        battlefield.addAction(dim == 0 ? Actions.sequence(motion, Actions.run(this::finishReturn)) : motion);
        shade.addAction(Actions.alpha(dim, seconds, Interpolation.smooth));
    }

    private void removePanel() {
        stage.setScrollFocus(null);
        inspection.remove();
        inspection = null;
        inspectedId = null;
    }

    private void finishReturn() {
        messages.setVisible(true);
        if (shade != null) shade.remove();
        shade = null;
    }

    private void resetFraming() {
        if (inspection != null) removePanel();
        battlefield.clearActions();
        battlefield.setPosition(0, 0);
        battlefield.setScale(1);
        finishReturn();
    }

    private Image bar(Group group, Color color, float x, float y, float width) {
        Image image = new Image(ui.box(color, color, 0));
        image.setBounds(x, y, width, 15);
        image.setTouchable(Touchable.disabled);
        group.addActor(image);
        return image;
    }

    private void animateCards() {
        var feedback = session.feedback();
        float t = playback.progress();
        float direction = 0;
        if (feedback != null && feedback.event().kind() == Kind.ACTION && attackPose(feedback.request().action())) {
            float from = xOf(feedback.request().actorId());
            direction = Math.signum(xOf(feedback.request().targetId()) - from);
        }
        for (Card card : cards) {
            var unit = card.unit();
            card.highlight().a = skills.brightness(unit);
            String id = unit.instanceId();
            float offset = 0;
            if (direction != 0 && id.equals(feedback.request().actorId())) {
                float travel = cards.size() == 5 ? 60 : 105;
                offset = direction * travel * (float) Math.sin(Math.PI * Math.min(1, t / 0.65f));
            } else if (direction != 0 && id.equals(feedback.request().targetId()) && t > 0.25f && t < 0.75f) {
                offset = direction * 35 * (float) Math.sin(Math.PI * (t - 0.25f) / 0.5f);
            }
            card.art().setX(card.x() + offset);
            float hp = playback.displayedHp(id, unit.hp(), feedback);
            int sp = feedback == null ? unit.sp() : feedback.event().after().get(id).sp();
            preview.display(unit, hp, sp, unit == partyTurnOwner);
            float trail = playback.trailingHp(id, unit.hp(), feedback);
            float scale = card.barWidth() / unit.definition().maximumHp();
            card.hp().setWidth(scale * hp);
            card.trail().setWidth(scale * trail);
        }
    }

    private boolean attackPose(ActionId action) {
        return switch (action) {
            case SWORD_SWING, BASIC_ATTACK, PYROCLASM, STRIKE, HEAVY_STRIKE -> true;
            case FIRST_AID, SHIELDING -> false;
        };
    }

    private float xOf(String id) {
        for (Card card : cards) if (card.unit().instanceId().equals(id)) return card.x();
        throw new IllegalStateException("Missing participant " + id);
    }

    private void control(String name, float x, float y, float w, float h, boolean enabled, Runnable click) {
        place(ui.button(name, enabled ? ACTIVE : MUTED, enabled, click), x, y, w, h);
    }

    private void label(Group group, String value, float x, float y, float w, float h, float scale) {
        Label label = ui.label(value, scale);
        label.setTouchable(Touchable.disabled);
        label.setBounds(x, y, w, h);
        group.addActor(label);
    }

    private void place(Actor actor, float x, float y, float w, float h) {
        actor.setBounds(x, y, w, h);
        stage.addActor(actor);
    }

    @Override public void dispose() {
        session.close();
        cards.clear();
        Gdx.input.setInputProcessor(null);
        stage.dispose();
        for (Sprite sprite : sprites.values()) sprite.drawable().getRegion().getTexture().dispose();
        sprites.clear();
        for (var face : faces.values()) face.getRegion().getTexture().dispose();
        faces.clear();
        ui.dispose();
    }
}
