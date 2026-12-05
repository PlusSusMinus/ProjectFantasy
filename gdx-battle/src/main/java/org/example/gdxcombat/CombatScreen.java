package org.example.gdxcombat;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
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
    private static final float CARD_WIDTH = 340;
    private static final float CARD_Y = 595;
    private static final Color TRACK = Color.valueOf("CAD4D8");
    private static final Color BOARD = Color.valueOf("E8EEF0");
    private static final Color IMPACT = Color.valueOf("B34431");

    private record Card(CombatantState unit, float x, TextButton art, Image fill, Label stats) {}
    private final List<Card> cards = new ArrayList<>();
    private final Playback playback = new Playback();
    private final Supplier<BattleState> factory;

    CombatScreen(Supplier<BattleState> factory) {
        this.factory = factory;
    }

    private Stage stage;
    private BoardWidgets ui;
    private record Sprite(TextureRegionDrawable drawable, float scale) {}
    private final Map<String, Sprite> sprites = new HashMap<>();
    private BattleController session;
    private long drawnRevision = -1;

    @Override public void create() {
        stage = new Stage(new FitViewport(1920, 1080));
        ui = new BoardWidgets();
        for (CharacterArtwork art : CharacterArtwork.values()) {
            var drawable = CharacterArtwork.load(Gdx.files.classpath(art.resource));
            if (drawable != null) sprites.put(art.contentId, new Sprite(drawable, art.scale));
        }
        session = BattleController.paced(factory, Gdx.app::postRunnable);
        session.restart(session.revision());
        Gdx.input.setInputProcessor(stage);
    }

    @Override public void resize(int width, int height) {
        if (width > 0 && height > 0) stage.getViewport().update(width, height, true);
    }

    @Override public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) session.cancel(drawnRevision);
        playback.advance(session, delta);
        if (drawnRevision != session.revision()) rebuild();
        animateCards();
        ScreenUtils.clear(0.10f, 0.14f, 0.17f, 1);
        stage.act(delta);
        stage.draw();
    }

    private void rebuild() {
        stage.clear();
        cards.clear();
        place(new Image(ui.box(BOARD, BOARD, 0)), 0, 0, 1920, 1080);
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
                        default -> "Ignite";
                    };
        } else if (ended) {
            title = session.outcome().name() + "    /    Final party HP below";
        } else {
            title = "Round " + session.round() + "    /    Active: " + active.definition().name();
        }
        label(title, 60, 952, 1260, 100, 2.8f);
        control(ended ? "Play again" : "Restart", 1390, 975, 210, 60, true, () -> session.restart(ticket));
        control("Exit", 1630, 975, 210, 60, true, () -> {
            if (ticket == session.revision()) Gdx.app.exit();
        });

        var units = session.units();
        boolean fiveCards = units.size() == 5;
        float width = fiveCards ? 304 : CARD_WIDTH;
        float nextAlly = fiveCards ? 40 : 125;
        float nextEnemy = fiveCards ? 1180 : 1460;
        float spacing = fiveCards ? 370 : 435;
        for (CombatantState unit : units) {
            float x;
            if (unit.team() == Team.ENEMY) {
                x = nextEnemy;
                nextEnemy += spacing;
            } else {
                x = nextAlly;
                nextAlly += spacing;
            }
            boolean acting = feedback == null ? unit == active : unit.instanceId().equals(
                    feedback.event().kind() == Kind.ACTION ? feedback.request().actorId() : feedback.event().unitId());
            addCard(unit, x, width, ticket, acting);
        }
        label("Actions", 60, 380, 520, 65, 2.2f);
        if (feedback == null && active != null) {
            int row = 0;
            for (ActionId action : active.definition().actions().stream().sorted().toList()) {
                boolean affordable = active.sp() >= action.spCost();
                String caption = action.displayName() + "    " + action.spCost() + " SP"
                        + (affordable ? "" : "    Insufficient SP") + "\n" + action.description();
                var button = ui.button(caption, action == session.action() ? PICKED : INK,
                        session.playerTurn() && affordable, () -> session.choose(ticket, action));
                place(button, 60, 280 - 106 * row++, 825, 95);
            }
        }
        control("Cancel", 60, 55, 205, 68, session.action() != null, () -> session.cancel(ticket));
        control("Confirm", 290, 55, 205, 68, session.target() != null, () -> session.confirm(ticket));

        String prompt;
        if (feedback != null) prompt = feedback.event().message();
        else if (ended) prompt = "Choose Play again for a fresh encounter.";
        else if (session.halted()) prompt = "Enemy action stopped. See log.";
        else if (!session.playerTurn()) prompt = "Enemy choosing an action.";
        else if (session.action() == null) prompt = "Choose an affordable action.";
        else prompt = session.target() == null ? "Choose a highlighted target." : "Confirm your target or cancel.";
        label(prompt, 960, 334, 890, 106, 1.7f);
        label("Recent actions", 960, 276, 890, 54, 2);
        int y = 196;
        for (String message : session.messages()) {
            label(message, 960, y, 890, 80, 1.45f);
            y -= 82;
        }
    }

    private void addCard(CombatantState unit, float x, float width, long ticket, boolean acting) {
        boolean legal = session.legalTarget(unit);
        boolean picked = unit.instanceId().equals(session.target());
        Color edge = picked ? PICKED : legal ? LEGAL : acting ? ACTIVE : MUTED;
        String cue = picked ? "Selected target" : legal ? "Valid target" : acting ? "Acting" : "";
        // During a lethal hit, show defeat once the presentation finishes.
        var feedback = session.feedback();
        int startingHp = feedback == null ? unit.hp() : feedback.event().before().get(unit.instanceId()).hp();
        String life = startingHp == 0 ? "Defeated" : "";
        String caption = unit.definition().name() + "\n" + cue + (life.isEmpty() ? "" : "\n" + life);
        TextButton art = ui.button(caption, edge, legal, () -> session.selectTarget(ticket, unit.instanceId()));
        place(art, x, CARD_Y, width, 265);
        Sprite sprite = sprites.get(unit.definition().id());
        if (sprite != null) {
            // Keep the original full-card button and border. Put its caption above the image.
            art.getLabel().setVisible(false);
            CharacterArtwork.attach(art, sprite.drawable(), sprite.scale());
            String indicator = life.isEmpty() ? cue : life;
            String team = unit.team().name();
            label(unit.definition().name() + "\n" + (indicator.isEmpty() ? team : team + " / " + indicator),
                    x, 865, width + 50, 82, 1.5f);
        } else {
            label(unit.team().name(), x, 870, width, 60, 1.8f);
        }
        place(new Image(ui.box(TRACK, TRACK, 0)), x, 555, width, 20);
        Image fill = new Image(ui.box(LEGAL, LEGAL, 0));
        place(fill, x, 555, width, 20);
        Label stats = label("", x, 455, width + 60, 94, 1.8f);
        cards.add(new Card(unit, x, art, fill, stats));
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
            String id = unit.instanceId();
            float offset = 0;
            boolean impact = false;
            if (direction != 0 && id.equals(feedback.request().actorId())) {
                float travel = cards.size() == 5 ? 60 : 105;
                offset = direction * travel * (float) Math.sin(Math.PI * Math.min(1, t / 0.65f));
            } else if (direction != 0 && id.equals(feedback.request().targetId()) && t > 0.25f && t < 0.75f) {
                offset = direction * 35 * (float) Math.sin(Math.PI * (t - 0.25f) / 0.5f);
                impact = true;
            }
            card.art().setX(card.x() + offset);
            card.art().getLabel().setColor(impact ? IMPACT : Color.WHITE);
            int hp = playback.displayedHp(id, unit.hp(), feedback);
            card.fill().setWidth(card.art().getWidth() * hp / unit.definition().maximumHp());
            // Cards are rebuilt on each revision. Within it only displayed HP can change.
            if (!Integer.valueOf(hp).equals(card.stats().getUserObject())) {
                card.stats().setUserObject(hp);
                var values = feedback == null ? CombatEvent.Values.of(unit) : feedback.event().after().get(id);
                String ignite = values.igniteTicks() > 0 ? "Ignite (" + values.igniteTicks() + ")" : "";
                card.stats().setText(hp + " / " + unit.definition().maximumHp() + " HP    "
                        + values.sp() + " / " + unit.maximumSp() + " SP\n"
                        + (values.shielding() ? "Shielding active  " : "") + ignite);
            }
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

    private Label label(String value, float x, float y, float w, float h, float scale) {
        Label label = ui.label(value, scale);
        place(label, x, y, w, h);
        return label;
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
        ui.dispose();
    }
}
